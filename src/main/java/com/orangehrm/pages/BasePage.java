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
        waitForFormLoader();
        WebElement element = wait.waitForClickable(locator);
        scrollToElement(element);
        element.click();
    }

    protected void sendKeys(By locator, String text) {
        waitForFormLoader();
        WebElement element = wait.waitForVisible(locator);
        scrollToElement(element);
        element.clear();
        element.sendKeys(text);
    }

    protected void waitForFormLoader() {
        By formLoader = By.cssSelector(".oxd-form-loader");
        try {
            wait.waitForInvisible(formLoader);
        } catch (Exception ignored) {
        }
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
        }
    }

    protected void navigateToModule(String moduleName) {
        By menuItem = By.xpath("//span[contains(@class,'oxd-main-menu-item--name') and text()='" + moduleName + "']");
        click(menuItem);
    }
}
