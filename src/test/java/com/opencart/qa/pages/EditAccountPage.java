package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EditAccountPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("input-firstname");
    private static final By LAST_NAME_INPUT = By.id("input-lastname");
    private static final By EMAIL_INPUT = By.id("input-email");
    private static final By CONTINUE_BUTTON = By.cssSelector("#form-customer button[type='submit']");

    private static final By ALERT_SUCCESS = By.cssSelector("#alert .alert-success, .alert-success");
    private static final By ALERT_DANGER = By.cssSelector("#alert .alert-danger, .alert-danger");
    private static final By FIRST_NAME_ERROR = By.id("error-firstname");
    private static final By LAST_NAME_ERROR = By.id("error-lastname");
    private static final By EMAIL_ERROR = By.id("error-email");

    public EditAccountPage(WebDriver driver) {
        super(driver);
    }

    public String updateNameExpectingSuccess(String firstName, String lastName) {
        type(FIRST_NAME_INPUT, firstName);
        type(LAST_NAME_INPUT, lastName);
        click(CONTINUE_BUTTON);
        return getText(ALERT_SUCCESS);
    }

    public boolean updateExpectingValidationError(String firstName, String lastName, String email) {
        type(FIRST_NAME_INPUT, firstName);
        type(LAST_NAME_INPUT, lastName);
        if (email != null) {
            type(EMAIL_INPUT, email);
        }
        click(CONTINUE_BUTTON);
        return wait.until(d ->
                isPresentAndVisibleNow(ALERT_DANGER)
                        || isNonEmpty(FIRST_NAME_ERROR)
                        || isNonEmpty(LAST_NAME_ERROR)
                        || isNonEmpty(EMAIL_ERROR)
        );
    }

    public String getFirstNameValue() {
        return waitForVisible(FIRST_NAME_INPUT).getDomProperty("value");
    }

    public String getLastNameValue() {
        return waitForVisible(LAST_NAME_INPUT).getDomProperty("value");
    }

    private boolean isNonEmpty(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(el -> el.isDisplayed() && !el.getText().trim().isEmpty());
    }
}
