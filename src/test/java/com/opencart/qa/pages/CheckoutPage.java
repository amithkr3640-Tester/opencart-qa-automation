package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class CheckoutPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("#checkout-checkout h1");

    // Logged-in Shipping Address
    private static final By SHIPPING_FIRSTNAME = By.id("input-shipping-firstname");
    private static final By SHIPPING_LASTNAME = By.id("input-shipping-lastname");
    private static final By SHIPPING_ADDRESS_1 = By.id("input-shipping-address-1");
    private static final By SHIPPING_CITY = By.id("input-shipping-city");
    private static final By SHIPPING_POSTCODE = By.id("input-shipping-postcode");
    private static final By SHIPPING_COUNTRY = By.id("input-shipping-country");
    private static final By SHIPPING_ZONE = By.id("input-shipping-zone");
    private static final By SHIPPING_ADDRESS_SUBMIT = By.id("button-shipping-address");
    private static final By SHIPPING_EXISTING_CONTAINER = By.id("shipping-existing");

    // Guest Checkout
    private static final By GUEST_RADIO = By.id("input-guest");
    private static final By GUEST_FIRSTNAME = By.id("input-firstname");
    private static final By GUEST_LASTNAME = By.id("input-lastname");
    private static final By GUEST_EMAIL = By.id("input-email");
    private static final By GUEST_SUBMIT = By.id("button-register");

    // Validation Errors
    private static final By ERROR_SHIPPING_ADDRESS_1 = By.id("error-shipping-address-1");
    private static final By ERROR_SHIPPING_CITY = By.id("error-shipping-city");
    private static final By ERROR_PAYMENT_METHOD = By.id("error-payment-method");

    // Shipping Method Modal
    private static final By CHOOSE_SHIPPING_BTN = By.id("button-shipping-methods");
    private static final By SHIPPING_MODAL = By.id("modal-shipping");
    private static final By SHIPPING_METHOD_CONTINUE = By.id("button-shipping-method");
    private static final By SHIPPING_METHOD_INPUT = By.id("input-shipping-method");

    // Payment Method Modal & Terms
    private static final By CHOOSE_PAYMENT_BTN = By.id("button-payment-methods");
    private static final By PAYMENT_MODAL = By.id("modal-payment");
    private static final By COD_RADIO = By.cssSelector("#form-payment-method input[name='payment_method'][value='cod.cod']");
    private static final By PAYMENT_METHOD_CONTINUE = By.id("button-payment-method");
    private static final By PAYMENT_METHOD_INPUT = By.id("input-payment-method");
    private static final By PAYMENT_CODE_INPUT = By.id("input-payment-code");
    private static final By CHECKOUT_AGREE_CHECKBOX = By.id("input-checkout-agree");

    // Confirm Order
    private static final By CONFIRM_ORDER_TOTAL_CELL = By.cssSelector("#checkout-confirm tfoot tr:last-child td:last-child");
    private static final By CONFIRM_BUTTON = By.id("button-confirm");
    private static final By DISABLED_CONFIRM_BUTTON = By.cssSelector("#checkout-payment button[disabled]");
    private static final By ALERT_SUCCESS = By.cssSelector("#alert .alert-success");
    private static final By ALERT_DANGER = By.cssSelector("#alert .alert-danger");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage openDirectly(String baseUrl) {
        driver.get(baseUrl + "/index.php?route=checkout/checkout");
        return this;
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("route=checkout/checkout") && isDisplayed(PAGE_HEADING);
    }

    public void fillLoggedInShippingAddressAndSave(String firstName, String lastName, String address1,
                                                   String city, String postcode, String countryName, String zoneName) {
        type(SHIPPING_FIRSTNAME, firstName);
        type(SHIPPING_LASTNAME, lastName);
        type(SHIPPING_ADDRESS_1, address1);
        type(SHIPPING_CITY, city);
        type(SHIPPING_POSTCODE, postcode);
        selectCountryAndZone(countryName, zoneName);

        int existingAlerts = driver.findElements(ALERT_SUCCESS).size();
        click(SHIPPING_ADDRESS_SUBMIT);
        wait.until(d -> d.findElements(ALERT_SUCCESS).size() > existingAlerts
                || isPresentAndVisibleNow(SHIPPING_EXISTING_CONTAINER));
    }

    public void submitLoggedInShippingAddressExpectingErrors(String firstName, String lastName, String address1,
                                                             String city, String postcode) {
        type(SHIPPING_FIRSTNAME, firstName);
        type(SHIPPING_LASTNAME, lastName);
        type(SHIPPING_ADDRESS_1, address1);
        type(SHIPPING_CITY, city);
        type(SHIPPING_POSTCODE, postcode);
        click(SHIPPING_ADDRESS_SUBMIT);
        wait.until(d -> isNonEmptyError(ERROR_SHIPPING_ADDRESS_1) || isNonEmptyError(ERROR_SHIPPING_CITY));
    }

    public void fillGuestDetailsAndSave(String firstName, String lastName, String email,
                                        String address1, String city, String postcode,
                                        String countryName, String zoneName) {
        click(GUEST_RADIO);
        type(GUEST_FIRSTNAME, firstName);
        type(GUEST_LASTNAME, lastName);
        type(GUEST_EMAIL, email);
        type(SHIPPING_ADDRESS_1, address1);
        type(SHIPPING_CITY, city);
        type(SHIPPING_POSTCODE, postcode);
        selectCountryAndZone(countryName, zoneName);

        int existingAlerts = driver.findElements(ALERT_SUCCESS).size();
        click(GUEST_SUBMIT);
        wait.until(d -> d.findElements(ALERT_SUCCESS).size() > existingAlerts
                || isPresentAndVisibleNow(ALERT_SUCCESS));
    }

    public void chooseFirstShippingMethod() {
        click(CHOOSE_SHIPPING_BTN);
        waitForVisible(SHIPPING_MODAL);
        click(SHIPPING_METHOD_CONTINUE);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(SHIPPING_MODAL));
        wait.until(d -> {
            String val = d.findElement(SHIPPING_METHOD_INPUT).getDomProperty("value");
            return val != null && !val.trim().isEmpty();
        });
    }

    public String attemptPaymentMethodsWithoutShipping() {
        click(CHOOSE_PAYMENT_BTN);
        wait.until(d -> isNonEmptyError(ERROR_PAYMENT_METHOD) || isPresentAndVisibleNow(ALERT_DANGER));
        if (isNonEmptyError(ERROR_PAYMENT_METHOD)) {
            return getText(ERROR_PAYMENT_METHOD);
        }
        return getText(ALERT_DANGER);
    }

    public void chooseCashOnDelivery() {
        click(CHOOSE_PAYMENT_BTN);
        waitForVisible(PAYMENT_MODAL);
        click(COD_RADIO);
        click(PAYMENT_METHOD_CONTINUE);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(PAYMENT_MODAL));
        wait.until(d -> {
            String code = d.findElement(PAYMENT_CODE_INPUT).getDomProperty("value");
            return code != null && code.contains("cod");
        });
    }

    public String getSelectedPaymentMethodText() {
        String val = waitForVisible(PAYMENT_METHOD_INPUT).getDomProperty("value");
        return val != null ? val.trim() : "";
    }

    public boolean isCheckoutTermsDisplayed() {
        return isPresentAndVisibleNow(CHECKOUT_AGREE_CHECKBOX);
    }

    public boolean isCheckoutTermsChecked() {
        return waitForVisible(CHECKOUT_AGREE_CHECKBOX).isSelected();
    }

    public void acceptCheckoutTermsIfPresent() {
        if (isCheckoutTermsDisplayed() && !isCheckoutTermsChecked()) {
            WebElement checkbox = waitForClickable(CHECKOUT_AGREE_CHECKBOX);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", checkbox);
            click(CHECKOUT_AGREE_CHECKBOX);
            wait.until(d -> isPresentAndVisibleNow(CONFIRM_BUTTON));
        }
    }

    public boolean isConfirmOrderDisabled() {
        return isPresentAndVisibleNow(DISABLED_CONFIRM_BUTTON);
    }

    public String getConfirmOrderTotalText() {
        return getText(CONFIRM_ORDER_TOTAL_CELL);
    }

    public void confirmOrderExpectingSuccess() {
        click(CONFIRM_BUTTON);
        waitForUrlContains("route=checkout/success");
    }

    public boolean isOrderSuccessPageLoaded() {
        return driver.getCurrentUrl().contains("route=checkout/success");
    }

    private void selectCountryAndZone(String countryName, String zoneName) {
        Select countrySelect = new Select(waitForVisible(SHIPPING_COUNTRY));
        countrySelect.selectByVisibleText(countryName);
        wait.until(d -> {
            WebElement zoneEl = d.findElement(SHIPPING_ZONE);
            return zoneEl.isEnabled() && zoneEl.findElements(By.tagName("option")).stream()
                    .anyMatch(o -> o.getText().trim().equalsIgnoreCase(zoneName));
        });
        new Select(driver.findElement(SHIPPING_ZONE)).selectByVisibleText(zoneName);
    }

    private boolean isNonEmptyError(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(el -> el.isDisplayed() && !el.getText().trim().isEmpty());
    }
}
