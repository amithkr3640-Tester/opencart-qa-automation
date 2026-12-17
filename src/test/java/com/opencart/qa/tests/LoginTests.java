package com.opencart.qa.tests;

import com.opencart.qa.config.ConfigManager;
import com.opencart.qa.drivers.DriverFactory;
import com.opencart.qa.pages.AccountPage;
import com.opencart.qa.pages.HomePage;
import com.opencart.qa.pages.LoginPage;
import com.opencart.qa.pages.RegisterPage;
import com.opencart.qa.utils.JsonDataReader;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Preconditions (local QA environment):
 * - Store setting config_login_attempts must be raised above default (5) for repeated automated negative runs,
 *   or oc_customer_login cleared between runs for blank/seed emails so TC-LOG-04 receives "No match" rather than lockout.
 */
public class LoginTests extends BaseTest {

    private String validEmail;
    private String validPassword;

    @BeforeClass(alwaysRun = true)
    public void prepareTestAccount() {
        String configuredEmail = ConfigManager.getTestUserEmail();
        String configuredPassword = ConfigManager.getTestUserPassword();

        if (!configuredEmail.isEmpty() && !configuredPassword.isEmpty()) {
            validEmail = configuredEmail;
            validPassword = configuredPassword;
            return;
        }

        // No real credentials committed; register a disposable dummy user at runtime.
        validEmail = uniqueDummyEmail("login_seed");
        validPassword = "DummyLogin123!";
        DriverFactory.initDriver();
        try {
            RegisterPage registerPage = new RegisterPage(DriverFactory.getDriver())
                    .openDirectly(ConfigManager.getBaseUrl());
            Assert.assertTrue(
                    registerPage.registerExpectingSuccess("Login", "SeedUser", validEmail, validPassword),
                    "Failed to seed disposable dummy user for LoginTests."
            );
        } finally {
            DriverFactory.quitDriver();
        }
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        return JsonDataReader.readTestData("testdata/login-data.json");
    }

    @Test(priority = 1, description = "TC-LOG-01 | REQ-01 | Valid login from homepage redirects to dashboard")
    public void tcLog01_validLoginFromHomepage() {
        LoginPage loginPage = new HomePage(driver)
                .open(baseUrl)
                .navigateToLogin();

        AccountPage accountPage = loginPage.loginExpectingSuccess(validEmail, validPassword);
        Assert.assertTrue(accountPage.isDashboardLoaded(), "Expected My Account dashboard to load after valid login.");
    }

    @Test(priority = 2, dataProvider = "invalidLoginData",
            description = "TC-LOG-02, TC-LOG-03, TC-LOG-04 | REQ-01 | Data-driven invalid login attempts")
    public void tcLog02_04_invalidLoginScenarios(Map<String, Object> row) {
        String tcId = String.valueOf(row.get("testCaseId"));
        String emailMode = String.valueOf(row.get("emailMode"));
        String passwordMode = String.valueOf(row.get("passwordMode"));
        String expectedFragment = String.valueOf(row.get("expectedWarningFragment"));

        String email = switch (emailMode) {
            case "REGISTERED" -> validEmail;
            case "UNREGISTERED" -> uniqueDummyEmail("unregistered");
            case "BLANK" -> "";
            default -> throw new IllegalArgumentException("Unknown emailMode: " + emailMode);
        };

        String password = switch (passwordMode) {
            case "VALID" -> validPassword;
            case "WRONG" -> "WrongPassword999!";
            case "BLANK" -> "";
            default -> throw new IllegalArgumentException("Unknown passwordMode: " + passwordMode);
        };

        LoginPage loginPage = new LoginPage(driver).openDirectly(baseUrl);
        String alertText = loginPage.loginExpectingFailure(email, password);

        Assert.assertTrue(alertText.contains(expectedFragment),
                tcId + " expected warning containing '" + expectedFragment + "', got: " + alertText);
        Assert.assertTrue(loginPage.isOnLoginPage(), tcId + " should stay on Login page.");
    }

    @Test(priority = 3, description = "TC-LOG-05 | REQ-01 | State transition: Logout blocks protected account/order URLs")
    public void tcLog05_logoutProtectsAccountAndOrderRoutes() {
        LoginPage loginPage = new LoginPage(driver).openDirectly(baseUrl);
        AccountPage accountPage = loginPage.loginExpectingSuccess(validEmail, validPassword);
        accountPage.logout();

        driver.get(baseUrl + "/index.php?route=account/order");
        Assert.assertTrue(driver.getCurrentUrl().contains("route=account/login"),
                "Expected logged-out user accessing Order History to redirect to Login page.");
    }
}
