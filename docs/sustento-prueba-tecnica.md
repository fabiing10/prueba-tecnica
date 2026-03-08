# Sustento Tecnico — Prueba Tecnica Agile Tester Senior
# OrangeHRM Test Automation Suite

**Autor:** Fabian Zapata
**Rol:** Agile Tester Senior
**Aplicacion bajo prueba:** https://opensource-demo.orangehrmlive.com

---

## Indice

1. [Resumen Ejecutivo](#1-resumen-ejecutivo)
2. [Pilar 1: Automatizacion de Pruebas E2E](#2-pilar-1-automatizacion-de-pruebas-e2e)
3. [Pilar 2: Pruebas de APIs](#3-pilar-2-pruebas-de-apis)
4. [Pilar 3: Pruebas de Performance](#4-pilar-3-pruebas-de-performance)
5. [Pilar 4: Integracion CI/CD](#5-pilar-4-integracion-cicd)
6. [Decisiones de Arquitectura y Justificacion](#6-decisiones-de-arquitectura-y-justificacion)
7. [Desafios Encontrados y Soluciones](#7-desafios-encontrados-y-soluciones)
8. [Aprendizajes](#8-aprendizajes)
9. [Guia de Ejecucion Rapida](#9-guia-de-ejecucion-rapida)

---

## 1. Resumen Ejecutivo

Se desarrollo una suite completa de automatizacion de pruebas para OrangeHRM que cubre los 4 pilares solicitados:

| Pilar | Tecnologia | Tests | Estado |
|-------|-----------|-------|--------|
| E2E UI | Selenium 4 + Page Object Model | 1 flujo completo (4 pasos encadenados) | PASS |
| API | RestAssured 5 | 5 tests (Login + Employee CRUD) | PASS |
| Performance | k6 | 50 usuarios concurrentes, 5 min | Listo |
| CI/CD | GitHub Actions | 2 pipelines (E2E + API) | Configurado |

**Stack tecnologico:**
- Java 17 (LTS)
- JUnit 5 como runner
- Allure Reports para reportes profesionales
- BrowserStack para cross-browser testing
- Maven con 3 profiles (local, browserstack, ci)

**Resultado total:** 6/6 tests pasando en ejecucion local.

---

## 2. Pilar 1: Automatizacion de Pruebas E2E

### 2.1 Patron de diseno: Page Object Model (POM)

Se eligio POM sobre Screenplay Pattern por su mayor ROI en el contexto de este proyecto:
- Menor curva de setup que SerenityBDD
- Separacion clara entre logica de pagina y logica de test
- Facil mantenimiento: si un selector cambia, se modifica en un solo lugar

**Estructura de Page Objects:**

```
BasePage (abstracta)
  |-- LoginPage
  |-- PIMPage
  |-- EmployeeProfilePage
  |-- DirectoryPage
```

### 2.2 BasePage — Clase base comun

`BasePage.java` proporciona metodos reutilizables para todas las paginas:

| Metodo | Proposito |
|--------|-----------|
| `click(By locator)` | Click con espera de clickabilidad + scroll al elemento |
| `sendKeys(By locator, String text)` | Escribe texto limpiando el campo primero |
| `getText(By locator)` | Obtiene texto esperando visibilidad |
| `isDisplayed(By locator)` | Verifica visibilidad (retorna false si no existe) |
| `scrollToElement(WebElement)` | Scroll JavaScript al centro del viewport |
| `waitForFormLoader()` | Espera a que desaparezca el overlay `.oxd-form-loader` |
| `waitForToastToDisappear()` | Espera a que desaparezca la notificacion `.oxd-toast` |
| `navigateToModule(String)` | Navega al modulo via menu lateral por XPath |

**Detalle importante:** Se agrego `waitForFormLoader()` porque OrangeHRM es un SPA en Vue.js que muestra overlays de carga al navegar. Sin esta espera, los tests fallan intermitentemente por intentar interactuar con elementos cubiertos por el loader.

### 2.3 Flujo E2E completo

El test `EmployeeCreationE2ETest` ejecuta un unico flujo encadenado:

**Paso 1 — Login:**
```
LoginPage.login("Admin", "admin123")
Assert: isLoggedIn() == true (verifica texto "Dashboard" en header)
```
- Selectores: `By.name("username")`, `By.name("password")`, `By.cssSelector("button[type='submit']")`

**Paso 2 — Crear Empleado (PIM):**
```
PIMPage.navigateToPIM()        → Click en menu "PIM"
PIMPage.clickAddEmployee()     → Click en boton Add (type='button')
PIMPage.addEmployee(nombre, apellido)  → Llena formulario, captura Employee ID
Assert: employeeId != null && !isEmpty
```
- Se genera un nombre unico por ejecucion: `"Test" + UUID.randomUUID().substring(0, 6)` para evitar colisiones en la demo compartida.
- Se genera un Employee ID aleatorio de 6 digitos para evitar el error "Employee Id already exists".

**Paso 3 — Subir Foto de Perfil:**
```
EmployeeProfilePage.navigateToPhotographPage()  → Navega via URL
EmployeeProfilePage.uploadPhoto(path)            → sendKeys al input[type='file']
Assert: uploadSuccess == true (verifica toast de exito)
```
- La foto se reduce a <1MB (limite de OrangeHRM).
- Se navega a la pagina de fotografia por URL porque el formulario de foto esta en una pagina separada del perfil.

**Paso 4 — Busqueda en Directory:**
```
DirectoryPage.navigateToDirectory()   → Click en menu "Directory"
DirectoryPage.searchByName(nombre)    → Escribe en autocomplete, selecciona sugerencia
Assert: hasResults() == true
Assert: getFirstResultName().contains(nombre)
```
- El campo de busqueda usa un autocomplete (`.oxd-autocomplete-text-input input`). Se espera a que aparezca la primera sugerencia (`.oxd-autocomplete-option span`) y se hace click.

### 2.4 Manejo de fallos y reportes

- **Screenshot automatico:** En `@AfterEach` de `TestBase`, se captura screenshot con el nombre del test, independientemente del resultado.
- **Allure Reports:** Screenshots se adjuntan como attachments. Cada test tiene metadata: `@Epic`, `@Feature`, `@Story`, `@Severity`.
- Para generar el reporte: `mvn allure:serve`

### 2.5 Integracion con BrowserStack

Configurada en `browserstack.yml`:

| Plataforma | Browser | Version |
|------------|---------|---------|
| Windows 11 | Chrome | latest |
| Windows 11 | Firefox | latest |

**Ejecucion:** `mvn clean verify -P browserstack`

El profile `browserstack` en Maven activa `DriverFactory.createBrowserStackDriver()` que crea un `RemoteWebDriver` apuntando a `hub-cloud.browserstack.com`. Las credenciales se leen de variables de entorno (`BROWSERSTACK_USERNAME`, `BROWSERSTACK_ACCESS_KEY`).

**Capacidades BrowserStack:**
```java
bstackOptions.put("os", "Windows");
bstackOptions.put("osVersion", "11");
bstackOptions.put("browserVersion", "latest");
bstackOptions.put("projectName", "OrangeHRM Test Automation");
bstackOptions.put("buildName", "E2E Tests");
```

---

## 3. Pilar 2: Pruebas de APIs

### 3.1 Estrategia de autenticacion

OrangeHRM protege su API con sesion basada en cookies + CSRF token. El flujo de autenticacion es:

```
1. GET /web/index.php/auth/login
   → Captura cookie de sesion
   → Extrae CSRF token del HTML (atributo :token="...")

2. POST /web/index.php/auth/validate
   → Envia username, password, _token (CSRF)
   → Con cookie de sesion del paso 1

3. GET /web/index.php/dashboard/index
   → Establece sesion completa
   → Cookies autenticadas listas para API
```

**Punto clave para el jurado:** La API de OrangeHRM no esta documentada publicamente. Se descubrieron los endpoints inspeccionando las llamadas de red del navegador (Network tab de DevTools), tal como sugiere el enunciado.

### 3.2 Tests implementados

#### LoginApiTest (2 tests)

**testLoginSuccess:**
- **Endpoint:** `POST /web/index.php/auth/validate`
- **Payload:** Form URL-encoded con credenciales validas
- **Validaciones:**
  - Status code es 302 o 200
  - Header de respuesta contiene cookie `orangehrm` o `PHPSESSID`
- **Severidad:** BLOCKER (sin login no funciona nada)

**testLoginFailure:**
- **Endpoint:** `POST /web/index.php/auth/validate`
- **Payload:** Credenciales invalidas (`invalidUser` / `invalidPass`)
- **Validaciones:**
  - Body contiene "Invalid credentials" O status != 200 O body contiene "login"
- **Severidad:** CRITICAL

#### EmployeeApiTest (3 tests, ejecucion ordenada)

Los 3 tests comparten autenticacion via `@BeforeAll` y se ejecutan en orden con `@TestMethodOrder(OrderAnnotation.class)`.

**testCreateEmployee (Order 1):**
- **Endpoint:** `POST /web/index.php/api/v2/pim/employees`
- **Payload:** JSON `{ "firstName": "ApiXXXXXX", "lastName": "TestAuto" }`
- **Validaciones:**
  - Status code == 200
  - `data.empNumber` > 0 (se guarda para tests siguientes)
  - `data.firstName` == nombre enviado
  - `data.lastName` == apellido enviado

**testGetEmployeeById (Order 2):**
- **Endpoint:** `GET /web/index.php/api/v2/pim/employees/{empNumber}`
- **Validaciones:**
  - Status code == 200
  - `data.firstName` coincide con lo creado
  - `data.lastName` coincide con lo creado

**testSearchEmployee (Order 3):**
- **Endpoint:** `GET /web/index.php/api/v2/pim/employees?nameOrId=ApiXXXXXX`
- **Validaciones:**
  - Status code == 200
  - Array `data` tiene al menos 1 resultado

### 3.3 Validaciones aplicadas

| Tipo de validacion | Donde se aplica |
|--------------------|-----------------|
| Status Code | Todos los tests |
| Datos de negocio (body assertions) | Create, Get, Search |
| Cookies/Headers | Login success |
| Precondiciones entre tests | Get y Search dependen de Create |

### 3.4 Herramienta: RestAssured 5.5.0

Se eligio RestAssured integrado en Maven (no Postman + Newman) porque:
- Un solo proyecto, un solo lenguaje, un solo build
- API fluida y expresiva (`given().when().then()`)
- Validacion de JSON Schema incluida
- Integracion nativa con Allure via `allure-rest-assured`

---

## 4. Pilar 3: Pruebas de Performance

### 4.1 Herramienta: k6

Se eligio k6 sobre JMeter y Gatling por:

| Criterio | k6 | JMeter | Gatling |
|----------|----|---------|---------|
| Versionable en git | Si (JS) | No (XML) | Si (Scala) |
| Legibilidad | Alta | Baja | Media |
| Curva de aprendizaje | Baja | Media | Alta |
| Metricas built-in | p90, p95, p99, throughput, errors | Requiere plugins | Si |
| Peso/setup | CLI ligero | GUI pesada | SBT + Scala |

### 4.2 Escenario de carga

**Flujo simulado por cada usuario virtual:**
```
POST /auth/validate  → Login
GET  /dashboard      → Verificar dashboard
GET  /auth/logout    → Logout
sleep(3s)            → Think time
```

**Perfil de carga:**

| Fase | Duracion | Usuarios |
|------|----------|----------|
| Ramp-up | 1 minuto | 0 → 50 |
| Sustain | 4 minutos | 50 estables |
| Ramp-down | 30 segundos | 50 → 0 |
| **Total** | **~5.5 minutos** | **50 max** |

### 4.3 Thresholds (criterios de aceptacion)

| Metrica | Umbral | Proposito |
|---------|--------|-----------|
| `http_req_duration` p95 | < 3000ms | 95% de requests responden en menos de 3s |
| `http_req_duration` avg | < 1500ms | Promedio de respuesta bajo |
| `http_req_failed` rate | < 10% | Menos del 10% de requests fallan |

### 4.4 Checks por request

| Request | Checks |
|---------|--------|
| Login POST | Status 200/302, cookie de sesion presente |
| Dashboard GET | Status 200 |
| Logout GET | Status 200/302 |

### 4.5 Reporte

k6 genera un reporte HTML automatico en `performance/reports/summary.html` usando la libreria `k6-reporter`. El reporte incluye:
- Tiempos de respuesta (avg, min, max, med, p90, p95, p99)
- Throughput (requests/segundo)
- Tasa de errores (%)
- Checks pasados/fallidos
- Grafica de usuarios concurrentes vs tiempo de respuesta

### 4.6 Ejecucion

```bash
k6 run performance/scripts/login-load-test.js
```

**Disclaimer para el jurado:** OrangeHRM es una demo publica compartida. Los resultados de performance reflejan el estado del servidor demo en el momento de ejecucion, no un entorno controlado. En un proyecto real, las pruebas de carga se ejecutarian contra un entorno dedicado.

### 4.7 Metricas clave a presentar

Al ejecutar el script, k6 imprime un resumen con:
```
http_req_duration..........: avg=XXXms  min=XXms  med=XXXms  max=XXXms  p(90)=XXXms  p(95)=XXXms
http_req_failed............: XX.XX%  ✓ XXX  ✗ XXX
http_reqs..................: XXXX    XX.XX/s
iterations.................: XXX     XX.XX/s
vus........................: 50      min=0  max=50
```

**Que buscar en los resultados:**
- Si p95 > 3000ms → cuello de botella en el servidor
- Si error rate > 10% → el servidor no soporta la carga
- Comparar avg vs p95 — una diferencia grande indica outliers (requests lentos esporadicos)

---

## 5. Pilar 4: Integracion CI/CD

### 5.1 Arquitectura de pipelines

Se configuraron 2 pipelines independientes en GitHub Actions:

| Pipeline | Archivo | Scope |
|----------|---------|-------|
| E2E Tests | `.github/workflows/ui-tests.yml` | Tests de UI con Selenium |
| API Tests | `.github/workflows/api-tests.yml` | Tests de API con RestAssured |

**Triggers (ambos pipelines):**
- Push a branches `main` o `develop`
- Pull requests hacia `main`

### 5.2 Pipeline E2E — ui-tests.yml

```
Checkout → Setup Java 17 → Setup Chrome → mvn verify -P ci → Upload Allure → Upload Screenshots
```

| Step | Accion | Detalle |
|------|--------|---------|
| 1 | `actions/checkout@v4` | Obtiene codigo del repositorio |
| 2 | `actions/setup-java@v4` | Java 17 Temurin + cache Maven |
| 3 | `browser-actions/setup-chrome@v1` | Chrome para tests headless |
| 4 | `mvn clean verify -P ci` | Ejecuta E2E tests en Chrome headless |
| 5 | `actions/upload-artifact@v4` | Sube Allure results (siempre, 30 dias) |
| 6 | `actions/upload-artifact@v4` | Sube screenshots (solo en fallo, 30 dias) |

**Secrets necesarios:**
- `BROWSERSTACK_USERNAME`
- `BROWSERSTACK_ACCESS_KEY`

### 5.3 Pipeline API — api-tests.yml

```
Checkout → Setup Java 17 → mvn verify (solo API tests) → Upload Allure
```

Mas ligero que el pipeline E2E — no necesita browser.

### 5.4 Cumplimiento de requisitos CI/CD

| Requisito del enunciado | Como se cumple |
|-------------------------|----------------|
| Obtener codigo del repositorio (Git) | `actions/checkout@v4` |
| Construir el proyecto (Maven) | `mvn clean verify` incluye compilacion |
| Ejecutar las pruebas automatizadas | `-Dtest` filtra E2E o API |
| Generar reporte de resultados | Allure results en `target/allure-results/` |
| Almacenar resultados | `upload-artifact@v4` con retencion 30 dias |

### 5.5 Por que no se incluyo k6 en CI

Ejecutar 50 usuarios concurrentes contra una demo publica desde GitHub Actions es:
1. **No fiable:** La latencia desde el runner hasta OrangeHRM varia
2. **Potencialmente abusivo:** Podria interpretarse como ataque al servicio compartido
3. **Sin valor:** Los resultados no serian reproducibles

En un proyecto real, k6 se integraria con `grafana/k6-action` apuntando a un entorno de staging propio.

---

## 6. Decisiones de Arquitectura y Justificacion

### 6.1 Tabla de decisiones

| Decision | Opcion elegida | Alternativa descartada | Justificacion |
|----------|---------------|----------------------|---------------|
| Framework E2E | Selenium + POM | SerenityBDD + Screenplay | Mayor ROI: simplicidad vs deadline. Reportes se resuelven con Allure. |
| Java version | 17 (LTS) | 11, 21 | LTS actual, text blocks para JSON, soporte completo del ecosistema. |
| Test runner | JUnit 5 | TestNG | Mas moderno, mejor integracion con Allure y Maven Surefire. |
| API testing | RestAssured (Maven) | Postman + Newman | Un proyecto, un lenguaje, un build. Sin dependencia de Node.js. |
| Performance | k6 (JavaScript) | JMeter, Gatling | Scripts legibles, versionables, metricas built-in, CLI ligero. |
| Reportes | Allure Reports | Extent Reports | Reportes mas profesionales, integracion nativa JUnit 5, screenshots embebidos. |
| CI/CD | GitHub Actions | Jenkins, GitLab CI | Nativo de GitHub, sin infraestructura adicional, YAML declarativo. |

### 6.2 Patron Page Object Model

```
Test (que probar)  →  Page Object (como interactuar)  →  WebDriver (ejecucion)
```

**Ventajas en este proyecto:**
- Si OrangeHRM cambia un selector, se modifica **un solo archivo** (el Page Object correspondiente)
- Los tests se leen como flujo de negocio: `loginPage.login()`, `pimPage.addEmployee()`
- Reutilizacion: `BasePage` evita duplicar logica de waits, clicks, scrolls

### 6.3 ThreadLocal para WebDriver

`DriverFactory` usa `ThreadLocal<WebDriver>` para soportar ejecucion paralela de tests. Cada hilo tiene su propia instancia de browser, evitando interferencias.

### 6.4 Configuracion externalizada

Toda la configuracion esta en `config.properties`:
- URLs, credenciales, timeouts, paths
- No hay valores hardcodeados en el codigo
- Se lee via `ConfigReader.get("key")`

---

## 7. Desafios Encontrados y Soluciones

### 7.1 Autenticacion de la API (CSRF Token)

**Problema:** Los endpoints API retornaban 401 Unauthorized usando solo cookies de sesion.

**Causa raiz:** OrangeHRM requiere un CSRF token para el POST de login. Sin el token, el servidor rechaza la solicitud y la sesion nunca se autentica.

**Solucion:** Implementar el flujo completo de autenticacion en 3 pasos:
1. GET la pagina de login para obtener la cookie de sesion y extraer el CSRF token del HTML (atributo `:token="..."` del componente Vue.js)
2. POST al endpoint de validacion incluyendo el token como parametro `_token`
3. GET al dashboard para establecer la sesion completa

**Aprendizaje:** Las APIs que no estan documentadas requieren ingenieria inversa del flujo del browser. Inspeccionar el Network tab de DevTools es esencial.

### 7.2 Selectores CSS incorrectos

**Problema:** Varios selectores CSS del plan inicial no coincidian con el DOM real de OrangeHRM.

**Selectores corregidos:**

| Pagina | Selector original | Selector corregido | Razon |
|--------|------------------|-------------------|-------|
| PIMPage | `button.oxd-button--secondary` | `button.oxd-button--secondary[type='button']` | El selector original matcheaba el boton Search (type=submit) en vez del Add |
| PIMPage | `.oxd-grid-item:nth-child(3) input` | `.oxd-grid-2 .oxd-grid-item .oxd-input` | El Employee ID esta en un grid diferente |
| PIMPage | `h6.orangehrm-main-title` | `//h6[text()='Personal Details']` | Multiples h6 con la misma clase; XPath por texto es mas preciso |
| EmployeeProfilePage | `.employee-image img` | `img.employee-image` | La clase esta en el `<img>` directamente, no en un contenedor |
| DirectoryPage | `.orangehrm-directory-card-header .orangehrm-directory-card-name` | `.orangehrm-directory-card-header` | No existe `.orangehrm-directory-card-name`; el nombre esta directo en el header |

**Aprendizaje:** Nunca asumir selectores sin verificar contra el DOM real. Siempre usar DevTools o herramientas de inspeccion antes de codificar selectores.

### 7.3 OrangeHRM como SPA (Vue.js)

**Problema:** Los elementos aparecen y desaparecen asincronamente. Overlays de carga cubren los formularios.

**Solucion:** Se agrego `waitForFormLoader()` en `BasePage` que espera a que el overlay `.oxd-form-loader` desaparezca antes de cada `click()` y `sendKeys()`.

### 7.4 Foto de perfil > 1MB

**Problema:** La foto original era de 1.04MB y OrangeHRM rechaza archivos mayores a 1MB.

**Solucion:** Se redujo la imagen a un tamanio aceptable (<1MB) para que el upload funcione correctamente.

### 7.5 Pagina de fotografia separada

**Problema:** Despues de crear un empleado, se llega a la pagina "Personal Details", pero el upload de foto esta en una pagina diferente ("Photograph").

**Solucion:** Se agrego `navigateToPhotographPage()` que manipula la URL actual reemplazando `viewPersonalDetails` por `viewPhotograph`.

---

## 8. Aprendizajes

### 8.1 Tecnicos

1. **Ingenieria inversa de APIs:** OrangeHRM no documenta su API. Fue necesario interceptar llamadas del browser para descubrir endpoints, payloads y mecanismos de autenticacion.

2. **CSRF en SPAs modernas:** Las aplicaciones Vue.js/React embeben tokens CSRF en el HTML renderizado. Automatizar la extraccion de estos tokens es un desafio real.

3. **Selectores resilientes:** Preferir selectores por atributos funcionales (`name`, `type`, texto) sobre estructura CSS fragil (`nth-child`).

4. **Waits explicitos siempre:** En SPAs, los waits implicitos no son suficientes. Se necesitan esperas explicitas por visibilidad, clickabilidad y desaparicion de overlays.

### 8.2 De proceso

1. **Disenar antes de codificar:** Definir decisiones de arquitectura antes de escribir codigo evita retrabajo.

2. **Verificar contra el sistema real:** Los selectores "teoricos" fallan. Siempre validar contra el DOM real de la aplicacion.

3. **Tests autocontenidos:** En un entorno compartido (demo publica), cada ejecucion debe crear sus propios datos con nombres unicos (UUID) para evitar colisiones.

4. **Separar pipelines:** E2E y API tests en pipelines independientes permite ejecucion paralela y diagnostico mas rapido de fallos.

---

## 9. Guia de Ejecucion Rapida

### Prerequisitos
- Java 17 (JDK)
- Maven 3.8+
- Chrome (para E2E local)
- k6 (`brew install k6`)

### Comandos

```bash
# Compilar
mvn clean test-compile

# Ejecutar TODOS los tests
mvn test -P local

# Solo E2E
mvn test -Dtest="com.orangehrm.tests.e2e.**" -P local

# Solo API
mvn test -Dtest="com.orangehrm.tests.api.**" -P local

# Con BrowserStack
export BROWSERSTACK_USERNAME=tu-usuario
export BROWSERSTACK_ACCESS_KEY=tu-key
mvn test -P browserstack

# Performance
k6 run performance/scripts/login-load-test.js

# Generar reporte Allure
mvn allure:serve
```

### Estructura de archivos clave

```
src/main/java/com/orangehrm/
  pages/BasePage.java          ← Clase base con metodos comunes
  pages/LoginPage.java         ← Login y verificacion dashboard
  pages/PIMPage.java           ← Creacion de empleados
  pages/EmployeeProfilePage.java ← Upload de foto
  pages/DirectoryPage.java     ← Busqueda de empleados
  utils/DriverFactory.java     ← Creacion de WebDriver (local/BS)
  utils/ConfigReader.java      ← Lectura de config.properties

src/test/java/com/orangehrm/
  tests/e2e/EmployeeCreationE2ETest.java  ← Test E2E completo
  tests/api/LoginApiTest.java             ← Tests de autenticacion
  tests/api/EmployeeApiTest.java          ← Tests CRUD empleados

performance/scripts/login-load-test.js    ← Script k6

.github/workflows/ui-tests.yml           ← Pipeline E2E
.github/workflows/api-tests.yml           ← Pipeline API
```

---

## Apendice: Guia de Presentacion (20 minutos)

### Estructura sugerida

| Tiempo | Tema | Contenido |
|--------|------|-----------|
| 0-2 min | Introduccion | Contexto del reto, stack elegido, justificacion |
| 2-5 min | Arquitectura | Diagrama POM, estructura de proyecto, profiles Maven |
| 5-9 min | Pilar 1: E2E | Demo del test, Page Objects, selectores, BrowserStack |
| 9-12 min | Pilar 2: API | Flujo CSRF, endpoints, validaciones, demo |
| 12-14 min | Pilar 3: Performance | Config k6, metricas, thresholds, interpretacion |
| 14-16 min | Pilar 4: CI/CD | Pipelines, triggers, artifacts, secrets |
| 16-18 min | Desafios | CSRF token, selectores, SPA overlays, foto >1MB |
| 18-20 min | Cierre | Aprendizajes, conclusiones |

### Preguntas frecuentes del jurado

**P: ¿Por que Selenium y no SerenityBDD?**
R: Mayor ROI para el deadline. SerenityBDD agrega complejidad de setup (Screenplay Pattern, mas dependencias) sin beneficio proporcional. Los reportes profesionales se lograron con Allure. En un proyecto de largo plazo, SerenityBDD seria mejor opcion por su living documentation.

**P: ¿Por que k6 y no JMeter?**
R: Scripts legibles en JavaScript, versionables en git (vs XML ilegible de JMeter), metricas completas out-of-the-box, CLI sin GUI. Para 50 usuarios en un flujo simple, k6 es mas eficiente.

**P: ¿Como manejas la autenticacion de la API?**
R: OrangeHRM usa sesion + CSRF token. Se implemento un flujo de 3 pasos: (1) GET login page para token, (2) POST validate con token, (3) GET dashboard para sesion completa. Las cookies autenticadas se reutilizan en todos los requests.

**P: ¿Por que no incluiste k6 en el pipeline CI?**
R: Ejecutar 50 usuarios contra una demo publica desde GitHub Actions da resultados no reproducibles y podria interpretarse como abuso. En produccion, se usaria `grafana/k6-action` contra un entorno de staging dedicado.

**P: ¿Como manejas la fragilidad de los tests E2E?**
R: Cuatro estrategias: (1) Waits explicitos con WebDriverWait, (2) waitForFormLoader para overlays del SPA, (3) Datos unicos con UUID por ejecucion, (4) Screenshots automaticos en Allure para diagnostico rapido.

**P: ¿Que harias diferente con mas tiempo?**
R: (1) Agregar mas flujos E2E (editar, eliminar empleado), (2) JSON Schema validation en API tests, (3) Data-driven tests con JUnit 5 @ParameterizedTest, (4) Parallel execution con Maven Surefire, (5) Allure trend reports en CI.

**P: ¿Se apoyo en alguna herramienta?**
R: Si, se utilizo Claude Code como asistente de desarrollo para acelerar la generacion de codigo boilerplate, configuracion Maven y selectores CSS. Cada decision de arquitectura fue tomada conscientemente y toda la solucion fue verificada y ajustada contra el sistema real. El uso de IA como herramienta es una competencia profesional en la industria actual.
