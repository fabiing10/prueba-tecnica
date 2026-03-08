# Guia Completa: GitHub, CI/CD y Estrategia de Commits

## Indice

1. [Conceptos Fundamentales de Git y GitHub](#1-conceptos-fundamentales-de-git-y-github)
2. [GitHub Actions: Como Funciona el CI/CD](#2-github-actions-como-funciona-el-cicd)
3. [Configuracion del Repositorio Paso a Paso](#3-configuracion-del-repositorio-paso-a-paso)
4. [Estrategia de Commits por Fases](#4-estrategia-de-commits-por-fases)
5. [Comandos Exactos para Publicar por Fases](#5-comandos-exactos-para-publicar-por-fases)
6. [Verificacion del Pipeline en GitHub](#6-verificacion-del-pipeline-en-github)
7. [Preguntas del Jurado sobre Git/CI-CD](#7-preguntas-del-jurado-sobre-git-cicd)

---

## 1. Conceptos Fundamentales de Git y GitHub

### 1.1 Git vs GitHub

```
Git     = Herramienta de control de versiones (local, en tu maquina)
GitHub  = Plataforma en la nube que aloja repositorios Git + funcionalidades extra
```

**Analogia:** Git es como el historial de "Guardar como..." de un documento, pero inteligente. GitHub es como Google Drive donde subes ese historial para compartirlo.

### 1.2 Conceptos clave

**Repositorio (repo):** Carpeta de tu proyecto + todo su historial de cambios. Tu repo es `fabiing10/prueba-tecnica`.

**Commit:** Una "foto" del estado del proyecto en un momento dado. Cada commit tiene:
- Un mensaje describiendo que cambio (ej: "feat: agregar Page Objects para E2E")
- Un hash unico (ej: `a3f7b2c`)
- Autor y fecha
- Los archivos que cambiaron

**Branch (rama):** Una linea de desarrollo. `main` es la rama principal. Puedes crear ramas para trabajar en paralelo sin afectar `main`.

**Staging area (area de preparacion):** Zona intermedia entre tus archivos y el commit. Con `git add` eliges que archivos incluir en el proximo commit.

```
Tus archivos  →  git add  →  Staging area  →  git commit  →  Historial local  →  git push  →  GitHub
```

**Push:** Enviar tus commits locales a GitHub.

**Pull:** Traer cambios de GitHub a tu maquina local.

**Remote (origin):** La URL del repositorio en GitHub. Tu remote es `git@fabiing10:fabiing10/prueba-tecnica.git`.

### 1.3 Flujo basico de trabajo

```
1. Haces cambios en archivos
2. git add <archivos>         ← Seleccionas que archivos incluir
3. git commit -m "mensaje"    ← Creas la foto con descripcion
4. git push origin main       ← Subes a GitHub
```

### 1.4 Convenciones de mensajes de commit

Usamos **Conventional Commits** — prefijos que indican el tipo de cambio:

| Prefijo | Significado | Ejemplo |
|---------|------------|---------|
| `feat:` | Nueva funcionalidad | `feat: agregar Page Objects para E2E` |
| `test:` | Tests nuevos o modificados | `test: agregar tests de API para empleados` |
| `fix:` | Correccion de errores | `fix: corregir selectores CSS del modulo PIM` |
| `docs:` | Documentacion | `docs: agregar README con instrucciones` |
| `ci:` | Cambios en CI/CD | `ci: agregar pipelines de GitHub Actions` |
| `chore:` | Mantenimiento general | `chore: actualizar .gitignore` |
| `perf:` | Performance | `perf: agregar script k6 de carga` |

---

## 2. GitHub Actions: Como Funciona el CI/CD

### 2.1 Que es CI/CD

```
CI = Integracion Continua
   → Cada vez que subes codigo, se compila y ejecutan tests automaticamente
   → Detecta errores rapido

CD = Despliegue Continuo
   → Si los tests pasan, se despliega automaticamente
   → (No aplica en este proyecto, pero el concepto esta)
```

### 2.2 GitHub Actions en una frase

GitHub Actions ejecuta **workflows** (scripts YAML) automaticamente cuando ocurren **eventos** en tu repositorio (push, pull request, etc.).

### 2.3 Anatomia de un workflow

Archivo: `.github/workflows/ui-tests.yml`

```yaml
name: OrangeHRM E2E Tests          # Nombre visible en GitHub

on:                                  # EVENTOS que disparan el workflow
  push:
    branches: [main, develop]        # Se ejecuta al hacer push a main o develop
  pull_request:
    branches: [main]                 # Se ejecuta al crear PR hacia main

jobs:                                # TRABAJOS a ejecutar
  e2e-tests:                         # Nombre del job
    runs-on: ubuntu-latest           # MAQUINA donde corre (VM de GitHub)

    steps:                           # PASOS secuenciales
      - uses: actions/checkout@v4    # 1. Descarga tu codigo del repo

      - name: Setup Java 17          # 2. Instala Java 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'             #    Cachea dependencias Maven

      - name: Setup Chrome            # 3. Instala Chrome
        uses: browser-actions/setup-chrome@v1

      - name: Run E2E Tests           # 4. Ejecuta los tests
        run: mvn clean verify -P ci -Dtest="com.orangehrm.tests.e2e.**"
        env:                           #    Variables de entorno (secrets)
          BROWSERSTACK_USERNAME: ${{ secrets.BROWSERSTACK_USERNAME }}
          BROWSERSTACK_ACCESS_KEY: ${{ secrets.BROWSERSTACK_ACCESS_KEY }}

      - name: Upload Allure Results    # 5. Sube reportes (siempre)
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-results-e2e
          path: target/allure-results/
          retention-days: 30

      - name: Upload Screenshots       # 6. Sube screenshots (solo si fallo)
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: failure-screenshots
          path: target/screenshots/
          retention-days: 30
```

### 2.4 Flujo visual de GitHub Actions

```
Tu haces push a main
        │
        ▼
GitHub detecta el evento "push"
        │
        ▼
Lee .github/workflows/ui-tests.yml y api-tests.yml
        │
        ▼
Crea 2 maquinas virtuales Ubuntu (una por workflow)
        │
        ├──────────────────────────────┐
        ▼                              ▼
   VM 1: E2E Tests                VM 2: API Tests
   ┌──────────────┐               ┌──────────────┐
   │ 1. Checkout  │               │ 1. Checkout  │
   │ 2. Java 17   │               │ 2. Java 17   │
   │ 3. Chrome    │               │ 3. mvn test  │
   │ 4. mvn test  │               │ 4. Allure    │
   │ 5. Allure    │               └──────┬───────┘
   │ 6. Screens   │                      │
   └──────┬───────┘                      │
          │                              │
          ▼                              ▼
     Resultado ✓/✗                  Resultado ✓/✗
          │                              │
          └──────────┬───────────────────┘
                     ▼
           Badge verde/rojo en GitHub
           Artifacts descargables
```

### 2.5 Nuestros 2 pipelines

| Pipeline | Archivo | Que ejecuta | Cuando |
|----------|---------|------------|--------|
| E2E Tests | `ui-tests.yml` | Tests de Selenium (Chrome headless) | Push a main/develop, PR a main |
| API Tests | `api-tests.yml` | Tests de RestAssured (sin browser) | Push a main/develop, PR a main |

**Ambos corren en paralelo** — son jobs independientes en maquinas separadas.

---

## 3. Configuracion del Repositorio Paso a Paso

### 3.1 Verificar que el remote esta configurado

```bash
git remote -v
# Debe mostrar:
# origin  git@fabiing10:fabiing10/prueba-tecnica.git (fetch)
# origin  git@fabiing10:fabiing10/prueba-tecnica.git (push)
```

Si no muestra nada:
```bash
git remote add origin git@fabiing10:fabiing10/prueba-tecnica.git
```

### 3.2 Configurar GitHub Secrets (para BrowserStack en CI)

1. Ir a https://github.com/fabiing10/prueba-tecnica
2. Click en **Settings** (pestaña superior derecha)
3. En el menu lateral: **Secrets and variables** → **Actions**
4. Click **"New repository secret"**
5. Crear:

| Name | Value |
|------|-------|
| `BROWSERSTACK_USERNAME` | tu usuario de BrowserStack |
| `BROWSERSTACK_ACCESS_KEY` | tu access key de BrowserStack |

### 3.3 Configurar acceso para los evaluadores

El enunciado pide compartir con 5 usuarios de GitHub:

1. Ir a https://github.com/fabiing10/prueba-tecnica
2. **Settings** → **Collaborators**
3. Click **"Add people"**
4. Agregar cada usuario:
   - `vladimir-yirsa_davicode`
   - `victor-mican_davicode`
   - `jesus-zaraza_davicode`
   - `juan-sanchezcamacho_davicode`
   - `alexyirsa`

**Nota:** Si el repo es publico, no necesitas agregarlos como colaboradores para que vean el codigo. Solo lo necesitas si el repo es privado.

### 3.4 Verificar que .gitignore esta correcto

Antes de hacer el primer commit, asegurate de que `.gitignore` excluye:

```
target/          ← Compilados de Maven (se regeneran)
*.class          ← Bytecode Java
*.iml            ← Archivos de IntelliJ
.idea/           ← Config de IntelliJ
allure-results/  ← Se regeneran al ejecutar
allure-report/   ← Se regeneran al servir
performance/reports/*.json  ← Resultados de k6
performance/reports/*.html  ← Reportes de k6
```

**NO debe ignorar:**
- `src/` (codigo fuente)
- `pom.xml` (configuracion Maven)
- `.github/` (pipelines)
- `performance/scripts/` (scripts k6)
- `docs/` (documentacion)

---

## 4. Estrategia de Commits por Fases

### 4.1 Por que hacerlo por fases

Un solo commit gigante con todo el proyecto dice al jurado: "lo hizo de una sola vez" (o peor, "lo copio de otro lado"). Commits por fases muestran:

- **Proceso de pensamiento:** Primero la base, luego los tests, luego el CI
- **Evolucion del proyecto:** Se ve como fue creciendo
- **Buenas practicas:** Commits atomicos y descriptivos
- **Capacidad de organizacion:** Trabajo estructurado y metódico

### 4.2 Plan de commits (8 fases)

```
Fase 1: Fundacion del proyecto
  └─ Commit 1: feat: inicializar proyecto Maven con dependencias y configuracion
     Archivos: pom.xml, .gitignore, config.properties, browserstack.yml, testdata/

Fase 2: Utilidades base
  └─ Commit 2: feat: agregar utilidades base (ConfigReader, WaitHelper, DriverFactory, ScreenshotHelper)
     Archivos: src/main/java/com/orangehrm/utils/*

Fase 3: Page Objects
  └─ Commit 3: feat: implementar Page Objects con patron POM (Base, Login, PIM, Profile, Directory)
     Archivos: src/main/java/com/orangehrm/pages/*, src/main/java/com/orangehrm/models/*

Fase 4: Test E2E
  └─ Commit 4: test: agregar test E2E completo de creacion de empleado con datos en espanol
     Archivos: src/test/java/com/orangehrm/config/*, src/test/java/com/orangehrm/tests/e2e/*,
               src/main/java/com/orangehrm/utils/TestDataProvider.java,
               src/test/resources/testdata/nombres.properties

Fase 5: Tests de API
  └─ Commit 5: test: agregar tests de API para autenticacion y CRUD de empleados
     Archivos: src/test/java/com/orangehrm/tests/api/*

Fase 6: Pruebas de performance
  └─ Commit 6: perf: agregar script k6 de prueba de carga para flujo de login
     Archivos: performance/scripts/*, performance/reports/.gitkeep

Fase 7: CI/CD
  └─ Commit 7: ci: configurar pipelines de GitHub Actions para E2E y API
     Archivos: .github/workflows/*

Fase 8: Documentacion
  └─ Commit 8: docs: agregar README, arquitectura y documentacion del proyecto
     Archivos: README.md, docs/*
```

### 4.3 Diagrama temporal

```
Commit 1    Commit 2    Commit 3    Commit 4    Commit 5    Commit 6    Commit 7    Commit 8
   │           │           │           │           │           │           │           │
   ▼           ▼           ▼           ▼           ▼           ▼           ▼           ▼
┌──────┐   ┌──────┐   ┌──────┐   ┌──────┐   ┌──────┐   ┌──────┐   ┌──────┐   ┌──────┐
│ pom  │   │utils │   │pages │   │ E2E  │   │ API  │   │  k6  │   │CI/CD │   │ docs │
│ conf │   │      │   │models│   │ test │   │tests │   │      │   │      │   │      │
└──────┘   └──────┘   └──────┘   └──────┘   └──────┘   └──────┘   └──────┘   └──────┘
   │           │           │           │           │           │           │           │
   └───────────┴───────────┴───────────┴───────────┴───────────┴───────────┴───────────┘
                                       │
                                    main branch
```

---

## 5. Comandos Exactos para Publicar por Fases

**IMPORTANTE:** Ejecuta estos comandos en orden, uno por uno. Cada bloque es un commit independiente que se sube a GitHub.

### Fase 1: Fundacion del proyecto

```bash
# Agregar archivos de configuracion base
git add pom.xml
git add .gitignore
git add src/test/resources/config.properties
git add src/test/resources/browserstack.yml
git add src/test/resources/testdata/profile_photo.jpg

# Crear commit
git commit -m "feat: inicializar proyecto Maven con dependencias y configuracion

- Configurar pom.xml con Selenium 4, JUnit 5, RestAssured 5, Allure Reports
- Agregar profiles Maven: local, browserstack, ci
- Configurar propiedades de la aplicacion y BrowserStack
- Agregar imagen de prueba para upload de foto de perfil"

# Subir a GitHub
git push -u origin main
```

### Fase 2: Utilidades base

```bash
git add src/main/java/com/orangehrm/utils/ConfigReader.java
git add src/main/java/com/orangehrm/utils/WaitHelper.java
git add src/main/java/com/orangehrm/utils/DriverFactory.java
git add src/main/java/com/orangehrm/utils/ScreenshotHelper.java

git commit -m "feat: agregar utilidades base del framework

- ConfigReader: lectura centralizada de config.properties
- WaitHelper: esperas explicitas reutilizables (visibilidad, clickabilidad)
- DriverFactory: creacion de WebDriver con soporte Chrome, Firefox y BrowserStack
- ScreenshotHelper: captura de pantalla con integracion Allure"

git push origin main
```

### Fase 3: Page Objects y modelo

```bash
git add src/main/java/com/orangehrm/pages/BasePage.java
git add src/main/java/com/orangehrm/pages/LoginPage.java
git add src/main/java/com/orangehrm/pages/PIMPage.java
git add src/main/java/com/orangehrm/pages/EmployeeProfilePage.java
git add src/main/java/com/orangehrm/pages/DirectoryPage.java
git add src/main/java/com/orangehrm/models/Employee.java

git commit -m "feat: implementar Page Objects con patron POM

- BasePage: clase abstracta con metodos comunes (click, sendKeys, scroll, waits)
- LoginPage: login y verificacion de dashboard
- PIMPage: navegacion PIM y creacion de empleados
- EmployeeProfilePage: carga de foto de perfil
- DirectoryPage: busqueda de empleados con autocomplete
- Employee: modelo POJO para datos de empleado"

git push origin main
```

### Fase 4: Test E2E

```bash
git add src/main/java/com/orangehrm/utils/TestDataProvider.java
git add src/test/resources/testdata/nombres.properties
git add src/test/java/com/orangehrm/config/TestBase.java
git add src/test/java/com/orangehrm/tests/e2e/EmployeeCreationE2ETest.java

git commit -m "test: agregar test E2E completo de creacion de empleado

- TestDataProvider: nombres y apellidos reales en espanol seleccionados aleatoriamente
- TestBase: setup y teardown con screenshots automaticos via Allure
- EmployeeCreationE2ETest: flujo completo Login > PIM > Foto > Directory
- Datos de prueba unicos por ejecucion para evitar colisiones en demo compartida"

git push origin main
```

### Fase 5: Tests de API

```bash
git add src/test/java/com/orangehrm/tests/api/LoginApiTest.java
git add src/test/java/com/orangehrm/tests/api/EmployeeApiTest.java

git commit -m "test: agregar tests de API para autenticacion y CRUD de empleados

- LoginApiTest: validacion de login exitoso (cookie de sesion) y login fallido
- EmployeeApiTest: crear empleado, obtener por ID, buscar por nombre
- Autenticacion via CSRF token extraido del HTML de login (Vue.js)
- Nombres reales en espanol via TestDataProvider"

git push origin main
```

### Fase 6: Pruebas de performance

```bash
git add performance/scripts/login-load-test.js
git add performance/reports/.gitkeep

git commit -m "perf: agregar script k6 de prueba de carga para flujo de login

- Simulacion de 50 usuarios concurrentes durante 5 minutos
- Flujo: login > dashboard > logout con think time de 3 segundos
- Thresholds: p95 < 3s, avg < 1.5s, error rate < 10%
- Generacion de reporte HTML automatico via k6-reporter"

git push origin main
```

### Fase 7: CI/CD

```bash
git add .github/workflows/ui-tests.yml
git add .github/workflows/api-tests.yml

git commit -m "ci: configurar pipelines de GitHub Actions para E2E y API

- ui-tests.yml: Java 17 + Chrome + Selenium E2E + Allure + Screenshots
- api-tests.yml: Java 17 + RestAssured API tests + Allure
- Trigger: push a main/develop y pull requests a main
- Artifacts: reportes Allure (30 dias) y screenshots en fallos"

git push origin main
```

### Fase 8: Documentacion

```bash
git add README.md
git add docs/architecture.md
git add docs/plans/
git add docs/sustento-prueba-tecnica.md
git add docs/guia-browserstack.md
git add docs/guia-github-y-cicd.md

git commit -m "docs: agregar README, arquitectura y documentacion completa

- README.md: descripcion del proyecto, stack, setup y ejecucion
- architecture.md: patron POM, flujo E2E, arquitectura API
- Guias de estudio: BrowserStack, GitHub/CI-CD, sustento tecnico
- Plan de implementacion y diseno del proyecto"

git push origin main
```

### Verificacion final

```bash
# Ver el historial de commits
git log --oneline

# Debe mostrar algo como:
# a1b2c3d docs: agregar README, arquitectura y documentacion completa
# d4e5f6g ci: configurar pipelines de GitHub Actions para E2E y API
# h7i8j9k perf: agregar script k6 de prueba de carga para flujo de login
# l0m1n2o test: agregar tests de API para autenticacion y CRUD de empleados
# p3q4r5s test: agregar test E2E completo de creacion de empleado
# t6u7v8w feat: implementar Page Objects con patron POM
# x9y0z1a feat: agregar utilidades base del framework
# b2c3d4e feat: inicializar proyecto Maven con dependencias y configuracion
```

---

## 6. Verificacion del Pipeline en GitHub

### 6.1 Despues del primer push con workflows

Cuando hagas push de la Fase 7 (CI/CD), GitHub detecta los archivos en `.github/workflows/` y activa los pipelines automaticamente.

### 6.2 Verificar que los pipelines corren

1. Ve a https://github.com/fabiing10/prueba-tecnica
2. Click en la pestana **"Actions"**
3. Veras los 2 workflows listados:
   - OrangeHRM E2E Tests
   - OrangeHRM API Tests

### 6.3 Ver una ejecucion

```
Actions (pestana)
├── OrangeHRM E2E Tests
│   └── Ultima ejecucion (click)
│       ├── e2e-tests (job)
│       │   ├── ✓ Setup Java 17
│       │   ├── ✓ Setup Chrome
│       │   ├── ✓ Run E2E Tests       ← Aqui ves el log de Maven
│       │   ├── ✓ Upload Allure Results
│       │   └── ✓ Upload Screenshots
│       └── Artifacts
│           └── allure-results-e2e (descargar)
│
└── OrangeHRM API Tests
    └── Ultima ejecucion (click)
        ├── api-tests (job)
        │   ├── ✓ Setup Java 17
        │   ├── ✓ Run API Tests
        │   └── ✓ Upload Allure Results
        └── Artifacts
            └── allure-results-api (descargar)
```

### 6.4 Descargar reportes

1. En la ejecucion del workflow, baja hasta **"Artifacts"**
2. Click en `allure-results-e2e` o `allure-results-api`
3. Se descarga un ZIP con los resultados
4. Para ver el reporte bonito localmente:
   ```bash
   # Descomprimir el ZIP en target/allure-results/
   # Luego:
   mvn allure:serve
   ```

### 6.5 Si un pipeline falla

1. Click en el job que fallo (icono rojo)
2. Expande el step que fallo
3. Lee el log de error
4. Causas comunes:
   - Tests fallan contra la demo de OrangeHRM (servidor inestable)
   - Secrets no configurados (BrowserStack)
   - Timeout por lentitud de la demo publica

---

## 7. Preguntas del Jurado sobre Git/CI-CD

**P: ¿Por que usaste GitHub Actions y no Jenkins?**
R: GitHub Actions es nativo de GitHub, no requiere infraestructura propia (Jenkins necesita un servidor). Para este proyecto, YAML declarativo en el repo es mas simple, reproducible y transparente. El jurado puede ver los workflows directamente en el codigo.

**P: ¿Que pasa si un pipeline falla?**
R: El badge en el README se pone rojo. Se pueden descargar los artifacts (reportes Allure, screenshots) para diagnosticar. En el step que fallo se ve el log completo de Maven con el error exacto.

**P: ¿Por que tienes 2 pipelines separados en vez de 1?**
R: Separar E2E y API permite:
1. Ejecucion paralela (corren al mismo tiempo en maquinas distintas)
2. Si falla el E2E, el API sigue corriendo — diagnostico mas rapido
3. Los tests API no necesitan Chrome, asi que su pipeline es mas ligero

**P: ¿Que son los Secrets y para que los usas?**
R: Los Secrets son variables encriptadas almacenadas en GitHub. Se inyectan como variables de entorno en el pipeline. Los uso para las credenciales de BrowserStack — nunca van en el codigo. GitHub los oculta en los logs automaticamente.

**P: ¿Que es un artifact?**
R: Es un archivo generado durante el pipeline que se guarda para descargar despues. En nuestro caso: reportes Allure (resultados de tests) y screenshots (evidencia de fallos). Se guardan por 30 dias.

**P: ¿Por que hiciste commits separados?**
R: Cada commit representa una fase logica del proyecto: primero la base, luego los tests, luego CI. Esto permite:
1. Revertir cambios especificos sin afectar todo
2. Ver la evolucion del proyecto
3. Revisión de codigo mas facil
4. Sigue las mejores practicas de desarrollo profesional

**P: ¿Que significan los prefijos en los commits (feat, test, ci)?**
R: Es la convencion **Conventional Commits**. Cada prefijo indica el tipo de cambio:
- `feat:` nueva funcionalidad
- `test:` tests nuevos
- `ci:` configuracion de CI/CD
- `docs:` documentacion
- `perf:` performance
Esto facilita leer el historial y generar changelogs automaticos.

**P: ¿Que pasa si la demo de OrangeHRM esta caida?**
R: Los tests E2E y API dependen de la demo publica. Si esta caida, los pipelines fallan. En un proyecto real, tendriamos un entorno de staging propio. Para la presentacion, los tests se ejecutan localmente primero y los resultados se guardan como evidencia.

**P: ¿Como garantizas que no se suban credenciales al repo?**
R: Tres barreras:
1. `.gitignore` excluye archivos `.env`
2. Las credenciales de BrowserStack se leen de variables de entorno o config.properties (que puede tener placeholders)
3. En CI, se usan GitHub Secrets que estan encriptados y ocultos en los logs
