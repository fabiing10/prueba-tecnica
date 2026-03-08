# OrangeHRM Test Automation — Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build a complete test automation suite for OrangeHRM covering E2E UI, API, Performance, and CI/CD.

**Architecture:** Maven project with Selenium WebDriver + Page Object Model for E2E, RestAssured for API tests, k6 for performance, Allure for reporting. Three Maven profiles (local, browserstack, ci) control execution environment.

**Tech Stack:** Java 17, JUnit 5, Selenium 4, RestAssured 5, Allure Reports, k6, GitHub Actions

---

### Task 1: Project Foundation — pom.xml

**Files:**
- Create: `pom.xml`

**Step 1: Create `pom.xml` with all dependencies and profiles**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.orangehrm</groupId>
    <artifactId>orangehrm-test-automation</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>OrangeHRM Test Automation</name>
    <description>E2E, API, Performance and CI/CD test automation for OrangeHRM</description>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

        <!-- Dependency versions -->
        <selenium.version>4.27.0</selenium.version>
        <webdrivermanager.version>5.9.2</webdrivermanager.version>
        <junit.version>5.11.4</junit.version>
        <restassured.version>5.5.0</restassured.version>
        <allure.version>2.29.1</allure.version>
        <aspectj.version>1.9.22.1</aspectj.version>

        <!-- Plugin versions -->
        <maven-surefire.version>3.5.2</maven-surefire.version>
        <maven-failsafe.version>3.5.2</maven-failsafe.version>
        <allure-maven.version>2.14.0</allure-maven.version>

        <!-- Default profile settings -->
        <browser>chrome</browser>
        <headless>true</headless>
    </properties>

    <dependencies>
        <!-- Selenium -->
        <dependency>
            <groupId>org.seleniumhq.selenium</groupId>
            <artifactId>selenium-java</artifactId>
            <version>${selenium.version}</version>
        </dependency>

        <!-- WebDriverManager -->
        <dependency>
            <groupId>io.github.bonigarcia</groupId>
            <artifactId>webdrivermanager</artifactId>
            <version>${webdrivermanager.version}</version>
        </dependency>

        <!-- JUnit 5 -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>

        <!-- RestAssured -->
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <version>${restassured.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>json-schema-validator</artifactId>
            <version>${restassured.version}</version>
            <scope>test</scope>
        </dependency>

        <!-- Allure -->
        <dependency>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-junit5</artifactId>
            <version>${allure.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-rest-assured</artifactId>
            <version>${allure.version}</version>
            <scope>test</scope>
        </dependency>

        <!-- Jackson for JSON -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.18.2</version>
        </dependency>

        <!-- SLF4J for logging -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-simple</artifactId>
            <version>2.0.16</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>${maven-surefire.version}</version>
                <configuration>
                    <systemPropertyVariables>
                        <browser>${browser}</browser>
                        <headless>${headless}</headless>
                    </systemPropertyVariables>
                    <argLine>
                        -javaagent:"${settings.localRepository}/org/aspectj/aspectjweaver/${aspectj.version}/aspectjweaver-${aspectj.version}.jar"
                    </argLine>
                </configuration>
                <dependencies>
                    <dependency>
                        <groupId>org.aspectj</groupId>
                        <artifactId>aspectjweaver</artifactId>
                        <version>${aspectj.version}</version>
                    </dependency>
                </dependencies>
            </plugin>
            <plugin>
                <groupId>io.qameta.allure</groupId>
                <artifactId>allure-maven</artifactId>
                <version>${allure-maven.version}</version>
                <configuration>
                    <reportVersion>${allure.version}</reportVersion>
                    <resultsDirectory>${project.build.directory}/allure-results</resultsDirectory>
                </configuration>
            </plugin>
        </plugins>
    </build>

    <profiles>
        <!-- Local profile (default) -->
        <profile>
            <id>local</id>
            <activation>
                <activeByDefault>true</activeByDefault>
            </activation>
            <properties>
                <browser>chrome</browser>
                <headless>true</headless>
            </properties>
        </profile>

        <!-- BrowserStack profile -->
        <profile>
            <id>browserstack</id>
            <properties>
                <browser>browserstack</browser>
                <headless>false</headless>
            </properties>
        </profile>

        <!-- CI profile -->
        <profile>
            <id>ci</id>
            <properties>
                <browser>chrome</browser>
                <headless>true</headless>
            </properties>
        </profile>
    </profiles>
</project>
```

**Step 2: Verify Maven resolves dependencies**

Run: `mvn dependency:resolve -q`
Expected: BUILD SUCCESS, all dependencies downloaded.

**Step 3: Commit**

```bash
git add pom.xml
git commit -m "feat: add Maven project with Selenium, JUnit5, RestAssured, Allure"
```

---

### Task 2: Project Configuration Files

**Files:**
- Create: `src/test/resources/config.properties`
- Create: `src/test/resources/browserstack.yml`
- Modify: `.gitignore` (add Java/Maven entries)

**Step 1: Create `src/test/resources/config.properties`**

```properties
# Application
base.url=https://opensource-demo.orangehrmlive.com/web/index.php
api.base.url=https://opensource-demo.orangehrmlive.com

# Credentials
default.username=Admin
default.password=admin123

# Timeouts (seconds)
explicit.wait=15
page.load.timeout=30

# Screenshots
screenshot.dir=target/screenshots

# Test data
profile.photo.path=src/test/resources/testdata/profile_photo.jpg
```

**Step 2: Create `src/test/resources/browserstack.yml`**

```yaml
userName: ${BROWSERSTACK_USERNAME}
accessKey: ${BROWSERSTACK_ACCESS_KEY}

platforms:
  - browserName: Chrome
    browserVersion: latest
    os: Windows
    osVersion: 11
  - browserName: Firefox
    browserVersion: latest
    os: Windows
    osVersion: 11

parallelsPerPlatform: 2
browserstackLocal: false

buildName: OrangeHRM E2E Tests
projectName: OrangeHRM Test Automation
```

**Step 3: Copy profile photo to test resources**

Run: `mkdir -p src/test/resources/testdata && cp imagen-perfil.png src/test/resources/testdata/profile_photo.jpg`

Note: We rename to .jpg as referenced in config. The file is a PNG but Selenium sendKeys sends the file bytes regardless of extension. If OrangeHRM rejects it, rename back to .png and update config.properties.

**Step 4: Update `.gitignore` — append Java/Maven entries**

Add these lines to the end of `.gitignore`:

```gitignore
# Java / Maven
target/
*.class
*.jar
*.war
*.ear
*.iml
.idea/
.settings/
.classpath
.project

# Allure
allure-results/
allure-report/

# Performance reports (generated)
performance/reports/*.json
performance/reports/*.html
```

**Step 5: Commit**

```bash
git add src/test/resources/config.properties src/test/resources/browserstack.yml src/test/resources/testdata/profile_photo.jpg .gitignore
git commit -m "feat: add project configuration, BrowserStack setup, and test data"
```

---

### Task 3: Utility Classes — ConfigReader and WaitHelper

**Files:**
- Create: `src/main/java/com/orangehrm/utils/ConfigReader.java`
- Create: `src/main/java/com/orangehrm/utils/WaitHelper.java`

**Step 1: Create `ConfigReader.java`**

```java
package com.orangehrm.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("config.properties not found in classpath");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    public static int getInt(String key) {
        return Integer.parseInt(properties.getProperty(key));
    }
}
```

**Step 2: Create `WaitHelper.java`**

```java
package com.orangehrm.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WaitHelper {

    private final WebDriverWait wait;

    public WaitHelper(WebDriver driver) {
        int timeout = ConfigReader.getInt("explicit.wait");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean waitForInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public void waitForUrlContains(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }
}
```

**Step 3: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add src/main/java/com/orangehrm/utils/
git commit -m "feat: add ConfigReader and WaitHelper utilities"
```

---

### Task 4: DriverFactory and ScreenshotHelper

**Files:**
- Create: `src/main/java/com/orangehrm/utils/DriverFactory.java`
- Create: `src/main/java/com/orangehrm/utils/ScreenshotHelper.java`

**Step 1: Create `DriverFactory.java`**

```java
package com.orangehrm.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class DriverFactory {

    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThread.get();
    }

    public static WebDriver createDriver() {
        String browser = System.getProperty("browser", ConfigReader.get("browser") != null ? ConfigReader.get("browser") : "chrome");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));

        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "browserstack":
                driver = createBrowserStackDriver();
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOptions);
                break;
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--window-size=1920,1080");
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(ConfigReader.getInt("page.load.timeout")));
        driverThread.set(driver);
        return driver;
    }

    private static WebDriver createBrowserStackDriver() {
        String username = System.getenv("BROWSERSTACK_USERNAME");
        String accessKey = System.getenv("BROWSERSTACK_ACCESS_KEY");

        ChromeOptions options = new ChromeOptions();
        options.setCapability("bstack:options", new java.util.HashMap<>() {{
            put("os", "Windows");
            put("osVersion", "11");
            put("browserVersion", "latest");
            put("projectName", "OrangeHRM Test Automation");
            put("buildName", "E2E Tests");
        }});

        try {
            return new RemoteWebDriver(
                    new URL("https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub"),
                    options);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid BrowserStack URL", e);
        }
    }

    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            driver.quit();
            driverThread.remove();
        }
    }
}
```

**Step 2: Create `ScreenshotHelper.java`**

```java
package com.orangehrm.utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ScreenshotHelper {

    public static void takeScreenshot(WebDriver driver, String name) {
        if (driver == null) return;

        byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

        // Attach to Allure report
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), ".png");

        // Save to filesystem
        try {
            Path screenshotDir = Paths.get(ConfigReader.get("screenshot.dir"));
            Files.createDirectories(screenshotDir);
            Files.write(screenshotDir.resolve(name + ".png"), screenshot);
        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
        }
    }
}
```

**Step 3: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add src/main/java/com/orangehrm/utils/DriverFactory.java src/main/java/com/orangehrm/utils/ScreenshotHelper.java
git commit -m "feat: add DriverFactory with BrowserStack support and ScreenshotHelper"
```

---

### Task 5: BasePage

**Files:**
- Create: `src/main/java/com/orangehrm/pages/BasePage.java`

**Step 1: Create `BasePage.java`**

```java
package com.orangehrm.pages;

import com.orangehrm.utils.WaitHelper;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitHelper wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }

    protected void click(By locator) {
        WebElement element = wait.waitForClickable(locator);
        scrollToElement(element);
        element.click();
    }

    protected void sendKeys(By locator, String text) {
        WebElement element = wait.waitForVisible(locator);
        scrollToElement(element);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return wait.waitForVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return wait.waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }

    protected void waitForToastToDisappear() {
        By toastLocator = By.cssSelector(".oxd-toast");
        try {
            wait.waitForInvisible(toastLocator);
        } catch (Exception ignored) {
            // Toast may not appear
        }
    }

    protected void navigateToModule(String moduleName) {
        By menuItem = By.xpath("//span[contains(@class,'oxd-main-menu-item--name') and text()='" + moduleName + "']");
        click(menuItem);
    }
}
```

**Step 2: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/orangehrm/pages/BasePage.java
git commit -m "feat: add BasePage with common page interactions"
```

---

### Task 6: LoginPage

**Files:**
- Create: `src/main/java/com/orangehrm/pages/LoginPage.java`

**Step 1: Create `LoginPage.java`**

```java
package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.name("username");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By DASHBOARD_HEADER = By.cssSelector(".oxd-topbar-header-breadcrumb h6");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String username, String password) {
        sendKeys(USERNAME_INPUT, username);
        sendKeys(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }

    public boolean isLoggedIn() {
        try {
            String headerText = getText(DASHBOARD_HEADER);
            return headerText.contains("Dashboard");
        } catch (Exception e) {
            return false;
        }
    }
}
```

**Step 2: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/orangehrm/pages/LoginPage.java
git commit -m "feat: add LoginPage with login and dashboard verification"
```

---

### Task 7: PIMPage

**Files:**
- Create: `src/main/java/com/orangehrm/pages/PIMPage.java`

**Step 1: Create `PIMPage.java`**

```java
package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PIMPage extends BasePage {

    private static final By ADD_BUTTON = By.cssSelector(".oxd-button--secondary[href*='addEmployee'], button.oxd-button--secondary");
    private static final By FIRST_NAME_INPUT = By.name("firstName");
    private static final By LAST_NAME_INPUT = By.name("lastName");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By EMPLOYEE_ID_INPUT = By.cssSelector(".oxd-grid-item:nth-child(3) input.oxd-input");
    private static final By PERSONAL_DETAILS_HEADER = By.cssSelector("h6.orangehrm-main-title");

    public PIMPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToPIM() {
        navigateToModule("PIM");
    }

    public void clickAddEmployee() {
        // Wait for PIM page to load, then click Add
        By addBtn = By.cssSelector("button.oxd-button--secondary");
        click(addBtn);
    }

    public String addEmployee(String firstName, String lastName) {
        wait.waitForVisible(FIRST_NAME_INPUT);
        sendKeys(FIRST_NAME_INPUT, firstName);
        sendKeys(LAST_NAME_INPUT, lastName);

        // Capture employee ID before saving
        String employeeId = driver.findElement(EMPLOYEE_ID_INPUT).getAttribute("value");

        click(SAVE_BUTTON);

        // Wait for navigation to employee profile
        wait.waitForVisible(PERSONAL_DETAILS_HEADER);
        waitForToastToDisappear();

        return employeeId;
    }
}
```

**Step 2: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/orangehrm/pages/PIMPage.java
git commit -m "feat: add PIMPage with employee creation flow"
```

---

### Task 8: EmployeeProfilePage

**Files:**
- Create: `src/main/java/com/orangehrm/pages/EmployeeProfilePage.java`

**Step 1: Create `EmployeeProfilePage.java`**

```java
package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.nio.file.Paths;

public class EmployeeProfilePage extends BasePage {

    private static final By PROFILE_IMAGE = By.cssSelector(".employee-image img, .orangehrm-edit-employee-image img");
    private static final By FILE_INPUT = By.cssSelector("input[type='file']");
    private static final By UPLOAD_SAVE_BUTTON = By.cssSelector(".orangehrm-edit-employee-image button[type='submit']");

    public EmployeeProfilePage(WebDriver driver) {
        super(driver);
    }

    public String getCurrentImageSrc() {
        WebElement img = wait.waitForVisible(PROFILE_IMAGE);
        return img.getAttribute("src");
    }

    public void uploadPhoto(String relativePath) {
        String absolutePath = Paths.get(relativePath).toAbsolutePath().toString();
        WebElement fileInput = driver.findElement(FILE_INPUT);
        fileInput.sendKeys(absolutePath);
        click(UPLOAD_SAVE_BUTTON);
        waitForToastToDisappear();
    }
}
```

**Step 2: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/orangehrm/pages/EmployeeProfilePage.java
git commit -m "feat: add EmployeeProfilePage with photo upload"
```

---

### Task 9: DirectoryPage

**Files:**
- Create: `src/main/java/com/orangehrm/pages/DirectoryPage.java`

**Step 1: Create `DirectoryPage.java`**

```java
package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DirectoryPage extends BasePage {

    private static final By NAME_INPUT = By.cssSelector(".oxd-autocomplete-text-input input");
    private static final By AUTOCOMPLETE_OPTION = By.cssSelector(".oxd-autocomplete-option span");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESULT_CARD = By.cssSelector(".orangehrm-directory-card-header .orangehrm-directory-card-name");
    private static final By NO_RECORDS = By.cssSelector(".orangehrm-no-records-found");

    public DirectoryPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToDirectory() {
        navigateToModule("Directory");
    }

    public void searchByName(String name) {
        wait.waitForVisible(NAME_INPUT);
        sendKeys(NAME_INPUT, name);

        // Wait for autocomplete dropdown and select first option
        wait.waitForVisible(AUTOCOMPLETE_OPTION);
        click(AUTOCOMPLETE_OPTION);

        click(SEARCH_BUTTON);
    }

    public String getFirstResultName() {
        return getText(RESULT_CARD);
    }

    public boolean hasResults() {
        try {
            wait.waitForVisible(RESULT_CARD);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

**Step 2: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/orangehrm/pages/DirectoryPage.java
git commit -m "feat: add DirectoryPage with autocomplete search"
```

---

### Task 10: TestBase and E2E Test

**Files:**
- Create: `src/test/java/com/orangehrm/config/TestBase.java`
- Create: `src/test/java/com/orangehrm/tests/e2e/EmployeeCreationE2ETest.java`

**Step 1: Create `TestBase.java`**

```java
package com.orangehrm.config;

import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.DriverFactory;
import com.orangehrm.utils.ScreenshotHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.WebDriver;

public abstract class TestBase {

    protected WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = DriverFactory.createDriver();
        driver.get(ConfigReader.get("base.url"));
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        if (driver != null) {
            ScreenshotHelper.takeScreenshot(driver, testInfo.getDisplayName());
            DriverFactory.quitDriver();
        }
    }
}
```

**Step 2: Create `EmployeeCreationE2ETest.java`**

```java
package com.orangehrm.tests.e2e;

import com.orangehrm.config.TestBase;
import com.orangehrm.pages.*;
import com.orangehrm.utils.ConfigReader;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Epic("OrangeHRM E2E")
@Feature("Employee Management")
public class EmployeeCreationE2ETest extends TestBase {

    @Test
    @DisplayName("Complete employee creation flow: Login → Create → Upload Photo → Search in Directory")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Create employee and verify in directory")
    void testCompleteEmployeeCreationFlow() {
        String uniqueFirstName = "Test" + UUID.randomUUID().toString().substring(0, 6);
        String lastName = "Automation";

        // Step 1: Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(
                ConfigReader.get("default.username"),
                ConfigReader.get("default.password"));
        assertTrue(loginPage.isLoggedIn(), "Login should succeed — dashboard visible");

        // Step 2: Create Employee
        PIMPage pimPage = new PIMPage(driver);
        pimPage.navigateToPIM();
        pimPage.clickAddEmployee();
        String employeeId = pimPage.addEmployee(uniqueFirstName, lastName);
        assertNotNull(employeeId, "Employee ID should be generated");
        assertFalse(employeeId.isEmpty(), "Employee ID should not be empty");

        // Step 3: Upload Photo
        EmployeeProfilePage profilePage = new EmployeeProfilePage(driver);
        String originalSrc = profilePage.getCurrentImageSrc();
        profilePage.uploadPhoto(ConfigReader.get("profile.photo.path"));
        String newSrc = profilePage.getCurrentImageSrc();
        assertNotEquals(originalSrc, newSrc, "Profile image src should change after upload");

        // Step 4: Search in Directory
        DirectoryPage directoryPage = new DirectoryPage(driver);
        directoryPage.navigateToDirectory();
        directoryPage.searchByName(uniqueFirstName);
        assertTrue(directoryPage.hasResults(), "Directory should show results for created employee");
        String resultName = directoryPage.getFirstResultName();
        assertTrue(resultName.contains(uniqueFirstName),
                "Directory result should contain employee name: " + uniqueFirstName);
    }
}
```

**Step 3: Verify compilation**

Run: `mvn test-compile -q`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add src/test/java/com/orangehrm/
git commit -m "feat: add TestBase and EmployeeCreation E2E test"
```

---

### Task 11: Employee Model (POJO)

**Files:**
- Create: `src/main/java/com/orangehrm/models/Employee.java`

**Step 1: Create `Employee.java`**

```java
package com.orangehrm.models;

public class Employee {

    private String firstName;
    private String lastName;
    private String employeeId;

    public Employee() {}

    public Employee(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
}
```

**Step 2: Verify compilation**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/orangehrm/models/Employee.java
git commit -m "feat: add Employee POJO model"
```

---

### Task 12: API Tests — LoginApiTest

**Files:**
- Create: `src/test/java/com/orangehrm/tests/api/LoginApiTest.java`

**Step 1: Create `LoginApiTest.java`**

```java
package com.orangehrm.tests.api;

import com.orangehrm.utils.ConfigReader;
import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("OrangeHRM API")
@Feature("Authentication")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
    }

    @Test
    @Order(1)
    @DisplayName("Login with valid credentials returns session cookie")
    @Severity(SeverityLevel.BLOCKER)
    void testLoginSuccess() {
        Response response = given()
                .contentType(ContentType.URLENC)
                .formParam("username", ConfigReader.get("default.username"))
                .formParam("password", ConfigReader.get("default.password"))
                .redirects().follow(false)
                .when()
                .post("/web/index.php/auth/validate");

        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 302 || statusCode == 200,
                "Login should return 302 or 200, got: " + statusCode);

        String cookies = response.getHeaders().toString();
        assertTrue(cookies.contains("orangehrm") || cookies.contains("PHPSESSID"),
                "Response should contain session cookie");
    }

    @Test
    @Order(2)
    @DisplayName("Login with invalid credentials fails")
    @Severity(SeverityLevel.CRITICAL)
    void testLoginFailure() {
        Response response = given()
                .contentType(ContentType.URLENC)
                .formParam("username", "invalidUser")
                .formParam("password", "invalidPass")
                .redirects().follow(true)
                .when()
                .post("/web/index.php/auth/validate");

        String body = response.getBody().asString();
        assertTrue(body.contains("Invalid credentials") || response.getStatusCode() != 200
                        || body.contains("login"),
                "Invalid login should not grant access");
    }
}
```

**Step 2: Verify compilation**

Run: `mvn test-compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/test/java/com/orangehrm/tests/api/LoginApiTest.java
git commit -m "feat: add LoginApiTest with success and failure scenarios"
```

---

### Task 13: API Tests — EmployeeApiTest

**Files:**
- Create: `src/test/java/com/orangehrm/tests/api/EmployeeApiTest.java`

**Step 1: Create `EmployeeApiTest.java`**

```java
package com.orangehrm.tests.api;

import com.orangehrm.utils.ConfigReader;
import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;

import java.util.UUID;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("OrangeHRM API")
@Feature("Employee Management")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EmployeeApiTest {

    private static Cookies sessionCookies;
    private static RequestSpecification authSpec;
    private static int createdEmployeeNumber;
    private static final String UNIQUE_FIRST_NAME = "Api" + UUID.randomUUID().toString().substring(0, 6);
    private static final String LAST_NAME = "TestAuto";

    @BeforeAll
    static void authenticateAndSetup() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");

        // Authenticate to get session cookies
        Response loginResponse = given()
                .contentType(ContentType.URLENC)
                .formParam("username", ConfigReader.get("default.username"))
                .formParam("password", ConfigReader.get("default.password"))
                .redirects().follow(true)
                .when()
                .post("/web/index.php/auth/validate");

        sessionCookies = loginResponse.getDetailedCookies();

        // Build authenticated request spec
        authSpec = given()
                .cookies(sessionCookies)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    @Test
    @Order(1)
    @DisplayName("Create employee via API returns employee number")
    @Severity(SeverityLevel.CRITICAL)
    void testCreateEmployee() {
        String body = """
                {
                    "firstName": "%s",
                    "lastName": "%s"
                }
                """.formatted(UNIQUE_FIRST_NAME, LAST_NAME);

        Response response = given()
                .spec(authSpec)
                .body(body)
                .when()
                .post("/web/index.php/api/v2/pim/employees");

        assertEquals(200, response.getStatusCode(),
                "Create employee should return 200");

        createdEmployeeNumber = response.jsonPath().getInt("data.empNumber");
        assertTrue(createdEmployeeNumber > 0,
                "Employee number should be positive: " + createdEmployeeNumber);

        response.then()
                .body("data.firstName", equalTo(UNIQUE_FIRST_NAME))
                .body("data.lastName", equalTo(LAST_NAME));
    }

    @Test
    @Order(2)
    @DisplayName("Get employee by number returns correct data")
    @Severity(SeverityLevel.CRITICAL)
    void testGetEmployeeById() {
        assertTrue(createdEmployeeNumber > 0, "Employee must be created first");

        given()
                .spec(authSpec)
                .when()
                .get("/web/index.php/api/v2/pim/employees/" + createdEmployeeNumber)
                .then()
                .statusCode(200)
                .body("data.firstName", equalTo(UNIQUE_FIRST_NAME))
                .body("data.lastName", equalTo(LAST_NAME));
    }

    @Test
    @Order(3)
    @DisplayName("Search employee by name returns results")
    @Severity(SeverityLevel.NORMAL)
    void testSearchEmployee() {
        given()
                .spec(authSpec)
                .queryParam("nameOrId", UNIQUE_FIRST_NAME)
                .when()
                .get("/web/index.php/api/v2/pim/employees")
                .then()
                .statusCode(200)
                .body("data", hasSize(greaterThan(0)));
    }
}
```

**Step 2: Verify compilation**

Run: `mvn test-compile -q`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/test/java/com/orangehrm/tests/api/EmployeeApiTest.java
git commit -m "feat: add EmployeeApiTest with CRUD operations"
```

---

### Task 14: Performance Script (k6)

**Files:**
- Create: `performance/scripts/login-load-test.js`

**Step 1: Create `performance/scripts/login-load-test.js`**

```javascript
import http from 'k6/http';
import { check, sleep } from 'k6';
import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';

export const options = {
    stages: [
        { duration: '1m', target: 50 },   // Ramp-up to 50 users
        { duration: '4m', target: 50 },   // Sustain 50 users
        { duration: '30s', target: 0 },   // Ramp-down
    ],
    thresholds: {
        http_req_duration: ['p(95)<3000', 'avg<1500'],
        http_req_failed: ['rate<0.10'],
    },
};

const BASE_URL = 'https://opensource-demo.orangehrmlive.com';

export default function () {
    // Step 1: Login
    const loginPayload = {
        username: 'Admin',
        password: 'admin123',
    };

    const loginRes = http.post(
        `${BASE_URL}/web/index.php/auth/validate`,
        loginPayload,
        { redirects: 5 }
    );

    check(loginRes, {
        'login status is 200 or 302': (r) => r.status === 200 || r.status === 302,
        'login has session cookie': (r) => r.cookies['orangehrm'] !== undefined || r.cookies['PHPSESSID'] !== undefined,
    });

    sleep(1);

    // Step 2: Access Dashboard
    const dashboardRes = http.get(`${BASE_URL}/web/index.php/dashboard/index`);

    check(dashboardRes, {
        'dashboard status is 200': (r) => r.status === 200,
    });

    sleep(1);

    // Step 3: Logout
    const logoutRes = http.get(`${BASE_URL}/web/index.php/auth/logout`);

    check(logoutRes, {
        'logout status is 200 or 302': (r) => r.status === 200 || r.status === 302,
    });

    // Think time
    sleep(3);
}

export function handleSummary(data) {
    return {
        'performance/reports/summary.html': htmlReport(data),
    };
}
```

**Step 2: Verify k6 is installed**

Run: `k6 version`
Expected: k6 version output. If not installed: `brew install k6`

**Step 3: Commit**

```bash
mkdir -p performance/reports
touch performance/reports/.gitkeep
git add performance/
git commit -m "feat: add k6 login load test with HTML report generation"
```

---

### Task 15: CI/CD Pipelines

**Files:**
- Create: `.github/workflows/ui-tests.yml`
- Create: `.github/workflows/api-tests.yml`

**Step 1: Create `.github/workflows/ui-tests.yml`**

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

      - name: Setup Java 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Setup Chrome
        uses: browser-actions/setup-chrome@v1

      - name: Run E2E Tests
        run: mvn clean verify -P ci -Dtest="com.orangehrm.tests.e2e.**"
        env:
          BROWSERSTACK_USERNAME: ${{ secrets.BROWSERSTACK_USERNAME }}
          BROWSERSTACK_ACCESS_KEY: ${{ secrets.BROWSERSTACK_ACCESS_KEY }}

      - name: Upload Allure Results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-results-e2e
          path: target/allure-results/
          retention-days: 30

      - name: Upload Screenshots
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: failure-screenshots
          path: target/screenshots/
          retention-days: 30
```

**Step 2: Create `.github/workflows/api-tests.yml`**

```yaml
name: OrangeHRM API Tests

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  api-tests:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - name: Setup Java 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Run API Tests
        run: mvn clean verify -P ci -Dtest="com.orangehrm.tests.api.**"

      - name: Upload Allure Results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-results-api
          path: target/allure-results/
          retention-days: 30
```

**Step 3: Commit**

```bash
git add .github/
git commit -m "ci: add GitHub Actions pipelines for E2E and API tests"
```

---

### Task 16: Update .gitignore and Final Configuration

**Files:**
- Modify: `.gitignore`

**Step 1: Append Java/Maven entries to `.gitignore`**

Add at end of file:

```gitignore
# Java / Maven
target/
*.class
*.jar
*.war
*.ear
*.iml

# Allure
allure-results/
allure-report/

# Performance reports (generated)
performance/reports/*.json
performance/reports/*.html
!performance/reports/.gitkeep
```

**Step 2: Commit**

```bash
git add .gitignore
git commit -m "chore: update gitignore with Java, Maven, and Allure entries"
```

---

### Task 17: Documentation — README.md

**Files:**
- Create: `README.md`

**Step 1: Create `README.md`**

```markdown
# OrangeHRM Test Automation Suite

![CI E2E](https://github.com/<user>/prueba-tecnica/actions/workflows/ui-tests.yml/badge.svg)
![CI API](https://github.com/<user>/prueba-tecnica/actions/workflows/api-tests.yml/badge.svg)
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
```

**Step 2: Create `docs/architecture.md`**

```markdown
# Arquitectura del Proyecto

## Patron de Diseno

**Page Object Model (POM):** Cada pagina de OrangeHRM tiene su propia clase que encapsula selectores y acciones. `BasePage` provee metodos comunes (click, sendKeys, wait, scroll).

## Flujo E2E

```
LoginPage → PIMPage → EmployeeProfilePage → DirectoryPage
    │           │              │                    │
    └ login()   └ addEmployee()└ uploadPhoto()      └ searchByName()
```

## API Architecture

```
RestAssured RequestSpecification (con session cookies)
    │
    ├── LoginApiTest (autenticacion)
    └── EmployeeApiTest (CRUD empleados)
```

## Perfiles Maven

- `local`: Chrome headless local (default)
- `browserstack`: Ejecucion remota en BrowserStack
- `ci`: Optimizado para GitHub Actions
```

**Step 3: Commit**

```bash
git add README.md docs/architecture.md
git commit -m "docs: add README and architecture documentation"
```

---

### Task 18: Run and Verify

**Step 1: Compile everything**

Run: `mvn clean test-compile -q`
Expected: BUILD SUCCESS

**Step 2: Run API tests first (lighter, no browser needed)**

Run: `mvn test -Dtest="com.orangehrm.tests.api.**" -P local`
Expected: 5 tests run, all PASS

**Step 3: Run E2E test (requires Chrome)**

Run: `mvn test -Dtest="com.orangehrm.tests.e2e.EmployeeCreationE2ETest" -P local`
Expected: 1 test run, PASS

**Step 4: Generate Allure report**

Run: `mvn allure:serve`
Expected: Browser opens with Allure report

**Step 5: Fix any failures**

If selectors are wrong, use the dev-browser skill to navigate to OrangeHRM and inspect the actual DOM. Update selectors in page objects accordingly.

**Step 6: Final commit**

```bash
git add -A
git commit -m "fix: adjust selectors and finalize test suite"
```

---

Plan complete and saved to `docs/plans/2026-03-07-orangehrm-implementation-plan.md`. Two execution options:

**1. Subagent-Driven (this session)** — I dispatch a fresh subagent per task, review between tasks, fast iteration.

**2. Parallel Session (separate)** — Open new session with executing-plans, batch execution with checkpoints.

Which approach?