package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.nio.file.Paths;

public class EmployeeProfilePage extends BasePage {

    private static final By PROFILE_IMAGE = By.cssSelector("img.employee-image");
    private static final By FILE_INPUT = By.cssSelector("input[type='file']");
    private static final By UPLOAD_SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By PHOTOGRAPH_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");

    public EmployeeProfilePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToPhotographPage() {
        String currentUrl = driver.getCurrentUrl();
        String photoUrl = currentUrl.replace("viewPersonalDetails", "viewPhotograph");
        driver.get(photoUrl);
        wait.waitForVisible(PHOTOGRAPH_HEADING);
    }

    public String getCurrentImageSrc() {
        WebElement img = wait.waitForVisible(PROFILE_IMAGE);
        return img.getAttribute("src");
    }

    public boolean uploadPhoto(String relativePath) {
        String absolutePath = Paths.get(relativePath).toAbsolutePath().toString();
        WebElement fileInput = driver.findElement(FILE_INPUT);
        fileInput.sendKeys(absolutePath);
        click(UPLOAD_SAVE_BUTTON);
        try {
            wait.waitForVisible(SUCCESS_TOAST);
            waitForToastToDisappear();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
