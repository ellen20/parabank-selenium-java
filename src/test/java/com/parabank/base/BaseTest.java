package com.parabank.base;

import com.parabank.config.ConfigManager;
import com.parabank.utils.DriverFactory;
import com.parabank.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    protected WebDriver driver;
    protected ConfigManager config;
    protected static final Logger log =
            LogManager.getLogger(BaseTest.class);

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        config = ConfigManager.getInstance();
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        log.info(">>> Browser opened - {}",
                config.getBrowser());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("[FAIL] {} - {}",
                    result.getName(),
                    result.getThrowable().getMessage());
            if (config.isScreenshotOnFailure()) {
                String path = ScreenshotUtils.captureScreenshot(
                        driver, result.getName());
                log.info("[SCREENSHOT] {}",
                        path != null ? path : "Failed to capture");
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            log.info("[PASS] {}", result.getName());
        } else {
            log.warn("[SKIP] {}", result.getName());
        }
        DriverFactory.quitDriver();
        log.info(">>> Browser closed");
    }
}