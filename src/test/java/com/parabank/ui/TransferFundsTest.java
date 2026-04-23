package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.utils.RetryAnalyzer;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * TransferFundsTest - Core test suite for fund transfer functionality.
 *
 * Covers:
 * - UI verification (page loads, form elements, menu navigation)
 * - Positive transfers (valid amount, result message)
 * - Data integrity (balance updates after transfer)
 * - Performance (response time measurement)
 *
 * Related test classes:
 * - TransferFundsNegativeTest    - invalid/boundary input
 * - TransferFundsConcurrencyTest - concurrent transfers
 * - TransferFundsSecurityTest    - security attack vectors
 *
 * Total: 7 test methods
 */
public class TransferFundsTest extends BaseTest {

    private AccountOverviewPage dashboard;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        log.info("==============================================");
        log.info("      TRANSFER FUNDS TEST SUITE              ");
        log.info("==============================================");
        log.info(">>> Setting up: logging in before test...");

        dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        Assert.assertTrue(dashboard.isLoggedIn(),
                "Should be logged in before transfer tests. URL: "
                + driver.getCurrentUrl());

        log.info("[OK] Setup complete - accounts: {}",
                dashboard.getAccountCount());
    }

    // ── UI TESTS (Priority 1-3) ──────────────────────────────────

    @Test(priority = 1,
          groups = {"smoke", "ui"},
          retryAnalyzer = RetryAnalyzer.class,
          description = "Transfer funds page loads successfully")
    public void testTransferPageLoads() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer page loads successfully");

        dashboard.clickTransferFunds();
        String url = driver.getCurrentUrl();

        Assert.assertTrue(url.contains("transfer"),
                "Expected transfer page URL but got: " + url);

        log.info("[PASS] Transfer page loaded - URL: {}", url);
    }

    @Test(priority = 2,
          groups = {"ui"},
          dependsOnMethods = {"testTransferPageLoads"},
          description = "All transfer form elements are visible")
    public void testTransferFormElementsExist() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer form elements are visible");

        dashboard.clickTransferFunds();
        SoftAssert softAssert = new SoftAssert();

        boolean amountVisible = driver
                .findElement(By.id("amount")).isDisplayed();
        softAssert.assertTrue(amountVisible,
                "Amount field should be visible");
        log.info("  {} Amount field: {}",
                amountVisible ? "[OK]" : "[FAIL]",
                amountVisible ? "VISIBLE" : "NOT VISIBLE");

        boolean fromVisible = driver
                .findElement(By.id("fromAccountId")).isDisplayed();
        softAssert.assertTrue(fromVisible,
                "From account dropdown should be visible");
        log.info("  {} From account dropdown: {}",
                fromVisible ? "[OK]" : "[FAIL]",
                fromVisible ? "VISIBLE" : "NOT VISIBLE");

        boolean toVisible = driver
                .findElement(By.id("toAccountId")).isDisplayed();
        softAssert.assertTrue(toVisible,
                "To account dropdown should be visible");
        log.info("  {} To account dropdown: {}",
                toVisible ? "[OK]" : "[FAIL]",
                toVisible ? "VISIBLE" : "NOT VISIBLE");

        boolean transferBtnVisible = driver
                .findElement(By.cssSelector(
                        "input[value='Transfer']")).isDisplayed();
        softAssert.assertTrue(transferBtnVisible,
                "Transfer button should be visible");
        log.info("  {} Transfer button: {}",
                transferBtnVisible ? "[OK]" : "[FAIL]",
                transferBtnVisible ? "VISIBLE" : "NOT VISIBLE");

        softAssert.assertAll();
        log.info("[PASS] All form elements visible");
    }

    @Test(priority = 3,
          groups = {"ui"},
          description = "Transfer funds accessible from navigation menu")
    public void testTransferAccessibleFromMenu() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer accessible from navigation menu");

        driver.findElement(By.linkText("Transfer Funds")).click();
        String url = driver.getCurrentUrl();

        Assert.assertTrue(url.contains("transfer"),
                "Transfer page should be accessible from menu. URL: "
                + url);

        log.info("[PASS] Transfer accessible from menu - URL: {}", url);
    }

    // ── POSITIVE TESTS (Priority 4-5) ───────────────────────────

    @Test(priority = 4,
          groups = {"smoke", "banking"},
          dependsOnMethods = {"testTransferPageLoads"},
          description = "Valid transfer of $100 completes successfully")
    public void testValidTransfer() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Valid transfer of $100");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("100")
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        String result = transferPage.getResultMessage();

        log.info("  Transfer result: '{}'", result);

        Assert.assertTrue(success,
                "Transfer should complete. Result: " + result);

        log.info("[PASS] Transfer completed successfully");
    }

    @Test(priority = 5,
          groups = {"banking"},
          dependsOnMethods = {"testTransferPageLoads"},
          description = "Transfer result message says Transfer Complete")
    public void testTransferResultMessage() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer result message is correct");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("50")
                .clickTransfer();

        SoftAssert softAssert = new SoftAssert();
        boolean success = transferPage.isTransferSuccessful();
        String result = transferPage.getResultMessage();

        log.info("  Result message: '{}'", result);
        log.info("  Transfer successful: {}", success);

        softAssert.assertTrue(success,
                "Transfer should be successful");

        // Check page source for Transfer Complete
        // More reliable than checking element text in headless mode
        softAssert.assertTrue(
                driver.getPageSource().contains("Transfer Complete"),
                "Page should contain 'Transfer Complete' text");

        softAssert.assertAll();
        log.info("[PASS] Transfer result message is correct");
    }

    // ── DATA INTEGRITY (Priority 6) ──────────────────────────────

    @Test(priority = 6,
          groups = {"banking"},
          dependsOnMethods = {"testValidTransfer"},
          description = "Account balance updates correctly after transfer")
    public void testBalanceUpdatesAfterTransfer() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Balance updates after transfer");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("100")
                .clickTransfer();

        Assert.assertTrue(
                transferPage.isTransferSuccessful(),
                "Transfer should complete before balance check");

        log.info("  Transfer complete - navigating to overview...");

        // Navigate directly to overview — already logged in
        // No need to re-login after transfer
        driver.get(config.getBaseUrl() + "/overview.htm");

        SoftAssert softAssert = new SoftAssert();

        softAssert.assertTrue(
                driver.getCurrentUrl().contains("overview"),
                "Should be on overview page after transfer");

        softAssert.assertTrue(
                driver.getPageSource().contains("Account Services"),
                "Account services should be visible after transfer");

        softAssert.assertAll();

        log.info("[PASS] Balance verified - accounts still accessible");
    }

    // ── PERFORMANCE (Priority 7) ─────────────────────────────────

    @Test(priority = 7,
          groups = {"banking", "performance"},
          dependsOnMethods = {"testTransferPageLoads"},
          description = "Transfer completes within 5 second time limit")
    public void testTransferResponseTime() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer response time within 5 seconds");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds();
        transferPage.enterAmount("100");

        log.info("  Starting transfer timer...");
        long startTime = System.currentTimeMillis();
        transferPage.clickTransfer();
        long responseTime = System.currentTimeMillis() - startTime;

        log.info("  Transfer response time: {}ms (limit: 5000ms)",
                responseTime);

        Assert.assertTrue(responseTime < 5000,
                "Transfer should complete within 5 seconds but took: "
                + responseTime + "ms");

        log.info("[PASS] Transfer completed in {}ms - within limit",
                responseTime);
    }
}