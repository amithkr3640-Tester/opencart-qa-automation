package com.opencart.qa.tests;

import com.opencart.qa.config.ConfigManager;
import com.opencart.qa.pages.CartPage;
import com.opencart.qa.pages.HomePage;
import com.opencart.qa.pages.ProductPage;
import com.opencart.qa.pages.SearchPage;
import com.opencart.qa.utils.JsonDataReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AddToCartTests extends BaseTest {

    private String productName() {
        return ConfigManager.getTestProductName();
    }

    private int productStock() {
        return ConfigManager.getTestProductStock();
    }

    private ProductPage openTargetProductViaSearch() {
        return new HomePage(driver)
                .open(baseUrl)
                .searchFor(productName())
                .openProductByName(productName());
    }

    @DataProvider(name = "invalidAndEdgeQuantityData")
    public Object[][] invalidAndEdgeQuantityData() {
        return JsonDataReader.readTestData("testdata/cart-quantity-data.json");
    }

    @Test(priority = 1, description = "TC-CART-01 | REQ-03 | Search precondition: existing product opens Product Detail Page")
    public void tcCart01_searchExistingProductAndOpenDetailPage() {
        SearchPage searchPage = new HomePage(driver).open(baseUrl).searchFor(productName());
        Assert.assertTrue(searchPage.isSearchPageLoaded(), "Expected product search results page.");

        List<String> titles = searchPage.getResultProductNames();
        Assert.assertTrue(titles.stream().anyMatch(t -> t.equalsIgnoreCase(productName())),
                "Expected search results to include " + productName() + ", found: " + titles);

        ProductPage productPage = searchPage.openProductByName(productName());
        Assert.assertEquals(productPage.getProductTitle(), productName());
        Assert.assertTrue(productPage.isPriceDisplayed(), "Expected product price on Product Detail Page.");
        Assert.assertTrue(productPage.isAddToCartButtonDisplayed(), "Expected Add to Cart button.");
    }

    @Test(priority = 2, description = "TC-CART-02 | REQ-03 | Search precondition: non-existent keyword shows no-results message")
    public void tcCart02_searchNonExistentProductShowsNoResults() {
        SearchPage searchPage = new HomePage(driver).open(baseUrl).searchFor("zzznotfound999");
        Assert.assertTrue(searchPage.isSearchPageLoaded());
        Assert.assertTrue(searchPage.getNoResultsMessage().toLowerCase().contains("no product"),
                "Expected empty-search message.");
    }

    @Test(priority = 3, description = "TC-CART-03 | REQ-03 | Add product with default min quantity 1 and verify in cart")
    public void tcCart03_addProductWithMinQuantityOne() {
        ProductPage productPage = openTargetProductViaSearch();
        String alert = productPage.addToCartExpectingSuccess("1");
        Assert.assertTrue(alert.toLowerCase().contains("shopping cart"),
                "Expected Add to Cart success alert, got: " + alert);
        Assert.assertTrue(productPage.getHeaderCartSummary().contains("1 item"),
                "Expected header cart badge to show 1 item, got: " + productPage.getHeaderCartSummary());

        CartPage cartPage = productPage.openShoppingCart();
        Assert.assertTrue(cartPage.hasItems(), "Expected cart to contain added product.");
        Assert.assertEquals(cartPage.getFirstProductName(), productName());
        Assert.assertEquals(cartPage.getFirstProductQuantity(), 1);
    }

    @Test(priority = 4, description = "TC-CART-04 | REQ-03 | Update cart quantity to 3 and verify row & grand totals (assumes per-unit Eco Tax)")
    public void tcCart04_updateCartQuantityRecalculatesTotals() {
        // Product tax rules from oc_product / oc_tax_rule / oc_tax_rate for MacBook (product_id=43):
        // Base price = $500.00; VAT = 20% (type='P'); Eco Tax = $2.00 (type='F').
        // Recorded assumption: Eco Tax is a per-unit charge, so qty = 3 totals ($500 + $100 + $2) x 3 = $1,806.00.
        int qty = 3;
        BigDecimal baseUnitPrice = new BigDecimal("500.00");
        BigDecimal expectedSubTotal = baseUnitPrice.multiply(BigDecimal.valueOf(qty));
        BigDecimal vatPerUnit = baseUnitPrice.multiply(new BigDecimal("0.20")).setScale(2);
        BigDecimal ecoTaxPerUnit = new BigDecimal("2.00");
        BigDecimal expectedUnitInclTax = baseUnitPrice.add(vatPerUnit).add(ecoTaxPerUnit); // $602.00
        BigDecimal expectedTotalWithPerUnitEcoTax = expectedUnitInclTax.multiply(BigDecimal.valueOf(qty)); // $1,806.00

        ProductPage productPage = openTargetProductViaSearch();
        productPage.addToCartExpectingSuccess("1");

        CartPage cartPage = productPage.openShoppingCart();
        cartPage.updateFirstItemQuantity(String.valueOf(qty));

        Assert.assertEquals(cartPage.getFirstProductQuantity(), qty);
        Assert.assertEquals(cartPage.getCartSubTotalAmount(), expectedSubTotal,
                "Cart Sub-Total should match base price x 3 ($1,500.00).");
        Assert.assertEquals(cartPage.getFirstLineTotalAmount(), expectedTotalWithPerUnitEcoTax,
                "Cart row Total should match per-unit Eco Tax total ($1,806.00).");
        Assert.assertEquals(cartPage.getCartGrandTotalAmount(), expectedTotalWithPerUnitEcoTax,
                "Cart Grand Total should match per-unit Eco Tax total ($1,806.00).");
    }

    @Test(priority = 5, description = "TC-CART-05 | REQ-03 | Quantity equal to exact available stock (assumes Stock Checkout = No)")
    public void tcCart05_cartAcceptsExactStockQuantity() {
        int exactStock = productStock();
        ProductPage productPage = openTargetProductViaSearch();
        productPage.addToCartExpectingSuccess(String.valueOf(exactStock));

        CartPage cartPage = productPage.openShoppingCart();
        Assert.assertEquals(cartPage.getFirstProductQuantity(), exactStock);
        Assert.assertFalse(cartPage.isOutOfStockMarkerDisplayed(),
                "Exact stock (" + exactStock + ") must NOT show out-of-stock '***' marker.");
        Assert.assertFalse(cartPage.isOutOfStockAlertDisplayed(),
                "Exact stock (" + exactStock + ") must NOT trigger out-of-stock alert.");
    }

    @Test(priority = 6, description = "TC-CART-06 | REQ-03 | Quantity = stock + 1 shows '***' and blocks checkout (assumes Stock Checkout = No)")
    public void tcCart06_cartFlagsOverStockQuantityAndBlocksCheckout() {
        int overStock = productStock() + 1;
        ProductPage productPage = openTargetProductViaSearch();
        productPage.addToCartExpectingSuccess(String.valueOf(overStock));

        CartPage cartPage = productPage.openShoppingCart();
        Assert.assertTrue(cartPage.isOutOfStockMarkerDisplayed(),
                "Expected '***' marker when qty (" + overStock + ") exceeds stock (" + productStock() + ").");
        Assert.assertTrue(cartPage.isOutOfStockAlertDisplayed(),
                "Expected out-of-stock danger alert banner in cart.");

        cartPage.clickCheckout();
        Assert.assertTrue(cartPage.isOnCartPage(),
                "Expected Checkout to remain blocked (redirect back to cart) when Stock Checkout = No.");
    }

    @Test(priority = 7, dataProvider = "invalidAndEdgeQuantityData",
            description = "TC-CART-07, TC-CART-08, TC-CART-09 | REQ-03 | Zero, negative, decimal, and non-numeric quantity handling")
    public void tcCart07_09_edgeAndInvalidQuantityInputs(Map<String, Object> row) {
        String tcId = String.valueOf(row.get("testCaseId"));
        String quantityInput = String.valueOf(row.get("quantity"));
        String expectedMode = String.valueOf(row.get("expectedMode"));

        ProductPage productPage = openTargetProductViaSearch();
        productPage.addToCartExpectingSuccess("2");

        CartPage cartPage = productPage.openShoppingCart();
        cartPage.updateFirstItemQuantity(quantityInput);

        if ("EMPTY_CART".equals(expectedMode)) {
            Assert.assertTrue(cartPage.isEmptyCartMessageDisplayed(),
                    tcId + " expected empty cart when updating quantity to '" + quantityInput + "'.");
            Assert.assertFalse(cartPage.hasItems(), tcId + " must not retain item or produce negative total.");
        } else if ("INTEGER_ONE".equals(expectedMode)) {
            Assert.assertTrue(cartPage.hasItems(), tcId + " expected cart item to remain at integer qty 1.");
            Assert.assertEquals(cartPage.getFirstProductQuantity(), 1,
                    tcId + " expected OpenCart (int) cast of '" + quantityInput + "' to equal 1.");
            BigDecimal unitPrice = cartPage.getFirstUnitPriceAmount();
            Assert.assertEquals(cartPage.getFirstLineTotalAmount(), unitPrice,
                    tcId + " must not bill fractional quantity.");
        } else {
            Assert.fail("Unknown expectedMode: " + expectedMode);
        }
    }

    @Test(priority = 8, description = "TC-CART-10 | REQ-03 | Remove item from Shopping Cart transitions to Empty Cart state")
    public void tcCart10_removeItemTransitionsToEmptyCart() {
        ProductPage productPage = openTargetProductViaSearch();
        productPage.addToCartExpectingSuccess("1");

        CartPage cartPage = productPage.openShoppingCart();
        Assert.assertTrue(cartPage.hasItems());
        cartPage.removeFirstItem();

        Assert.assertTrue(cartPage.isEmptyCartMessageDisplayed(), "Expected empty cart message after removal.");
        Assert.assertTrue(cartPage.getEmptyCartMessage().toLowerCase().contains("empty"));
    }
}
