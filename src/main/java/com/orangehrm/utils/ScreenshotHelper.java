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
