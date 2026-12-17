package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.math.BigDecimal;
import java.util.List;

public class CartPage extends BasePage {

    private static final By CART_CONTAINER = By.id("shopping-cart");
    private static final By CART_TABLE = By.id("output-cart");
    private static final By CART_ROWS = By.cssSelector("#output-cart tbody tr");
    private static final By FIRST_PRODUCT_NAME = By.cssSelector("#output-cart tbody tr td:nth-child(2) a");
    private static final By OUT_OF_STOCK_MARKER = By.cssSelector("#output-cart tbody tr td:nth-child(2) .text-danger");
    private static final By OUT_OF_STOCK_ALERT = By.cssSelector("#shopping-cart .alert-danger");
    private static final By FIRST_QTY_INPUT = By.cssSelector("#output-cart tbody tr input[name='quantity']");
    private static final By FIRST_UPDATE_BUTTON = By.cssSelector("#output-cart tbody tr button[type='submit']");
    private static final By FIRST_REMOVE_BUTTON = By.cssSelector("#output-cart tbody tr a.btn-danger");
    private static final By FIRST_UNIT_PRICE = By.cssSelector("#output-cart tbody tr td:nth-child(4)");
    private static final By FIRST_LINE_TOTAL = By.cssSelector("#output-cart tbody tr td:nth-child(5)");
    private static final By TOTAL_ROWS = By.cssSelector("#checkout-total tr");
    private static final By EMPTY_CART_MESSAGE = By.xpath("//div[@id='shopping-cart']//p[contains(.,'empty')]");
    private static final By CHECKOUT_BUTTON = By.cssSelector("#shopping-cart a[href*='route=checkout/checkout']");
    private static final By ALERT_SUCCESS = By.cssSelector("#alert .alert-success");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage openDirectly(String baseUrl) {
        driver.get(baseUrl + "/index.php?route=checkout/cart");
        waitForVisible(CART_CONTAINER);
        return this;
    }

    public boolean hasItems() {
        waitForVisible(CART_CONTAINER);
        return !driver.findElements(CART_ROWS).isEmpty();
    }

    public String getFirstProductName() {
        return getText(FIRST_PRODUCT_NAME);
    }

    public int getFirstProductQuantity() {
        String val = waitForVisible(FIRST_QTY_INPUT).getDomProperty("value");
        return Integer.parseInt(val.trim());
    }

    public BigDecimal getFirstUnitPriceAmount() {
        return parseCurrency(getText(FIRST_UNIT_PRICE));
    }

    public BigDecimal getFirstLineTotalAmount() {
        return parseCurrency(getText(FIRST_LINE_TOTAL));
    }

    public BigDecimal getCartSubTotalAmount() {
        List<WebElement> rows = driver.findElements(TOTAL_ROWS);
        WebElement firstRow = rows.get(0);
        String text = firstRow.findElement(By.cssSelector("td:last-child")).getText().trim();
        return parseCurrency(text);
    }

    public BigDecimal getCartGrandTotalAmount() {
        List<WebElement> rows = driver.findElements(TOTAL_ROWS);
        WebElement lastRow = rows.get(rows.size() - 1);
        String text = lastRow.findElement(By.cssSelector("td:last-child")).getText().trim();
        return parseCurrency(text);
    }

    public void updateFirstItemQuantity(String quantity) {
        WebElement oldTable = waitForVisible(CART_TABLE);
        type(FIRST_QTY_INPUT, quantity);
        click(FIRST_UPDATE_BUTTON);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.stalenessOf(oldTable),
                ExpectedConditions.visibilityOfElementLocated(EMPTY_CART_MESSAGE)
        ));
        waitForVisible(CART_CONTAINER);
    }

    public void removeFirstItem() {
        WebElement oldTable = waitForVisible(CART_TABLE);
        click(FIRST_REMOVE_BUTTON);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.stalenessOf(oldTable),
                ExpectedConditions.visibilityOfElementLocated(EMPTY_CART_MESSAGE)
        ));
        waitForVisible(CART_CONTAINER);
    }

    public boolean isOutOfStockMarkerDisplayed() {
        return isPresentAndVisibleNow(OUT_OF_STOCK_MARKER);
    }

    public boolean isOutOfStockAlertDisplayed() {
        return isPresentAndVisibleNow(OUT_OF_STOCK_ALERT);
    }

    public String getOutOfStockAlertText() {
        return getText(OUT_OF_STOCK_ALERT);
    }

    public boolean isEmptyCartMessageDisplayed() {
        return isDisplayed(EMPTY_CART_MESSAGE);
    }

    public String getEmptyCartMessage() {
        return getText(EMPTY_CART_MESSAGE);
    }

    public boolean isUpdateSuccessAlertDisplayed() {
        return isPresentAndVisibleNow(ALERT_SUCCESS);
    }

    public void clickCheckout() {
        click(CHECKOUT_BUTTON);
    }

    public boolean isOnCartPage() {
        return driver.getCurrentUrl().contains("route=checkout/cart");
    }

    private BigDecimal parseCurrency(String formatted) {
        String normalized = formatted.replaceAll("[^0-9.]", "");
        return new BigDecimal(normalized);
    }
}
