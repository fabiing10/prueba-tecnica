# OrangeHRM Test Automation Suite

![CI E2E](https://github.com/user/prueba-tecnica/actions/workflows/ui-tests.yml/badge.svg)
![CI API](https://github.com/user/prueba-tecnica/actions/workflows/api-tests.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-blue)
![Selenium](https://img.shields.io/badge/Selenium-4-green)

## Descripcion

Suite completa de automatizacion de pruebas para [OrangeHRM Demo](https://opensource-demo.orangehrmlive.com) cubriendo 4 pilares: E2E UI, API, Performance y CI/CD.

## Stack Tecnologico

| Pilar | Tecnologia |
|-------|-----------|
| E2E UI | Selenium WebDriver 4 + Page Object Model |
| API | RestAssured 5 |
| Performance | k6 |
| Reportes | Allure Reports |
| Runner | JUnit 5 |
| CI/CD | GitHub Actions |
| Cross-browser | BrowserStack |

## Prerequisitos

- Java 17 (JDK)
- Maven 3.8+
- Chrome o Firefox (para ejecucion local)
- k6 (para pruebas de performance): `brew install k6`

## Setup Local

```bash
git clone <repo-url>
cd prueba-tecnica
mvn dependency:resolve
```

## Ejecucion de Tests

### E2E Tests (local, headless)
```bash
mvn clean verify -P local
```

### E2E Tests (BrowserStack)
```bash
export BROWSERSTACK_USERNAME=<tu-usuario>
export BROWSERSTACK_ACCESS_KEY=<tu-key>
mvn clean verify -P browserstack
```

### API Tests
```bash
mvn clean verify -Dtest="com.orangehrm.tests.api.**"
```

### Performance Tests
```bash
k6 run performance/scripts/login-load-test.js
```

## Reportes

### Allure Reports
```bash
mvn allure:serve
```
Los resultados se generan en `target/allure-results/`.

### Performance Report
Se genera automaticamente en `performance/reports/summary.html` al ejecutar k6.

## Estructura del Proyecto

```
prueba-tecnica/
├── .github/workflows/      # CI/CD pipelines
├── src/main/java/           # Page Objects, utils, models
├── src/test/java/           # E2E y API tests
├── src/test/resources/      # Configuracion y test data
├── performance/             # Scripts k6 y reportes
└── docs/                    # Documentacion y bug reports
```

## Autor

Fabian Zapata
