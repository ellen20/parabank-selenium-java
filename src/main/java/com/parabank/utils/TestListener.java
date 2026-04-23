package com.parabank.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.parabank.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Paths;

public class TestListener implements ITestListener {

    private static final Logger log =
            LogManager.getLogger(TestListener.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest =
            new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        try {
            ConfigManager config = ConfigManager.getInstance();
            String reportPath = config.getReportPath();
            Files.createDirectories(Paths.get(reportPath));

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(
                            reportPath + "/ParaBankTestReport.html");
            sparkReporter.config().setDocumentTitle(
                    "ParaBank Test Report");
            sparkReporter.config().setReportName(
                    "ParaBank Automation Results");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Application", "ParaBank Demo");
            extent.setSystemInfo("Environment",
                    config.getBaseUrl());
            extent.setSystemInfo("Browser", config.getBrowser());

            log.info("==============================================");
            log.info("  Extent Report initialized");
            log.info("  Report path: {}/{}", reportPath,
                    "ParaBankTestReport.html");
            log.info("==============================================");

        } catch (Exception e) {
            log.error("Failed to initialize report: {}",
                    e.getMessage());
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extent.createTest(
                result.getMethod().getMethodName(),
                result.getMethod().getDescription());
        extentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().log(Status.PASS,
                "Test PASSED: " + result.getName());
        log.info("[PASS] {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        extentTest.get().log(Status.FAIL,
                result.getThrowable());
        log.error("[FAIL] {} - {}",
                result.getName(),
                result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        extentTest.get().log(Status.SKIP,
                "Test SKIPPED: " + result.getName());
        log.warn("[SKIP] {}", result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
            log.info("==============================================");
            log.info("  Test Suite Complete");
            log.info("  Passed:  {}",
                    context.getPassedTests().size());
            log.info("  Failed:  {}",
                    context.getFailedTests().size());
            log.info("  Skipped: {}",
                    context.getSkippedTests().size());
            log.info("  Report saved to: test-output/reports/");
            log.info("==============================================");
        }
    }
}