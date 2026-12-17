package com.opencart.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchPage extends BasePage {

    private static final By SEARCH_HEADING = By.cssSelector("#content h1");
    private static final By PRODUCT_TITLES = By.cssSelector("#product-list .product-thumb h4 a");
    private static final By NO_RESULTS_MESSAGE = By.xpath("//div[@id='content']//p[contains(.,'no product that matches')]");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public boolean isSearchPageLoaded() {
        return driver.getCurrentUrl().contains("route=product/search") && isDisplayed(SEARCH_HEADING);
    }

    public List<String> getResultProductNames() {
        waitForVisible(SEARCH_HEADING);
        return driver.findElements(PRODUCT_TITLES).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public String getNoResultsMessage() {
        return getText(NO_RESULTS_MESSAGE);
    }

    public ProductPage openProductByName(String productName) {
        waitForVisible(PRODUCT_TITLES);
        List<WebElement> links = driver.findElements(PRODUCT_TITLES);
        for (WebElement link : links) {
            if (link.getText().trim().equalsIgnoreCase(productName)) {
                link.click();
                waitForUrlContains("route=product/product");
                return new ProductPage(driver);
            }
        }
        throw new IllegalStateException("Product not found in search results: " + productName);
    }
}
