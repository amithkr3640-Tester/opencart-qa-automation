package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.id("input-email");
    private static final By PASSWORD_INPUT = By.id("input-password");
    private static final By LOGIN_BUTTON = By.cssSelector("#form-login button[type='submit']");
    private static final By ALERT_DANGER = By.cssSelector("#alert .alert-danger, .alert-danger");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage openDirectly(String baseUrl) {
        driver.get(baseUrl + "/index.php?route=account/login");
        waitForVisible(EMAIL_INPUT);
        return this;
    }

    public AccountPage loginExpectingSuccess(String email, String password) {
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
        waitForUrlContains("route=account/account");
        return new AccountPage(driver);
    }

    public String loginExpectingFailure(String email, String password) {
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
        return getText(ALERT_DANGER);
    }

    public boolean isOnLoginPage() {
        return driver.getCurrentUrl().contains("route=account/login");
    }
}
