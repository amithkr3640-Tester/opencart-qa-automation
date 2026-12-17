package com.opencart.qa.tests;

import com.opencart.qa.config.ConfigManager;
import com.opencart.qa.drivers.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    protected WebDriver driver;
    protected String baseUrl;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        baseUrl = ConfigManager.getBaseUrl();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected static String uniqueDummyEmail(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + System.nanoTime() % 10000 + "@example.com";
    }
}
