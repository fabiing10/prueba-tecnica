# OrangeHRM Test Automation — Design Document

## Decisions (Phase 0)

| # | Decision | Choice | Rationale |
|---|----------|--------|-----------|
| 1 | Framework | Selenium WebDriver + POM | Simple, direct, high ROI for tight deadline |
| 2 | Java | 17 (LTS) | Current standard, text blocks for JSON, full ecosystem support |
| 3 | Runner | JUnit 5 | Modern, extensible, native parameterized tests |
| 4 | API Testing | RestAssured (Maven) | Single project, fluent API, JSON Schema validation |
| 5 | Performance | k6 (JavaScript) | Readable scripts, git-friendly, built-in metrics |
| 6 | Reports | Allure Reports | Professional visuals, JUnit 5 integration, embedded screenshots |
| 7 | BrowserStack | Active account — full integration | Cross-browser remote execution |
| 8 | Repository | `prueba-tecnica` (existing) | Already created |

## Project Structure

```
prueba-tecnica/
├── .github/workflows/
│   ├── ui-tests.yml
│   └── api-tests.yml
├── src/
│   ├── main/java/com/orangehrm/
│   │   ├── pages/                # BasePage, LoginPage, PIMPage, EmployeeProfilePage, DirectoryPage
│   │   ├── utils/                # DriverFactory, ConfigReader, WaitHelper, ScreenshotHelper
│   │   └── models/               # Employee POJO
│   └── test/
│       ├── java/com/orangehrm/
│       │   ├── tests/e2e/        # EmployeeCreationE2ETest
│       │   ├── tests/api/        # LoginApiTest, EmployeeApiTest
│       │   └── config/           # TestBase
│       └── resources/
│           ├── config.properties
│           ├── browserstack.yml
│           └── testdata/profile_photo.jpg
├── performance/
│   ├── scripts/login-load-test.js
│   └── reports/
├── docs/
│   ├── bug-reports/
│   └── architecture.md
├── pom.xml
├── README.md
└── .gitignore
```

## Maven Dependencies

- `selenium-java` 4.x
- `webdrivermanager` (auto driver management)
- `junit-jupiter` 5.x
- `rest-assured` 5.x
- `allure-junit5`
- `json-schema-validator`

## Maven Profiles

- `local` (default) — Chrome local headless
- `browserstack` — Remote execution via BrowserStack
- `ci` — Optimized for GitHub Actions

## E2E Flow

Single chained test: **Login → Create Employee → Upload Photo → Search in Directory → Validate**

1. **Login**: Navigate to app, enter credentials (Admin/admin123), verify dashboard loads.
2. **Create Employee (PIM)**: Navigate to PIM, click Add, fill firstName (unique: "Test" + short UUID), fill lastName, save. Capture Employee ID.
3. **Upload Photo**: On employee profile, locate hidden file input, sendKeys with absolute path to `profile_photo.jpg`, save, verify `<img>` src changed.
4. **Search in Directory**: Navigate to Directory, type employee name in autocomplete, select suggestion, click Search, validate results show correct employee.

Failure handling: automatic screenshot on assertion failure via `@AfterEach` + ScreenshotHelper, captured as Allure attachments.

## API Tests

### Authentication Strategy

1. `POST /web/index.php/auth/validate` with form data
2. Capture session cookies (`PHPSESSID`, `orangehrm`)
3. Reuse via RestAssured `RequestSpecification`

### Test Cases

**LoginApiTest:**
- `testLoginSuccess` — Valid credentials → status 302/200, cookie present
- `testLoginFailure` — Invalid credentials → no valid session

**EmployeeApiTest** (ordered execution):
- `testCreateEmployee` — POST `/api/v2/pim/employees` → status 200, empNumber in response
- `testGetEmployeeById` — GET with created ID → data matches
- `testSearchEmployee` — GET with name query → employee in results

### Validations per test:
- Status code
- JSON Schema validation
- Business data assertions

## Performance Testing (k6)

### Flow
1. POST login → 2. GET dashboard → 3. GET logout → 4. Sleep 3s

### Load Profile
- Ramp-up: 0 → 50 users in 60s
- Sustain: 50 users for 240s
- Ramp-down: 50 → 0 users in 30s

### Thresholds
- `http_req_duration` p95 < 3000ms
- `http_req_failed` rate < 10%
- `http_req_duration` avg < 1500ms

### Report
JSON output converted to HTML via k6-reporter.

**Disclaimer**: OrangeHRM is a shared public demo; performance results reflect demo server state, not a controlled environment.

## CI/CD Pipelines

### ui-tests.yml
Trigger: push to main/develop, PRs to main.
Steps: Checkout → Java 17 → Chrome → Maven cache → `mvn clean verify -P ci` → Upload Allure results → Upload screenshots on failure.

### api-tests.yml
Same trigger. Runs only API test classes.

### Secrets Required
- `BROWSERSTACK_USERNAME`
- `BROWSERSTACK_ACCESS_KEY`

### k6 in CI
Not included by default — running 50 concurrent users against a public demo from CI is unreliable and potentially abusive. Run manually in local. Trivial to add via `grafana/k6-action` for owned environments.
