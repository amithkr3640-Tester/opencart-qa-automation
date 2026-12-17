package com.opencart.qa.tests;

import com.opencart.qa.config.ConfigManager;
import com.opencart.qa.pages.CartPage;
import com.opencart.qa.pages.CheckoutPage;
import com.opencart.qa.pages.HomePage;
import com.opencart.qa.pages.ProductPage;
import com.opencart.qa.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Preconditions (local QA environment):
 * - Cash On Delivery (payment_cod_status=1) and Flat Rate Shipping (shipping_flat_status=1) enabled.
 * - Checkout Terms (config_checkout_id > 0, e.g. 2 = Terms & Conditions) enabled for TC-PAY-03.
 */
public class CheckoutTests extends BaseTest {

    private static final String DUMMY_PASSWORD = "DummyPass123!";
    private static final String ADDRESS_1 = "123 Test Street";
    private static final String CITY = "Austin";
    private static final String POSTCODE = "78701";
    private static final String COUNTRY = "United States";
    private static final String ZONE = "Texas";

    private CheckoutPage registerFreshUserAndOpenCheckout() {
        String email = uniqueDummyEmail("chk_user");
        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(registerPage.registerExpectingSuccess("Checkout", "Tester", email, DUMMY_PASSWORD));

        ProductPage productPage = new HomePage(driver)
                .open(baseUrl)
                .searchFor(ConfigManager.getCheckoutProductName())
                .openProductByName(ConfigManager.getCheckoutProductName());
        productPage.addToCartExpectingSuccess("1");

        CartPage cartPage = productPage.openShoppingCart();
        cartPage.clickCheckout();
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        Assert.assertTrue(checkoutPage.isLoaded(), "Expected Checkout page to load.");
        return checkoutPage;
    }

    private CheckoutPage addProductAsGuestAndOpenCheckout() {
        ProductPage productPage = new HomePage(driver)
                .open(baseUrl)
                .searchFor(ConfigManager.getCheckoutProductName())
                .openProductByName(ConfigManager.getCheckoutProductName());
        productPage.addToCartExpectingSuccess("1");

        CartPage cartPage = productPage.openShoppingCart();
        cartPage.clickCheckout();
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        Assert.assertTrue(checkoutPage.isLoaded(), "Expected Checkout page to load for guest.");
        return checkoutPage;
    }

    @Test(priority = 1, description = "TC-CHK-01 & TC-PAY-01 | REQ-04 & REQ-05 | Logged-in Checkout with Cash On Delivery")
    public void tcChk01_tcPay01_loggedInCheckoutWithCashOnDelivery() {
        CheckoutPage checkoutPage = registerFreshUserAndOpenCheckout();
        checkoutPage.fillLoggedInShippingAddressAndSave("Checkout", "Tester", ADDRESS_1, CITY, POSTCODE, COUNTRY, ZONE);
        checkoutPage.chooseFirstShippingMethod();
        checkoutPage.chooseCashOnDelivery();

        Assert.assertTrue(checkoutPage.getSelectedPaymentMethodText().toLowerCase().contains("cash on delivery"),
                "Expected Cash On Delivery to be selected, got: " + checkoutPage.getSelectedPaymentMethodText());

        checkoutPage.acceptCheckoutTermsIfPresent();
        checkoutPage.confirmOrderExpectingSuccess();
        Assert.assertTrue(checkoutPage.isOrderSuccessPageLoaded(), "Expected order confirmation page.");

        CartPage cartPageAfterOrder = new CartPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(cartPageAfterOrder.isEmptyCartMessageDisplayed(),
                "Cart should be cleared after placing COD order.");
    }

    @Test(priority = 2, description = "TC-CHK-02 | REQ-04 | Guest Checkout with Cash On Delivery")
    public void tcChk02_guestCheckoutWithCashOnDelivery() {
        CheckoutPage checkoutPage = addProductAsGuestAndOpenCheckout();
        checkoutPage.fillGuestDetailsAndSave(
                "Sam", "Guest", uniqueDummyEmail("guest_chk"),
                "456 Demo Ave", CITY, POSTCODE, COUNTRY, ZONE
        );
        checkoutPage.chooseFirstShippingMethod();
        checkoutPage.chooseCashOnDelivery();
        checkoutPage.acceptCheckoutTermsIfPresent();
        checkoutPage.confirmOrderExpectingSuccess();

        Assert.assertTrue(checkoutPage.isOrderSuccessPageLoaded(), "Expected order confirmation page for guest.");
    }

    @Test(priority = 3, description = "TC-CHK-03 | REQ-04 | Negative: Missing shipping address blocks Checkout progression")
    public void tcChk03_missingShippingAddressBlocked() {
        CheckoutPage checkoutPage = registerFreshUserAndOpenCheckout();
        checkoutPage.submitLoggedInShippingAddressExpectingErrors("Checkout", "Tester", "", "", "");

        Assert.assertTrue(checkoutPage.isConfirmOrderDisabled(),
                "Confirm Order button must stay disabled when shipping address is missing.");
    }

    @Test(priority = 4, description = "TC-CHK-04 | REQ-04 | Negative: Missing shipping method blocks payment & confirmation")
    public void tcChk04_missingShippingMethodBlocked() {
        CheckoutPage checkoutPage = registerFreshUserAndOpenCheckout();
        checkoutPage.fillLoggedInShippingAddressAndSave("Checkout", "Tester", ADDRESS_1, CITY, POSTCODE, COUNTRY, ZONE);

        String error = checkoutPage.attemptPaymentMethodsWithoutShipping();
        Assert.assertTrue(error.toLowerCase().contains("shipping"),
                "Expected shipping method required error, got: " + error);
        Assert.assertTrue(checkoutPage.isConfirmOrderDisabled(),
                "Confirm Order button must stay disabled without shipping method.");
    }

    @Test(priority = 5, description = "TC-CHK-05 | REQ-04 | Negative: Direct Checkout URL with empty cart redirects to Shopping Cart")
    public void tcChk05_emptyCartRedirectsFromCheckoutToCart() {
        CheckoutPage checkoutPage = new CheckoutPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(driver.getCurrentUrl().contains("route=checkout/cart"),
                "Expected empty cart checkout access to redirect to checkout/cart, actual URL: " + driver.getCurrentUrl());
    }

    @Test(priority = 6, description = "TC-PAY-02 | REQ-05 | Negative: Confirm Order disabled when no payment method is selected")
    public void tcPay02_noPaymentMethodSelectedKeepsConfirmDisabled() {
        CheckoutPage checkoutPage = registerFreshUserAndOpenCheckout();
        checkoutPage.fillLoggedInShippingAddressAndSave("Checkout", "Tester", ADDRESS_1, CITY, POSTCODE, COUNTRY, ZONE);
        checkoutPage.chooseFirstShippingMethod();

        Assert.assertTrue(checkoutPage.isConfirmOrderDisabled(),
                "Confirm Order button must stay disabled before selecting a payment method.");
    }

    @Test(priority = 7, description = "TC-PAY-03 | REQ-05 | Negative: Checkout Terms unchecked keeps Confirm Order disabled")
    public void tcPay03_checkoutTermsUncheckedBlocksConfirmation() {
        CheckoutPage checkoutPage = registerFreshUserAndOpenCheckout();
        checkoutPage.fillLoggedInShippingAddressAndSave("Checkout", "Tester", ADDRESS_1, CITY, POSTCODE, COUNTRY, ZONE);
        checkoutPage.chooseFirstShippingMethod();
        checkoutPage.chooseCashOnDelivery();

        Assert.assertTrue(checkoutPage.isCheckoutTermsDisplayed(),
                "Expected Checkout Terms & Conditions checkbox (#input-checkout-agree) to be enabled in Store Settings (config_checkout_id > 0).");
        Assert.assertFalse(checkoutPage.isCheckoutTermsChecked(),
                "Checkout Terms checkbox should start unchecked.");
        Assert.assertTrue(checkoutPage.isConfirmOrderDisabled(),
                "Confirm Order button must stay disabled until Checkout Terms checkbox is checked.");
    }
}
