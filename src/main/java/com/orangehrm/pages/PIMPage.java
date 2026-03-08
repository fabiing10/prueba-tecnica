package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PIMPage extends BasePage {

    private static final By ADD_BUTTON = By.cssSelector("button.oxd-button--secondary[type='button']");
    private static final By FIRST_NAME_INPUT = By.name("firstName");
    private static final By LAST_NAME_INPUT = By.name("lastName");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By EMPLOYEE_ID_INPUT = By.cssSelector(".oxd-grid-2 .oxd-grid-item .oxd-input");
    private static final By PERSONAL_DETAILS_HEADER = By.xpath("//h6[text()='Personal Details']");

    public PIMPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToPIM() {
        navigateToModule("PIM");
    }

    public void clickAddEmployee() {
        click(ADD_BUTTON);
    }

    public String addEmployee(String firstName, String lastName) {
        wait.waitForVisible(FIRST_NAME_INPUT);
        sendKeys(FIRST_NAME_INPUT, firstName);
        sendKeys(LAST_NAME_INPUT, lastName);

        // Limpiar el ID autogenerado y asignar uno unico para evitar duplicados en la demo
        String employeeId = com.orangehrm.utils.TestDataProvider.employeeIdAleatorio();
        sendKeys(EMPLOYEE_ID_INPUT, employeeId);

        click(SAVE_BUTTON);

        // Esperar a que se cargue la pagina de detalles personales del empleado
        wait.waitForVisible(PERSONAL_DETAILS_HEADER);
        waitForToastToDisappear();

        return employeeId;
    }
}
