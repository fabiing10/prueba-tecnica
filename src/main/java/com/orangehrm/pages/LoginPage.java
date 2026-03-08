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
