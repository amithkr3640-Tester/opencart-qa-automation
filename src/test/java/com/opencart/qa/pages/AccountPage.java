package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccountPage extends BasePage {

    private static final By CONTENT_HEADING = By.cssSelector("#content h2, #content h1");
    private static final By EDIT_ACCOUNT_LINK = By.xpath("//div[@id='content']//a[contains(@href,'route=account/edit')]");
    private static final By ORDER_HISTORY_LINK = By.xpath("//div[@id='content']//a[contains(@href,'route=account/order')]");
    private static final By MY_ACCOUNT_DROPDOWN = By.xpath("//*[@id='top']//*[contains(@class,'dropdown-toggle') and contains(.,'My Account')]");
    private static final By LOGOUT_LINK = By.xpath("//*[@id='top']//a[contains(@href,'route=account/logout')]");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDashboardLoaded() {
        return driver.getCurrentUrl().contains("route=account/account") && isDisplayed(CONTENT_HEADING);
    }

    public EditAccountPage openEditAccount() {
        click(EDIT_ACCOUNT_LINK);
        waitForUrlContains("route=account/edit");
        return new EditAccountPage(driver);
    }

    public OrderHistoryPage openOrderHistory() {
        click(ORDER_HISTORY_LINK);
        waitForUrlContains("route=account/order");
        return new OrderHistoryPage(driver);
    }

    public void logout() {
        click(MY_ACCOUNT_DROPDOWN);
        click(LOGOUT_LINK);
        waitForUrlContains("route=account/logout");
    }
}
