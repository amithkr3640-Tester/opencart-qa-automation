package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OrderHistoryPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("#account-order h1");
    private static final By ORDER_ROWS = By.cssSelector("#account-order table tbody tr");
    private static final By FIRST_ORDER_ID = By.cssSelector("#account-order table tbody tr:first-child td:nth-child(1)");
    private static final By FIRST_ORDER_STATUS = By.cssSelector("#account-order table tbody tr:first-child td:nth-child(3)");
    private static final By FIRST_ORDER_TOTAL = By.cssSelector("#account-order table tbody tr:first-child td:nth-child(4)");
    private static final By FIRST_ORDER_VIEW_LINK = By.cssSelector("#account-order table tbody tr:first-child td:nth-child(6) a");
    private static final By NO_ORDERS_MESSAGE = By.xpath("//div[@id='account-order']//p[contains(.,'previous orders')]");

    public OrderHistoryPage(WebDriver driver) {
        super(driver);
    }

    public OrderHistoryPage openFromSuccessLinkOrTopMenu() {
        click(By.xpath("//*[@id='top']//*[contains(@class,'dropdown-toggle') and contains(.,'My Account')]"));
        click(By.xpath("//*[@id='top']//a[contains(@href,'route=account/order')]"));
        waitForUrlContains("route=account/order");
        waitForVisible(PAGE_HEADING);
        return this;
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("route=account/order") && isDisplayed(PAGE_HEADING);
    }

    public boolean hasOrders() {
        waitForVisible(PAGE_HEADING);
        return !driver.findElements(ORDER_ROWS).isEmpty();
    }

    public String getFirstOrderId() {
        return getText(FIRST_ORDER_ID).replace("#", "").trim();
    }

    public String getFirstOrderStatus() {
        return getText(FIRST_ORDER_STATUS);
    }

    public String getFirstOrderTotal() {
        return getText(FIRST_ORDER_TOTAL);
    }

    public OrderInfoPage openFirstOrderDetails() {
        click(FIRST_ORDER_VIEW_LINK);
        waitForUrlContains("route=account/order.info");
        return new OrderInfoPage(driver);
    }

    public String getNoOrdersMessage() {
        return getText(NO_ORDERS_MESSAGE);
    }

    public String getCustomerTokenFromUrl() {
        String url = driver.getCurrentUrl();
        int idx = url.indexOf("customer_token=");
        if (idx == -1) {
            return "";
        }
        String after = url.substring(idx + "customer_token=".length());
        int amp = after.indexOf('&');
        return amp == -1 ? after : after.substring(0, amp);
    }
}
