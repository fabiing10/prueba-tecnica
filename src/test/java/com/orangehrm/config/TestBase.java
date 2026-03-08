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
