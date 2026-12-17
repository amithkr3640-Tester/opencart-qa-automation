package com.opencart.qa.tests;

import com.opencart.qa.config.ConfigManager;
import com.opencart.qa.pages.AccountPage;
import com.opencart.qa.pages.CartPage;
import com.opencart.qa.pages.CheckoutPage;
import com.opencart.qa.pages.HomePage;
import com.opencart.qa.pages.OrderHistoryPage;
import com.opencart.qa.pages.OrderInfoPage;
import com.opencart.qa.pages.ProductPage;
import com.opencart.qa.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OrderTests extends BaseTest {

    private static final String DUMMY_PASSWORD = "DummyPass123!";

    private record PlacedOrderResult(String orderId, String checkoutTotal) {
    }

    private PlacedOrderResult registerAndPlaceCodOrder(int quantity) {
        String email = uniqueDummyEmail("ord_user");
        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(registerPage.registerExpectingSuccess("Order", "Customer", email, DUMMY_PASSWORD));

        String productName = ConfigManager.getCheckoutProductName();
        ProductPage productPage = new HomePage(driver)
                .open(baseUrl)
                .searchFor(productName)
                .openProductByName(productName);
        productPage.addToCartExpectingSuccess(String.valueOf(quantity));

        CartPage cartPage = productPage.openShoppingCart();
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        Assert.assertTrue(checkoutPage.isLoaded());
        checkoutPage.fillLoggedInShippingAddressAndSave(
                "Order", "Customer", "789 Order Blvd", "Austin", "78701", "United States", "Texas"
        );
        checkoutPage.chooseFirstShippingMethod();
        checkoutPage.chooseCashOnDelivery();
        checkoutPage.acceptCheckoutTermsIfPresent();

        String checkoutTotal = checkoutPage.getConfirmOrderTotalText();
        checkoutPage.confirmOrderExpectingSuccess();
        Assert.assertTrue(checkoutPage.isOrderSuccessPageLoaded());

        OrderHistoryPage historyPage = new OrderHistoryPage(driver).openFromSuccessLinkOrTopMenu();
        Assert.assertTrue(historyPage.hasOrders(), "Expected newly placed order in Order History.");
        return new PlacedOrderResult(historyPage.getFirstOrderId(), checkoutTotal);
    }

    @Test(priority = 1, description = "TC-ORD-01 & TC-ORD-02 | REQ-06 | COD Order History shows Pending and Order Details match ID, product, qty, and total")
    public void tcOrd01_02_codOrderHistoryAndOrderDetailsVerified() {
        int orderedQty = 2;
        String expectedProduct = ConfigManager.getCheckoutProductName();
        PlacedOrderResult placed = registerAndPlaceCodOrder(orderedQty);

        OrderHistoryPage historyPage = new OrderHistoryPage(driver);
        Assert.assertTrue(historyPage.isLoaded());
        Assert.assertFalse(placed.orderId().isEmpty(), "Expected numeric Order ID in Order History.");
        Assert.assertEquals(historyPage.getFirstOrderStatus(), "Pending",
                "Expected initial COD order status to match store setting (Pending).");
        Assert.assertEquals(historyPage.getFirstOrderTotal(), placed.checkoutTotal(),
                "Order History total should match Checkout confirmation total.");

        OrderInfoPage infoPage = historyPage.openFirstOrderDetails();
        Assert.assertEquals(infoPage.getOrderId(), placed.orderId(),
                "Order Details ID should match Order History ID.");
        Assert.assertTrue(infoPage.getPaymentMethodText().toLowerCase().contains("cash on delivery"),
                "Expected Cash On Delivery payment method, got: " + infoPage.getPaymentMethodText());
        Assert.assertFalse(infoPage.getShippingMethodText().isEmpty(),
                "Expected Shipping Method on Order Details.");
        Assert.assertEquals(infoPage.getFirstProductName(), expectedProduct,
                "Order Details product name mismatch.");
        Assert.assertEquals(infoPage.getFirstProductQuantity(), orderedQty,
                "Order Details product quantity mismatch.");
        Assert.assertEquals(infoPage.getOrderTotalText(), placed.checkoutTotal(),
                "Order Details grand total should match Checkout total.");
        Assert.assertTrue(infoPage.getHistoryText().contains("Pending"),
                "Order Details history table should show Pending status.");
    }

    @Test(priority = 2, description = "TC-ORD-03 | REQ-06 | Negative: Logged-out access redirects to Login and Customer B cannot open Customer A's order")
    public void tcOrd03_loggedOutAndCrossCustomerOrderAccessDenied() {
        // Customer A places an order and captures orderIdA
        PlacedOrderResult customerAOrder = registerAndPlaceCodOrder(1);
        String orderIdA = customerAOrder.orderId();

        new AccountPage(driver).logout();

        // Negative 1: Logged-out access to Order History and Order Details redirects to Login
        driver.get(baseUrl + "/index.php?route=account/order");
        Assert.assertTrue(driver.getCurrentUrl().contains("route=account/login"),
                "Logged-out user accessing Order History must redirect to Login.");

        driver.get(baseUrl + "/index.php?route=account/order.info&order_id=" + orderIdA);
        Assert.assertTrue(driver.getCurrentUrl().contains("route=account/login"),
                "Logged-out user accessing Order Details must redirect to Login.");

        // Negative 2: Customer B registers independently and tries opening Customer A's orderId
        RegisterPage registerPageB = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(registerPageB.registerExpectingSuccess(
                "Other", "CustomerB", uniqueDummyEmail("ord_user_b"), DUMMY_PASSWORD));

        OrderHistoryPage historyB = registerPageB.continueToAccountDashboard().openOrderHistory();
        String tokenB = historyB.getCustomerTokenFromUrl();
        Assert.assertFalse(tokenB.isEmpty(), "Expected valid customer_token for Customer B.");

        driver.get(baseUrl + "/index.php?route=account/order.info&language=en-gb&customer_token="
                + tokenB + "&order_id=" + orderIdA);
        OrderInfoPage infoPage = new OrderInfoPage(driver);
        Assert.assertTrue(infoPage.isNotFoundDisplayed(),
                "Customer B must receive Not Found when attempting to access Customer A's order ID " + orderIdA);
    }

    @Test(priority = 3, description = "TC-ORD-04 | REQ-06 | New customer with no orders sees empty Order History message")
    public void tcOrd04_newCustomerHasEmptyOrderHistory() {
        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(registerPage.registerExpectingSuccess(
                "Empty", "Orders", uniqueDummyEmail("ord_empty"), DUMMY_PASSWORD));

        OrderHistoryPage historyPage = registerPage.continueToAccountDashboard().openOrderHistory();
        Assert.assertTrue(historyPage.isLoaded());
        Assert.assertFalse(historyPage.hasOrders(), "Brand-new customer should have 0 orders.");
        Assert.assertTrue(historyPage.getNoOrdersMessage().toLowerCase().contains("previous orders"),
                "Expected empty order history message, got: " + historyPage.getNoOrdersMessage());
    }
}
