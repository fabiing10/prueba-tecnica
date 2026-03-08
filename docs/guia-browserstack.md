# Guia Completa: BrowserStack en el Proyecto OrangeHRM

## 1. Que es BrowserStack y por que lo usamos

BrowserStack es un servicio de **Cross-Browser Testing en la nube**. Proporciona maquinas virtuales reales con diferentes sistemas operativos y browsers para ejecutar pruebas de Selenium de forma remota.

**Sin BrowserStack:**
```
Tu Mac (Chrome local) → Selenium ejecuta tests → Solo pruebas en tu browser
```

**Con BrowserStack:**
```
Tu Mac → Selenium envia comandos por internet → VM en la nube (Windows 11 + Chrome)
Tu Mac → Selenium envia comandos por internet → VM en la nube (Windows 11 + Firefox)
```

**Valor para el jurado:** Demuestra que el framework soporta ejecucion en multiples plataformas sin cambiar una sola linea de test.

---

## 2. Como obtener tus credenciales de BrowserStack

### Paso 1: Ingresar a BrowserStack
1. Ve a https://www.browserstack.com
2. Inicia sesion con tu cuenta

### Paso 2: Encontrar las credenciales
1. Ve a **App & Browser Testing** (o Automate)
2. En el dashboard, busca el boton **"Access Key"** en la esquina superior derecha
3. Veras dos valores:

```
Username:   tu_usuario_browserstack
Access Key: tuAccessKeyAlfanumerico123456
```

Estos son los dos valores que necesitas para configurar el proyecto.

---

## 3. Donde y como configurar las credenciales

El proyecto soporta **3 formas** de configurar las credenciales de BrowserStack. Usa la que te resulte mas comoda segun el entorno.

### Opcion A: config.properties (la mas simple para desarrollo local)

Edita el archivo `src/test/resources/config.properties` y reemplaza los placeholders:

```properties
# BrowserStack - Configura aqui tus credenciales
browserstack.username=tu_usuario_browserstack
browserstack.accesskey=tuAccessKeyAlfanumerico123456
```

**Paso a paso:**
1. Abre `src/test/resources/config.properties`
2. Busca la seccion `# BrowserStack`
3. Reemplaza `TU_USUARIO_AQUI` por tu username real
4. Reemplaza `TU_ACCESS_KEY_AQUI` por tu access key real
5. Guarda el archivo
6. Ejecuta: `mvn test -P browserstack`

**Ventaja:** Solo lo configuras una vez. No necesitas hacer `export` cada vez que abres la terminal.
**Nota de seguridad:** Si subes el proyecto a un repositorio publico, no dejes tus credenciales reales en este archivo. Usa los placeholders y configura via variable de entorno o GitHub Secrets.

### Opcion B: Variables de entorno (terminal)

```bash
# Temporal (solo esta sesion de terminal)
export BROWSERSTACK_USERNAME=tu_usuario_browserstack
export BROWSERSTACK_ACCESS_KEY=tuAccessKeyAlfanumerico123456
mvn test -P browserstack

# Permanente (agrega a tu perfil de shell)
echo 'export BROWSERSTACK_USERNAME=tu_usuario_browserstack' >> ~/.zshrc
echo 'export BROWSERSTACK_ACCESS_KEY=tuAccessKeyAlfanumerico123456' >> ~/.zshrc
source ~/.zshrc
```

**Ventaja:** Las credenciales no quedan en ningun archivo del proyecto.

### Opcion C: GitHub Secrets (para CI/CD)

1. Ve a tu repositorio en GitHub
2. Settings → Secrets and variables → Actions
3. Click "New repository secret"
4. Crea dos secrets:

| Name | Value |
|------|-------|
| `BROWSERSTACK_USERNAME` | tu_usuario_browserstack |
| `BROWSERSTACK_ACCESS_KEY` | tuAccessKeyAlfanumerico123456 |

**Donde se usan:** En `.github/workflows/ui-tests.yml`:
```yaml
env:
  BROWSERSTACK_USERNAME: ${{ secrets.BROWSERSTACK_USERNAME }}
  BROWSERSTACK_ACCESS_KEY: ${{ secrets.BROWSERSTACK_ACCESS_KEY }}
```

GitHub inyecta los secrets como variables de entorno en el runner de CI.

### Sistema de prioridad

El `DriverFactory` implementa un sistema de fallback para resolver las credenciales:

```
¿Existe variable de entorno BROWSERSTACK_USERNAME?
  │
  ├─ SI → Usa la variable de entorno
  │       (GitHub Actions, export en terminal)
  │
  └─ NO → Lee browserstack.username de config.properties
          (configuracion local sin export)
```

Esto significa que:

| Escenario | De donde lee |
|-----------|-------------|
| Credenciales en `config.properties` solamente | Lee de `config.properties` |
| `export` en terminal + `config.properties` | Usa la variable de entorno (tiene prioridad) |
| GitHub Actions con Secrets | Usa los Secrets inyectados como variables de entorno |
| Sin configurar en ningun lado | Error: "Invalid BrowserStack URL" |

**Codigo en DriverFactory.java que implementa esto:**
```java
// Prioridad: variable de entorno > config.properties
String username = System.getenv("BROWSERSTACK_USERNAME");
if (username == null || username.isEmpty()) {
    username = ConfigReader.get("browserstack.username");
}
String accessKey = System.getenv("BROWSERSTACK_ACCESS_KEY");
if (accessKey == null || accessKey.isEmpty()) {
    accessKey = ConfigReader.get("browserstack.accesskey");
}
```

---

## 4. Como funciona el flujo tecnico

### 4.1 El mecanismo: Maven Profiles

En `pom.xml` hay 3 profiles que controlan donde se ejecutan los tests:

```xml
<!-- Profile LOCAL (default) — se activa si no especificas -P -->
<profile>
    <id>local</id>
    <activation>
        <activeByDefault>true</activeByDefault>
    </activation>
    <properties>
        <browser>chrome</browser>     <!-- Usa Chrome local -->
        <headless>true</headless>     <!-- Sin ventana visible -->
    </properties>
</profile>

<!-- Profile BROWSERSTACK — ejecucion remota en la nube -->
<profile>
    <id>browserstack</id>
    <properties>
        <browser>browserstack</browser>  <!-- Activa RemoteWebDriver -->
        <headless>false</headless>       <!-- No aplica, el browser es remoto -->
    </properties>
</profile>

<!-- Profile CI — optimizado para GitHub Actions -->
<profile>
    <id>ci</id>
    <properties>
        <browser>chrome</browser>     <!-- Chrome en el runner de GitHub -->
        <headless>true</headless>
    </properties>
</profile>
```

Maven pasa `browser` y `headless` como **System Properties** al ejecutar los tests.

### 4.2 DriverFactory: El switch que decide

En `DriverFactory.java`, el metodo `createDriver()` lee la system property `browser` y decide que tipo de WebDriver crear:

```
mvn test -P local         → browser="chrome"       → new ChromeDriver(headless)
mvn test -P browserstack  → browser="browserstack"  → new RemoteWebDriver(BrowserStack URL)
mvn test -P ci            → browser="chrome"        → new ChromeDriver(headless)
```

**Flujo detallado para BrowserStack:**

```
1. Maven setea System.getProperty("browser") = "browserstack"

2. DriverFactory.createDriver() lee esa property
   String browser = System.getProperty("browser", "chrome");

3. Entra al case "browserstack" del switch

4. Llama a createBrowserStackDriver():

   a. Busca credenciales con sistema de prioridad:
      → Primero intenta: System.getenv("BROWSERSTACK_USERNAME")
      → Si esta vacio: ConfigReader.get("browserstack.username")
      (igual para accessKey)

   b. Configura las capabilities (que maquina quieres):
      - OS: Windows 11
      - Browser: Chrome latest
      - Project/Build name para agrupar en dashboard

   c. Crea un RemoteWebDriver con la URL:
      https://usuario:key@hub-cloud.browserstack.com/wd/hub

5. BrowserStack recibe la solicitud:
   - Crea una VM con Windows 11
   - Instala Chrome latest
   - Abre el browser
   - Queda esperando comandos Selenium

6. Todos los comandos del test se ejecutan remotamente:
   - driver.get(url)        → El Chrome en la VM navega
   - element.click()        → El Chrome en la VM hace click
   - element.sendKeys()     → El Chrome en la VM escribe

7. driver.quit()
   - La VM se destruye
   - BrowserStack guarda el video y los logs
```

### 4.3 Diagrama visual

```
┌──────────────────────────────────────────────────────────────────────┐
│ TU MAQUINA LOCAL                                                     │
│                                                                      │
│  $ mvn test -P browserstack                                         │
│       │                                                              │
│       ▼                                                              │
│  ┌──────────────────┐   System Property    ┌───────────────────────┐ │
│  │  Maven Profile   │ ── browser= ──────► │    DriverFactory      │ │
│  │  "browserstack"  │   "browserstack"     │                       │ │
│  └──────────────────┘                      │  switch "browserstack"│ │
│                                            └───────────┬───────────┘ │
│                                                        │             │
│  ┌─────────────────────────────────────────────────┐   │             │
│  │ Credenciales (prioridad):                       │   │             │
│  │  1. Variable de entorno (si existe)             │───┘             │
│  │  2. config.properties (fallback)                │                 │
│  └─────────────────────────────────────────────────┘                 │
│                          │                                           │
└──────────────────────────┼───────────────────────────────────────────┘
                           │
                    HTTPS (Internet)
                           │
                           ▼
┌──────────────────────────────────────────────────────────────────────┐
│ BROWSERSTACK CLOUD (hub-cloud.browserstack.com)                      │
│                                                                      │
│  ┌────────────────────────────────────┐                              │
│  │ VM: Windows 11 + Chrome latest     │                              │
│  │                                    │                              │
│  │  1. Abre Chrome                    │                              │
│  │  2. Navega a OrangeHRM             │                              │
│  │  3. Login, crea empleado, etc.     │                              │
│  │  4. Ejecuta todos los pasos E2E    │                              │
│  │  5. Se destruye al terminar        │                              │
│  │                                    │                              │
│  │  Genera: video, logs, screenshots  │                              │
│  └────────────────────────────────────┘                              │
│                                                                      │
│  Dashboard: https://automate.browserstack.com                        │
│  → Video de la ejecucion completa                                    │
│  → Logs del browser y Selenium                                       │
│  → Screenshots automaticos                                           │
│  → Resultado PASS/FAIL                                               │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 5. Paso a paso: Configuracion y ejecucion por entorno

### Entorno 1: Local con Chrome (desarrollo diario)

**Configuracion necesaria:** Ninguna (es el default).

**Paso a paso:**
```bash
# 1. Verificar prerequisitos
java -version    # Debe ser 17+
mvn -version     # Debe ser 3.8+
# Chrome debe estar instalado

# 2. Ejecutar todos los tests (Chrome headless)
mvn test -P local

# 3. Ejecutar solo E2E
mvn test -Dtest="com.orangehrm.tests.e2e.EmployeeCreationE2ETest" -P local

# 4. Ejecutar solo API (no necesita browser)
mvn test -Dtest="com.orangehrm.tests.api.**" -P local

# 5. Ejecutar E2E con browser visible (para depurar)
mvn test -Dtest="com.orangehrm.tests.e2e.EmployeeCreationE2ETest" -P local -Dheadless=false

# 6. Ver reporte Allure
mvn allure:serve
```

**Resultado esperado:** 6/6 tests PASS (~50 segundos).

---

### Entorno 2: BrowserStack desde tu maquina (cross-browser)

**Configuracion necesaria:** Credenciales de BrowserStack.

**Paso a paso (Opcion rapida — config.properties):**
```bash
# 1. Editar config.properties una sola vez
#    Abrir: src/test/resources/config.properties
#    Cambiar estas lineas:
#      browserstack.username=TU_USUARIO_REAL
#      browserstack.accesskey=TU_ACCESS_KEY_REAL

# 2. Ejecutar con profile browserstack
mvn test -Dtest="com.orangehrm.tests.e2e.EmployeeCreationE2ETest" -P browserstack

# 3. Ver resultados en el dashboard de BrowserStack
#    Abrir: https://automate.browserstack.com
```

**Paso a paso (Opcion alternativa — variables de entorno):**
```bash
# 1. Exportar credenciales
export BROWSERSTACK_USERNAME=tu_usuario
export BROWSERSTACK_ACCESS_KEY=tu_key

# 2. Ejecutar (las variables de entorno tienen prioridad sobre config.properties)
mvn test -Dtest="com.orangehrm.tests.e2e.EmployeeCreationE2ETest" -P browserstack

# 3. Ver resultados
#    Abrir: https://automate.browserstack.com
```

**Resultado esperado:** 1 test PASS (~60-90 segundos por latencia de red).

**Que sucede en BrowserStack:**
1. Se crea una VM con Windows 11 + Chrome latest
2. El browser abre OrangeHRM, hace login, crea empleado, sube foto, busca en directorio
3. Se graba video de toda la sesion
4. La VM se destruye al terminar
5. Video, logs y screenshots quedan en el dashboard

---

### Entorno 3: CI/CD con GitHub Actions (Chrome headless)

**Configuracion necesaria:** GitHub Secrets.

**Paso a paso:**
```
1. Ir a tu repositorio en GitHub
   → Settings → Secrets and variables → Actions

2. Crear dos secrets:
   → BROWSERSTACK_USERNAME = tu_usuario
   → BROWSERSTACK_ACCESS_KEY = tu_key

3. Hacer push a main o develop (o crear un PR hacia main)
   → El pipeline se activa automaticamente

4. Ver la ejecucion:
   → Ir a la pestana "Actions" en tu repositorio
   → Click en el workflow que se esta ejecutando
   → Ver logs en tiempo real

5. Descargar reportes:
   → Al finalizar, en la seccion "Artifacts":
   → allure-results-e2e (reporte Allure)
   → failure-screenshots (solo si hubo fallos)
```

**Archivos involucrados:**
- `.github/workflows/ui-tests.yml` — Pipeline E2E
- `.github/workflows/api-tests.yml` — Pipeline API

**Resultado esperado:** Pipeline verde, artifacts disponibles (~2-3 minutos).

---

### Entorno 4: CI/CD con BrowserStack (remoto desde GitHub Actions)

**Configuracion necesaria:** Los mismos GitHub Secrets del Entorno 3.

**Paso a paso:**
```
1. Editar .github/workflows/ui-tests.yml

2. Cambiar la linea de ejecucion de:
   run: mvn clean verify -P ci -Dtest="com.orangehrm.tests.e2e.**"

   A:
   run: mvn clean verify -P browserstack -Dtest="com.orangehrm.tests.e2e.**"

3. Hacer push — el pipeline ahora ejecuta en BrowserStack

4. Los GitHub Secrets se inyectan como variables de entorno automaticamente,
   asi que DriverFactory los lee por prioridad (env var > config.properties)
```

**Resultado esperado:** Pipeline verde, sesion visible en dashboard de BrowserStack.

---

## 6. Que ver en el Dashboard de BrowserStack

Despues de ejecutar con `-P browserstack`, ve a https://automate.browserstack.com

### Lo que encontraras:

```
Automate Dashboard
└── Project: OrangeHRM Test Automation
    └── Build: E2E Tests
        └── Session: testFlujoCompletoCreacionEmpleado
            ├── Video (grabacion completa del test)
            ├── Logs
            │   ├── Text Logs (comandos Selenium enviados)
            │   ├── Network Logs (requests HTTP del browser)
            │   ├── Console Logs (errores JavaScript)
            │   └── Selenium Logs (comunicacion WebDriver)
            ├── Screenshots (automaticos en cada paso)
            └── Status: PASSED / FAILED
```

### Datos utiles para la presentacion:
- **Captura de pantalla** del dashboard mostrando el test PASS
- **Video** de la ejecucion remota (se puede compartir por link)
- **Combinacion OS/Browser** probada (Windows 11 + Chrome latest)
- **Tiempo de ejecucion** comparado con local

---

## 7. Troubleshooting

### Error: "Invalid BrowserStack URL"
**Causa:** Credenciales no configuradas en ningun lado.
```bash
# Verificar config.properties:
cat src/test/resources/config.properties | grep browserstack

# Verificar variables de entorno:
echo $BROWSERSTACK_USERNAME
echo $BROWSERSTACK_ACCESS_KEY

# Si ambos estan vacios, configura alguno de los dos
```

### Error: "Session not started" o timeout al conectar
**Causa:** Credenciales incorrectas o cuenta sin minutos disponibles.
- Verifica en https://www.browserstack.com/accounts/profile que la key es correcta
- Verifica en el dashboard que tienes minutos de Automate disponibles
- La cuenta gratuita tiene un limite de minutos por mes

### Error: Test pasa en local pero falla en BrowserStack
**Causas posibles:**
- **Diferencias de rendering:** Un selector CSS puede funcionar en Chrome Mac pero no en Chrome Windows
- **Latencia de red:** Los waits de 15 segundos pueden no ser suficientes en remoto
- **Solucion:** Aumentar `explicit.wait` en `config.properties` a 20-30 segundos para BrowserStack

### Error: "unauthorized" en el pipeline de GitHub
**Causa:** Secrets no configurados en el repositorio.
- Ve a GitHub → Settings → Secrets and variables → Actions
- Verifica que existan `BROWSERSTACK_USERNAME` y `BROWSERSTACK_ACCESS_KEY`
- Los nombres deben ser exactamente esos (son case-sensitive)

### Error: "NullPointerException" en createBrowserStackDriver
**Causa:** `config.properties` tiene los placeholders sin cambiar.
- Abre `src/test/resources/config.properties`
- Verifica que `browserstack.username` NO diga `TU_USUARIO_AQUI`
- Reemplaza por tus credenciales reales

---

## 8. Resumen rapido para estudiar

```
¿Que es BrowserStack?
→ Browsers reales en la nube para cross-browser testing

¿Como se activa?
→ mvn test -P browserstack

¿Donde configuro las credenciales? (3 opciones)
→ Opcion 1: config.properties (lo mas simple, editas una vez)
→ Opcion 2: Variables de entorno (export, mas seguro)
→ Opcion 3: GitHub Secrets (para CI/CD)
→ Prioridad: variable de entorno > config.properties

¿Que cambia en el codigo de los tests?
→ NADA. Solo cambia DriverFactory: ChromeDriver local → RemoteWebDriver remoto
→ Los tests son identicos en local, BrowserStack y CI

¿Que plataformas probamos?
→ Windows 11 + Chrome latest
→ Windows 11 + Firefox latest

¿Que genera BrowserStack?
→ Video de la ejecucion, logs del browser, screenshots, status PASS/FAIL

¿Por que lo usamos?
→ Cross-browser testing: validar que funciona en diferentes OS y browsers
→ Sin necesidad de tener esos OS/browsers instalados
→ Evidencia visual (video) para el jurado
```

### Tabla comparativa de entornos

| | Local | BrowserStack | CI/CD | CI + BrowserStack |
|---|-------|-------------|-------|-------------------|
| **Comando** | `mvn test -P local` | `mvn test -P browserstack` | Automatico (push) | Cambiar -P en yml |
| **Browser** | Chrome local | Chrome remoto (Win11) | Chrome headless (Ubuntu) | Chrome remoto (Win11) |
| **Credenciales BS** | No necesita | config.properties o export | GitHub Secrets | GitHub Secrets |
| **Velocidad** | ~50s | ~90s | ~2-3min | ~3-4min |
| **Video/Logs** | No | Si (dashboard BS) | No | Si (dashboard BS) |
| **Cuando usar** | Desarrollo diario | Validar cross-browser | Cada push/PR | Validar en CI remoto |
