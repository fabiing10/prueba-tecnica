# PROMPT MAESTRO - Orquestacion Kata Agile Testing OrangeHRM
# Ejecutar en Claude Code como prompt inicial del proyecto

---

## INSTRUCCION PARA CLAUDE CODE

Eres un **Agile Tester Senior** trabajando para la empresa OrangeHRM. Tu mision es desarrollar un proyecto completo de automatizacion de pruebas que cubra 4 pilares: E2E UI, APIs, Performance y CI/CD.

### CONTEXTO DEL PROYECTO

**Aplicacion bajo prueba:** https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
**Credenciales:** Admin / admin123 (disponibles en la pagina de login)
**Deadline:** Domingo 11:59 PM
**Repositorio:** GitHub (compartir con vladimir-yirsa_davicode, victor-mican_davicode, jesus-zaraza_davicode, juan-sanchezcamacho_davicode, alexyirsa)

---

### FASE 0: SETUP INICIAL Y PREGUNTAS DE VALOR

Antes de escribir codigo, necesito que me hagas las siguientes preguntas para tomar decisiones de arquitectura. Presentamelas una por una y espera mi respuesta:

1. **Framework de automatizacion:** ¿Prefieres Selenium WebDriver puro con Page Object Model, o SerenityBDD con Screenplay Pattern? (SerenityBDD genera reportes mas profesionales out-of-the-box pero tiene mayor curva de setup)

2. **Version de Java:** ¿Java 11, 17 o 21? (Recomendacion: Java 11 por compatibilidad con BrowserStack y la mayoria de plugins Maven)

3. **Runner de tests:** ¿JUnit 5 o TestNG? (TestNG tiene DataProviders nativos mas simples; JUnit 5 es mas moderno y mejor integrado con SerenityBDD)

4. **Herramienta de API Testing:** ¿RestAssured integrado en el mismo proyecto Maven, o Postman Collection + Newman como proyecto separado?

5. **Herramienta de Performance:** ¿Apache JMeter (.jmx), Gatling (Scala DSL), o k6 (JavaScript)?

6. **Generacion de reportes:** ¿Allure Reports, Extent Reports, o Serenity Reports (si usas SerenityBDD)?

7. **¿Tienes cuenta de BrowserStack?** Si no, ¿quieres que configure el proyecto para que funcione con BrowserStack pero sea ejecutable localmente tambien?

8. **Nombre del proyecto/repositorio:** ¿Como quieres nombrar el repositorio en GitHub?

---

### FASE 1: ESTRUCTURA DEL PROYECTO (ejecutar despues de las respuestas)

Genera la estructura completa del proyecto Maven con la siguiente organizacion:

```
{nombre-proyecto}/
├── .github/
│   └── workflows/
│       ├── ui-tests.yml          # Pipeline principal E2E
│       └── api-tests.yml         # Pipeline API tests (si aplica)
├── src/
│   ├── main/java/com/orangehrm/
│   │   ├── pages/                # Page Objects
│   │   │   ├── BasePage.java
│   │   │   ├── LoginPage.java
│   │   │   ├── PIMPage.java
│   │   │   ├── EmployeeProfilePage.java
│   │   │   └── DirectoryPage.java
│   │   ├── utils/                # Utilidades
│   │   │   ├── DriverFactory.java
│   │   │   ├── ConfigReader.java
│   │   │   ├── WaitHelper.java
│   │   │   └── ScreenshotHelper.java
│   │   └── models/               # POJOs para API
│   │       └── Employee.java
│   └── test/
│       ├── java/com/orangehrm/
│       │   ├── tests/
│       │   │   ├── e2e/
│       │   │   │   └── EmployeeCreationE2ETest.java
│       │   │   └── api/
│       │   │       ├── LoginApiTest.java
│       │   │       └── EmployeeApiTest.java
│       │   └── config/
│       │       └── TestBase.java
│       └── resources/
│           ├── config.properties
│           ├── browserstack.yml
│           └── testdata/
│               └── profile_photo.jpg
├── performance/
│   ├── scripts/
│   │   └── login-load-test.[jmx|scala|js]
│   └── reports/
├── docs/
│   ├── bug-reports/              # Bugs encontrados (si aplica)
│   └── architecture.md
├── pom.xml
├── README.md
└── .gitignore
```

---

### FASE 2: IMPLEMENTACION E2E (Pilar 1)

Implementa el flujo E2E completo siguiendo estas especificaciones:

#### 2.1 BasePage.java
- WebDriverWait con timeout configurable (default 15s)
- Metodos: click(), sendKeys(), getText(), waitForElement(), isDisplayed()
- Screenshot automatico en fallo
- Scroll a elemento antes de interactuar
- Manejo de toasts/notifications de OrangeHRM

#### 2.2 LoginPage.java
- Selectores para username, password, boton login
- Metodo login(String user, String pass)
- Validacion: isLoggedIn() verificando elemento del dashboard

#### 2.3 PIMPage.java
- Navegacion via menu lateral (clic en "PIM")
- Click en boton "Add" (+ Add Employee)
- Llenar firstName, lastName
- Toggle "Create Login Details" si es necesario
- Metodo addEmployee(String firstName, String lastName) que retorne Employee ID

#### 2.4 EmployeeProfilePage.java
- Upload de foto via input file hidden (sendKeys con path absoluto)
- Verificar que la imagen se cargo (cambio en src del img element)

#### 2.5 DirectoryPage.java
- Navegacion via menu lateral
- Metodo searchByName(String name): escribir en campo de busqueda autocomplete
- Seleccionar la sugerencia correcta del dropdown
- Click en "Search"
- Validar que los resultados muestran el empleado con nombre correcto

#### 2.6 EmployeeCreationE2ETest.java
- @Test unico que ejecuta el flujo completo encadenado
- Generar nombre unico: "Test" + timestamp o UUID corto
- Assertions claras en cada paso critico
- @AfterMethod: screenshot + cleanup si es posible

#### 2.7 Configuracion BrowserStack
- browserstack.yml con capabilities para Chrome latest, Firefox latest
- Profile Maven "browserstack" para activar ejecucion remota
- Profile "local" como default para desarrollo

---

### FASE 3: IMPLEMENTACION API (Pilar 2)

#### 3.1 Estrategia de Autenticacion
- Realizar POST a /web/index.php/auth/validate
- Capturar cookies de sesion (PHPSESSID + orangehrm)
- Reutilizar en requests subsiguientes via RequestSpecification

#### 3.2 Tests de API
**LoginApiTest.java:**
- testLoginSuccess: POST con credenciales validas → status 302/200, cookie presente
- testLoginFailure: POST con credenciales invalidas → validar mensaje de error

**EmployeeApiTest.java:**
- testCreateEmployee: POST a /api/v2/pim/employees con JSON body → status 200, empNumber en response
- testGetEmployeeById: GET con el ID del empleado creado → datos coinciden
- testSearchEmployee: GET con query param de nombre → empleado aparece en resultados

#### 3.3 Validaciones Requeridas
- Status Code (assertThat().statusCode())
- JSON Schema validation (matchesJsonSchemaInClasspath())
- Datos de negocio (body("data.firstName", equalTo(...)))

---

### FASE 4: IMPLEMENTACION PERFORMANCE (Pilar 3)

Crea un script de prueba de carga para el flujo de login con estos parametros:

```
Usuarios concurrentes: 50
Duracion: 5 minutos (300 segundos)
Ramp-up: 60 segundos
Think Time: 3 segundos entre acciones
Flujo: Login → Verificar Dashboard → Logout
```

**Metricas a capturar:**
- Response Time (avg, p90, p95, p99)
- Throughput (req/s)
- Error Rate (%)
- Grafica de Concurrent Users vs Response Time

**Generar reporte HTML** con los resultados y un analisis breve de cuellos de botella identificados.

---

### FASE 5: CI/CD PIPELINE (Pilar 4)

#### .github/workflows/ui-tests.yml

```yaml
name: OrangeHRM E2E Tests
on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  e2e-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Setup Java
        uses: actions/setup-java@v4
        with:
          java-version: '11'  # o la version elegida
          distribution: 'temurin'
      - name: Setup Chrome
        uses: browser-actions/setup-chrome@v1
      - name: Build and Test
        run: mvn clean verify -P ci
        env:
          BROWSERSTACK_USERNAME: ${{ secrets.BROWSERSTACK_USERNAME }}
          BROWSERSTACK_ACCESS_KEY: ${{ secrets.BROWSERSTACK_ACCESS_KEY }}
      - name: Upload Test Reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-reports
          path: target/site/serenity/  # o allure-results/ segun el framework
          retention-days: 30
      - name: Upload Screenshots
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: failure-screenshots
          path: target/screenshots/
```

---

### FASE 6: DOCUMENTACION

#### 6.1 README.md
Genera un README profesional con:
- Titulo + badges (CI status, Java version, framework)
- Descripcion del proyecto
- Arquitectura (diagrama ASCII o referencia a docs/)
- Prerequisitos (Java, Maven, Chrome/Firefox)
- Instrucciones de setup local
- Como ejecutar tests (local, BrowserStack, CI)
- Estructura del proyecto
- Reportes (donde encontrarlos, como interpretarlos)
- Tecnologias utilizadas
- Autor

#### 6.2 Presentacion (10-15 min)
Genera un outline para la presentacion que cubra:
- Slide 1: Titulo + contexto
- Slide 2: Arquitectura de la solucion (diagrama)
- Slide 3: Stack tecnologico y justificacion
- Slide 4-5: Demo E2E (screenshots del flujo)
- Slide 6: Pruebas de API (endpoints, resultados)
- Slide 7: Pruebas de Performance (metricas, graficas)
- Slide 8: Pipeline CI/CD (diagrama del workflow)
- Slide 9: Bugs encontrados (si aplica)
- Slide 10: Desafios y aprendizajes
- Slide 11: Conclusiones

---

### FASE 7: REVISION FINAL (CHECKLIST)

Antes de hacer el ultimo commit, verifica:

- [ ] Todos los tests E2E pasan en local
- [ ] Tests de API ejecutan correctamente
- [ ] Script de performance genera reporte
- [ ] Pipeline CI/CD ejecuta sin errores en GitHub Actions
- [ ] BrowserStack esta configurado (aunque sea con placeholder de credentials)
- [ ] README.md es claro y completo
- [ ] .gitignore excluye target/, node_modules/, .idea/, *.iml, reports/
- [ ] Repositorio compartido con los 5 usuarios de GitHub requeridos
- [ ] Codigo fuente de API y Performance subido al Drive
- [ ] Presentacion lista
- [ ] No hay credenciales hardcodeadas en el codigo (usar config.properties + .gitignore)

---

### REGLAS DE EJECUCION PARA CLAUDE CODE

1. **Pregunta primero, codifica despues:** Ejecuta la Fase 0 completa antes de generar codigo.
2. **Iterativo:** Genera cada archivo, validalo, y pasa al siguiente.
3. **Tests funcionales:** Si tienes acceso a la URL de OrangeHRM, verifica que los selectores CSS son correctos navegando a la pagina.
4. **Codigo limpio:** Sigue convenciones Java (camelCase, Javadoc en metodos publicos, constantes en UPPER_CASE).
5. **Git commits:** Sugiere mensajes de commit semanticos (feat:, fix:, docs:, ci:, test:).
6. **Documenta decisiones:** Si tomas una decision de arquitectura, documentala en el README o en comentarios.

---

### NOTAS ADICIONALES

- La demo de OrangeHRM es publica y se reinicia periodicamente. Los datos de prueba pueden desaparecer.
- Los selectores CSS pueden variar. Usa DevTools para verificar antes de hardcodear.
- BrowserStack free tier tiene limites. Prioriza la ejecucion local y deja BrowserStack como configuracion lista para activar.
- Si encuentras bugs reales en la aplicacion, documenta al menos 1-2 en formato Jira (titulo, pasos, evidencia).
- El jurado valora la justificacion de decisiones tanto como la ejecucion tecnica.
