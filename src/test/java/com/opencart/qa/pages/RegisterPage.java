package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class RegisterPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("input-firstname");
    private static final By LAST_NAME_INPUT = By.id("input-lastname");
    private static final By EMAIL_INPUT = By.id("input-email");
    private static final By PASSWORD_INPUT = By.id("input-password");
    private static final By PRIVACY_POLICY_CHECKBOX = By.cssSelector("input[name='agree']");
    private static final By CONTINUE_BUTTON = By.cssSelector("#form-register button[type='submit']");

    private static final By ALERT_DANGER = By.cssSelector("#alert .alert-danger, .alert-danger");
    private static final By FIRST_NAME_ERROR = By.id("error-firstname");
    private static final By LAST_NAME_ERROR = By.id("error-lastname");
    private static final By EMAIL_ERROR = By.id("error-email");
    private static final By PASSWORD_ERROR = By.id("error-password");
    private static final By PAGE_HEADING = By.cssSelector("#content h1");
    private static final By SUCCESS_CONTINUE_BUTTON = By.cssSelector("#common-success a.btn-primary");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage openDirectly(String baseUrl) {
        driver.get(baseUrl + "/index.php?route=account/register");
        waitForVisible(FIRST_NAME_INPUT);
        return this;
    }

    public RegisterPage fillForm(String firstName, String lastName, String email, String password, boolean agreePolicy) {
        type(FIRST_NAME_INPUT, firstName);
        type(LAST_NAME_INPUT, lastName);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);

        WebElement checkbox = waitForClickable(PRIVACY_POLICY_CHECKBOX);
        if (checkbox.isSelected() != agreePolicy) {
            click(PRIVACY_POLICY_CHECKBOX);
        }
        return this;
    }

    public void submit() {
        click(CONTINUE_BUTTON);
    }

    public boolean registerExpectingSuccess(String firstName, String lastName, String email, String password) {
        fillForm(firstName, lastName, email, password, true);
        submit();
        wait.until(d -> d.getCurrentUrl().contains("route=account/success")
                || d.getCurrentUrl().contains("route=account/account"));
        return isDisplayed(PAGE_HEADING);
    }

    public AccountPage continueToAccountDashboard() {
        if (driver.getCurrentUrl().contains("route=account/success")) {
            click(SUCCESS_CONTINUE_BUTTON);
            waitForUrlContains("route=account/account");
        }
        return new AccountPage(driver);
    }

    public boolean waitForValidationError() {
        return wait.until(d ->
                isPresentAndVisibleNow(ALERT_DANGER)
                        || isNonEmptyErrorVisible(FIRST_NAME_ERROR)
                        || isNonEmptyErrorVisible(LAST_NAME_ERROR)
                        || isNonEmptyErrorVisible(EMAIL_ERROR)
                        || isNonEmptyErrorVisible(PASSWORD_ERROR)
                        || !getValidationMessage(EMAIL_INPUT).isEmpty()
                        || !getValidationMessage(FIRST_NAME_INPUT).isEmpty()
                        || !getValidationMessage(LAST_NAME_INPUT).isEmpty()
                        || !getValidationMessage(PASSWORD_INPUT).isEmpty()
        );
    }

    public String getCollectedErrorSummary() {
        StringBuilder sb = new StringBuilder();
        appendIfVisible(sb, "alert", ALERT_DANGER);
        appendIfVisible(sb, "firstname", FIRST_NAME_ERROR);
        appendIfVisible(sb, "lastname", LAST_NAME_ERROR);
        appendIfVisible(sb, "email", EMAIL_ERROR);
        appendIfVisible(sb, "password", PASSWORD_ERROR);
        String html5Email = getValidationMessage(EMAIL_INPUT);
        if (!html5Email.isEmpty()) {
            sb.append("html5_email=").append(html5Email).append("; ");
        }
        return sb.toString().trim();
    }

    public boolean isOnRegisterPage() {
        return driver.getCurrentUrl().contains("route=account/register");
    }

    private boolean isNonEmptyErrorVisible(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(el -> el.isDisplayed() && !el.getText().trim().isEmpty());
    }

    private void appendIfVisible(StringBuilder sb, String label, By locator) {
        driver.findElements(locator).stream()
                .filter(el -> el.isDisplayed() && !el.getText().trim().isEmpty())
                .findFirst()
                .ifPresent(el -> sb.append(label).append("=").append(el.getText().trim()).append("; "));
    }
}
