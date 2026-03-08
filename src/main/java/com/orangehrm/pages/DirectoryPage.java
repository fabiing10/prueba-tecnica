package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DirectoryPage extends BasePage {

    private static final By NAME_INPUT = By.cssSelector(".oxd-autocomplete-text-input input");
    private static final By AUTOCOMPLETE_OPTION = By.cssSelector(".oxd-autocomplete-option span");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESULT_CARD = By.cssSelector(".orangehrm-directory-card-header");

    public DirectoryPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToDirectory() {
        navigateToModule("Directory");
    }

    public void searchByName(String name) {
        wait.waitForVisible(NAME_INPUT);
        sendKeys(NAME_INPUT, name);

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
