package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private static final By MY_ACCOUNT_DROPDOWN = By.xpath("//*[@id='top']//*[contains(@class,'dropdown-toggle') and contains(.,'My Account')]");
    private static final By REGISTER_LINK = By.xpath("//*[@id='top']//a[contains(@href,'route=account/register')]");
    private static final By LOGIN_LINK = By.xpath("//*[@id='top']//a[contains(@href,'route=account/login')]");
    private static final By SEARCH_INPUT = By.cssSelector("header input[name='search']");
    private static final By SEARCH_BUTTON = By.cssSelector("header input[name='search'] + button[type='submit']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String baseUrl) {
        driver.get(baseUrl);
        waitForVisible(MY_ACCOUNT_DROPDOWN);
        return this;
    }

    public RegisterPage navigateToRegister() {
        click(MY_ACCOUNT_DROPDOWN);
        click(REGISTER_LINK);
        waitForUrlContains("route=account/register");
        return new RegisterPage(driver);
    }

    public LoginPage navigateToLogin() {
        click(MY_ACCOUNT_DROPDOWN);
        click(LOGIN_LINK);
        waitForUrlContains("route=account/login");
        return new LoginPage(driver);
    }

    public SearchPage searchFor(String keyword) {
        type(SEARCH_INPUT, keyword);
        click(SEARCH_BUTTON);
        waitForUrlContains("route=product/search");
        return new SearchPage(driver);
    }
}
