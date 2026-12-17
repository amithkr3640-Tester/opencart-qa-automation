package com.opencart.qa.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.opencart.qa.config.ConfigManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ExtentReportManager {

    private static ExtentReports extentReports;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            Path reportPath = Paths.get("target", "reports", "extent-report.html");
            try {
                Files.createDirectories(reportPath.getParent());
            } catch (IOException e) {
                throw new IllegalStateException("Cannot create report directory", e);
            }

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toFile());
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("OpenCart QA Automation Report");
            spark.config().setReportName("OpenCart 4.x E2E Test Execution");

            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
            extentReports.setSystemInfo("Application", "OpenCart 4.x");
            extentReports.setSystemInfo("Base URL", ConfigManager.getBaseUrl());
            extentReports.setSystemInfo("Browser", ConfigManager.getBrowser());
            extentReports.setSystemInfo("Headless", String.valueOf(ConfigManager.isHeadless()));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extentReports;
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}
