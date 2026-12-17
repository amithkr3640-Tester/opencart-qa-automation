package com.opencart.qa.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.opencart.qa.drivers.DriverFactory;
import com.opencart.qa.utils.ExtentReportManager;
import com.opencart.qa.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Map;

public class TestListener implements ITestListener {

    private static final ThreadLocal<ExtentTest> TEST_NODE = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        ExtentReportManager.getInstance();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String title = buildTestTitle(result);
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentReportManager.getInstance().createTest(title, description == null ? "" : description);
        TEST_NODE.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = TEST_NODE.get();
        if (test != null) {
            test.log(Status.PASS, "Test passed");
        }
        TEST_NODE.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TEST_NODE.get();
        WebDriver driver = DriverFactory.getDriver();
        String screenshotPath = ScreenshotUtil.captureToFile(driver, result.getMethod().getMethodName());
        String base64 = ScreenshotUtil.captureBase64(driver);

        if (test != null) {
            test.log(Status.FAIL, result.getThrowable());
            if (screenshotPath != null) {
                test.info("Screenshot saved at: " + screenshotPath);
            }
            if (base64 != null) {
                test.fail("Failure Screenshot",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            }
        }
        TEST_NODE.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = TEST_NODE.get();
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable() != null ? result.getThrowable().getMessage() : "Test skipped");
        }
        TEST_NODE.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentReportManager.flush();
    }

    private String buildTestTitle(ITestResult result) {
        String baseName = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0 && params[0] instanceof Map<?, ?> map && map.containsKey("testCaseId")) {
            return map.get("testCaseId") + " - " + baseName;
        }
        return baseName;
    }
}
