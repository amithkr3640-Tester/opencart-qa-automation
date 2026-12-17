package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductPage extends BasePage {

    private static final By PRODUCT_TITLE = By.cssSelector("#content h1");
    private static final By PRODUCT_PRICE = By.cssSelector("#content .price-new");
    private static final By QUANTITY_INPUT = By.id("input-quantity");
    private static final By ADD_TO_CART_BUTTON = By.id("button-cart");
    private static final By ALERT_SUCCESS = By.cssSelector("#alert .alert-success");
    private static final By HEADER_CART_BUTTON = By.cssSelector("#cart button");
    private static final By TOP_SHOPPING_CART_LINK = By.xpath("//*[@id='top']//a[contains(@href,'route=checkout/cart')]");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public String getProductTitle() {
        return getText(PRODUCT_TITLE);
    }

    public boolean isPriceDisplayed() {
        return isDisplayed(PRODUCT_PRICE);
    }

    public boolean isAddToCartButtonDisplayed() {
        return isDisplayed(ADD_TO_CART_BUTTON);
    }

    public ProductPage setQuantity(String quantity) {
        type(QUANTITY_INPUT, quantity);
        return this;
    }

    public String addToCartExpectingSuccess(String quantity) {
        if (quantity != null) {
            setQuantity(quantity);
        }
        int existingAlerts = driver.findElements(ALERT_SUCCESS).size();
        click(ADD_TO_CART_BUTTON);
        wait.until(d -> d.findElements(ALERT_SUCCESS).size() > existingAlerts
                || isPresentAndVisibleNow(ALERT_SUCCESS));
        return getText(ALERT_SUCCESS);
    }

    public void addToCartWithoutSuccessAssertion(String quantity) {
        setQuantity(quantity);
        click(ADD_TO_CART_BUTTON);
        wait.until(d -> {
            String classes = d.findElement(ADD_TO_CART_BUTTON).getDomAttribute("class");
            return classes == null || !classes.contains("disabled");
        });
    }

    public String getHeaderCartSummary() {
        return getText(HEADER_CART_BUTTON);
    }

    public CartPage openShoppingCart() {
        click(TOP_SHOPPING_CART_LINK);
        waitForUrlContains("route=checkout/cart");
        return new CartPage(driver);
    }
}
