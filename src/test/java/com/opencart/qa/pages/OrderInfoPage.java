package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OrderInfoPage extends BasePage {

    private static final By ORDER_ID_CARD = By.xpath("//div[@id='account-order']//div[contains(@class,'form-control') and contains(.,'Order ID')]");
    private static final By PAYMENT_METHOD_CARD = By.xpath("//div[@id='account-order']//div[contains(@class,'form-control') and contains(.,'Payment Method')]");
    private static final By SHIPPING_METHOD_CARD = By.xpath("//div[@id='account-order']//div[contains(@class,'form-control') and contains(.,'Shipping Method')]");
    private static final By FIRST_PRODUCT_NAME = By.cssSelector("#product-row-0 td:nth-child(1) a");
    private static final By FIRST_PRODUCT_QTY = By.cssSelector("#product-row-0 td:nth-child(2)");
    private static final By ORDER_TOTAL_CELL = By.xpath("//div[@id='account-order']//table//tbody/tr[td[2][normalize-space()='Total']]/td[3]");
    private static final By HISTORY_SECTION = By.id("history");
    private static final By NOT_FOUND_CONTAINER = By.id("error-not-found");

    public OrderInfoPage(WebDriver driver) {
        super(driver);
    }

    public String getOrderId() {
        String raw = getText(ORDER_ID_CARD);
        return raw.replaceAll("[^0-9]", "").trim();
    }

    public String getPaymentMethodText() {
        return getText(PAYMENT_METHOD_CARD);
    }

    public String getShippingMethodText() {
        return getText(SHIPPING_METHOD_CARD);
    }

    public String getFirstProductName() {
        return getText(FIRST_PRODUCT_NAME);
    }

    public int getFirstProductQuantity() {
        return Integer.parseInt(getText(FIRST_PRODUCT_QTY).trim());
    }

    public String getOrderTotalText() {
        return getText(ORDER_TOTAL_CELL);
    }

    public String getHistoryText() {
        return getText(HISTORY_SECTION);
    }

    public boolean isNotFoundDisplayed() {
        return isDisplayed(NOT_FOUND_CONTAINER);
    }
}
