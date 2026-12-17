package com.opencart.qa.tests;

import com.opencart.qa.config.ConfigManager;
import com.opencart.qa.pages.AccountPage;
import com.opencart.qa.pages.EditAccountPage;
import com.opencart.qa.pages.HomePage;
import com.opencart.qa.pages.RegisterPage;
import com.opencart.qa.utils.JsonDataReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

public class RegistrationTests extends BaseTest {

    private static final String DUMMY_PASSWORD = "DummyPass123!";

    @DataProvider(name = "registrationBoundaryAndNegativeData")
    public Object[][] registrationData() {
        return JsonDataReader.readTestData("testdata/registration-data.json");
    }

    @Test(priority = 1, description = "TC-REG-01 | REQ-02 | Valid user registration from homepage")
    public void tcReg01_validRegistrationFromHomepage() {
        String email = uniqueDummyEmail("tc_reg01");
        RegisterPage registerPage = new HomePage(driver)
                .open(baseUrl)
                .navigateToRegister();

        boolean created = registerPage.registerExpectingSuccess("Alex", "Tester", email, DUMMY_PASSWORD);
        Assert.assertTrue(created, "Expected account success/dashboard heading after registration.");
    }

    @Test(priority = 2, description = "TC-REG-02 | REQ-02 | Duplicate email registration blocked")
    public void tcReg02_duplicateEmailRegistrationBlocked() {
        String duplicateEmail = uniqueDummyEmail("tc_reg02_dup");
        RegisterPage firstPage = new HomePage(driver).open(baseUrl).navigateToRegister();
        Assert.assertTrue(firstPage.registerExpectingSuccess("Alex", "First", duplicateEmail, DUMMY_PASSWORD));
        new AccountPage(driver).logout();

        RegisterPage secondPage = new RegisterPage(driver).openDirectly(baseUrl);
        secondPage.fillForm("Alex", "Second", duplicateEmail, DUMMY_PASSWORD, true);
        secondPage.submit();

        Assert.assertTrue(secondPage.waitForValidationError(), "Expected duplicate email warning.");
        Assert.assertTrue(secondPage.isOnRegisterPage(), "User should remain on Register page on duplicate email.");
    }

    @Test(priority = 3, description = "TC-REG-03 | REQ-02 | Registration blocked when Privacy Policy unchecked")
    public void tcReg03_privacyPolicyUncheckedBlocked() {
        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        registerPage.fillForm("Alex", "NoPolicy", uniqueDummyEmail("tc_reg03"), DUMMY_PASSWORD, false);
        registerPage.submit();

        Assert.assertTrue(registerPage.waitForValidationError(), "Expected Privacy Policy agreement error.");
        Assert.assertTrue(registerPage.isOnRegisterPage(), "User should remain on Register page without agreeing.");
    }

    @Test(priority = 4, dataProvider = "registrationBoundaryAndNegativeData",
            description = "TC-REG-04 & TC-REG-06 | REQ-02 | Data-driven password min boundary and negative inputs")
    public void tcReg04_06_dataDrivenRegistrationValidation(Map<String, Object> row) {
        String firstName = String.valueOf(row.get("firstName"));
        String lastName = String.valueOf(row.get("lastName"));
        String emailMode = String.valueOf(row.get("emailMode"));
        String email = "UNIQUE".equals(emailMode)
                ? uniqueDummyEmail("tc_reg_dd")
                : String.valueOf(row.get("email"));
        String password = String.valueOf(row.get("password"));
        boolean agreePolicy = Boolean.parseBoolean(String.valueOf(row.get("agreePolicy")));
        boolean expectSuccess = Boolean.parseBoolean(String.valueOf(row.get("expectSuccess")));
        String tcId = String.valueOf(row.get("testCaseId"));

        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        if (expectSuccess) {
            boolean created = registerPage.registerExpectingSuccess(firstName, lastName, email, password);
            Assert.assertTrue(created, tcId + " expected successful registration.");
        } else {
            registerPage.fillForm(firstName, lastName, email, password, agreePolicy);
            registerPage.submit();
            Assert.assertTrue(registerPage.waitForValidationError(),
                    tcId + " expected validation error, got: " + registerPage.getCollectedErrorSummary());
            Assert.assertTrue(registerPage.isOnRegisterPage(), tcId + " should stay on Register page.");
        }
    }

    @Test(priority = 5, description = "TC-REG-05 | REQ-02 | Upper boundary validation aligned to OpenCart 4.1.0.4 (name 1-32, password 6-40)")
    public void tcReg05_upperBoundaryValidation() {
        int maxName = ConfigManager.getNameMaxLength();
        int maxPassword = ConfigManager.getPasswordMaxLength();

        // Valid max boundary check (name=32, password=40)
        String maxValidName = "A".repeat(maxName);
        String maxValidPass = "P".repeat(maxPassword);
        RegisterPage validPage = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(
                validPage.registerExpectingSuccess(maxValidName, "Valid", uniqueDummyEmail("tc_reg05_ok"), maxValidPass),
                "Expected max valid lengths (name=" + maxName + ", password=" + maxPassword + ") to succeed."
        );
        new AccountPage(driver).logout();

        // Over-max name boundary check (33-char First Name)
        String overMaxName = "A".repeat(maxName + 1);
        RegisterPage overMaxNamePage = new RegisterPage(driver).openDirectly(baseUrl);
        overMaxNamePage.fillForm(overMaxName, "Valid", uniqueDummyEmail("tc_reg05_name33"), DUMMY_PASSWORD, true);
        overMaxNamePage.submit();
        Assert.assertTrue(overMaxNamePage.waitForValidationError(),
                "Expected validation error for over-max First Name (" + (maxName + 1) + " chars).");
        Assert.assertTrue(overMaxNamePage.isOnRegisterPage(),
                "User should remain on Register page on 33-char First Name.");

        // Over-max password boundary check (password=41)
        String overMaxPass = "P".repeat(maxPassword + 1);
        RegisterPage invalidPage = new RegisterPage(driver).openDirectly(baseUrl);
        invalidPage.fillForm("Alex", "OverMax", uniqueDummyEmail("tc_reg05_bad"), overMaxPass, true);
        invalidPage.submit();
        Assert.assertTrue(invalidPage.waitForValidationError(),
                "Expected validation error for over-max password (" + (maxPassword + 1) + " chars).");
    }

    @Test(priority = 6, description = "TC-REG-07 | REQ-02 US 2.2 | Update Account Information positive")
    public void tcReg07_updateAccountInformationPositive() {
        String email = uniqueDummyEmail("tc_reg07");
        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(registerPage.registerExpectingSuccess("Initial", "User", email, DUMMY_PASSWORD));

        EditAccountPage editPage = registerPage.continueToAccountDashboard().openEditAccount();
        String successAlert = editPage.updateNameExpectingSuccess("Updated", "QaUser");
        Assert.assertTrue(successAlert.toLowerCase().contains("updated"),
                "Expected account update confirmation, got: " + successAlert);

        driver.navigate().refresh();
        Assert.assertEquals(editPage.getFirstNameValue(), "Updated");
        Assert.assertEquals(editPage.getLastNameValue(), "QaUser");
    }

    @Test(priority = 7, description = "TC-REG-08 | REQ-02 US 2.2 | Update Account Information negative (blank First Name)")
    public void tcReg08_updateAccountInformationBlankFirstNameBlocked() {
        String email = uniqueDummyEmail("tc_reg08");
        RegisterPage registerPage = new RegisterPage(driver).openDirectly(baseUrl);
        Assert.assertTrue(registerPage.registerExpectingSuccess("Valid", "User", email, DUMMY_PASSWORD));

        EditAccountPage editPage = registerPage.continueToAccountDashboard().openEditAccount();
        Assert.assertTrue(editPage.updateExpectingValidationError("", "User", null),
                "Expected validation error when clearing First Name.");
    }
}
