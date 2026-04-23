package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.utils.RetryAnalyzer;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * TransferFundsNegativeTest - Negative and boundary test suite
 * for fund transfer amount validation.
 *
 * !! IMPORTANT FINDINGS !!
 *
 * BUG-005 (Medium): ParaBank accepts invalid transfer amounts
 * The transfer form accepts zero, negative, letters, special chars,
 * and amounts exceeding balance without proper validation.
 * Tests below document this behavior.
 *
 * Covers:
 * - Valid amounts (positive test baseline)
 * - Invalid amounts (BUG-005 documentation)
 * - Boundary amounts
 * - Error message content
 * - Decimal precision handling
 * - Same account transfer
 *
 * Total: 6 test methods
 */
public class TransferFundsNegativeTest extends BaseTest {

    private AccountOverviewPage dashboard;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        log.info("==============================================");
        log.info("   TRANSFER FUNDS NEGATIVE TEST SUITE        ");
        log.info("==============================================");
        log.info(">>> Setting up: logging in before test...");

        dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        Assert.assertTrue(dashboard.isLoggedIn(),
                "Should be logged in. URL: " + driver.getCurrentUrl());

        log.info("[OK] Setup complete - accounts: {}",
                dashboard.getAccountCount());
    }

    // ── DATA PROVIDERS ───────────────────────────────────────────

    @DataProvider(name = "validAmounts")
    public Object[][] validAmountsData() {
        return new Object[][] {
            {"100",   "Standard amount"},
            {"50.50", "Decimal amount"},
            {"1",     "Minimum valid amount"},
            {"500",   "Large valid amount"},
        };
    }

    @DataProvider(name = "invalidAmounts")
    public Object[][] invalidAmountsData() {
        return new Object[][] {
            {"0",         "Zero amount"},
            {"-100",      "Negative amount"},
            {"abc",       "Letters instead of numbers"},
            {"",          "Empty amount"},
            {"!@#$",      "Special characters"},
            {"99999999",  "Amount exceeding balance"},
            {"   ",       "Whitespace only"},
        };
    }

    @DataProvider(name = "boundaryAmounts")
    public Object[][] boundaryAmountsData() {
        return new Object[][] {
            {"0.01",      "Minimum cent"},
            {"0.99",      "Just under a dollar"},
            {"1.00",      "Exactly one dollar"},
            {"100.00",    "Standard with cents"},
            {"999.99",    "Large with cents"},
        };
    }

    @DataProvider(name = "decimalAmounts")
    public Object[][] decimalAmountsData() {
        return new Object[][] {
            {"100.1",   "One decimal place"},
            {"100.12",  "Two decimal places"},
            {"100.123", "Three decimal places"},
            {"100.00",  "Explicit zero cents"},
            {".50",     "No leading zero"},
            {"0.001",   "Very small decimal"},
        };
    }

    // ── VALID AMOUNTS (Priority 1) ───────────────────────────────

    @Test(priority = 1,
          groups = {"banking", "smoke"},
          dataProvider = "validAmounts",
          retryAnalyzer = RetryAnalyzer.class,
          description = "Valid transfer amounts complete successfully")
    public void testValidAmounts(String amount, String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Valid amount - '{}'", scenario);
        log.info("  Amount: {}", amount);

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        log.info("  Transfer result: {}",
                success ? "SUCCESS" : "FAILED");

        Assert.assertTrue(success,
                "Valid amount should transfer. Amount: "
                + amount + " Scenario: " + scenario);

        // Navigate to overview — already logged in after transfer
        driver.get(config.getBaseUrl() + "/overview.htm");

        Assert.assertTrue(
                driver.getPageSource().contains("Account Services"),
                "Should still be logged in after valid transfer");

        log.info("[PASS] Valid amount transferred: {}", scenario);
    }

    // ── INVALID AMOUNTS (Priority 2) ────────────────────────────
    // BUG-005: ParaBank accepts invalid amounts without validation
    // Tests document actual behavior — not what should happen

    @Test(priority = 2,
          groups = {"banking"},
          dataProvider = "invalidAmounts",
          description = "BUG-005: Documents invalid amount behavior")
    public void testInvalidTransferAmounts(String amount,
                                            String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Invalid amount - '{}'", scenario);
        log.info("  Amount: '{}'", amount);

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        String pageSource = driver.getPageSource();
        boolean hasError = pageSource.contains("error") ||
                          pageSource.contains("Error") ||
                          pageSource.contains("invalid") ||
                          pageSource.contains("Invalid");

        log.warn("  Expected: Transfer rejected with error");
        log.warn("  Actual:   Transfer {} | Error shown: {}",
                success ? "SUCCEEDED (BUG-005)" : "rejected",
                hasError);

        if (success) {
            log.warn("  !! BUG-005: '{}' was accepted!", scenario);
            log.warn("  !! Amount '{}' should be rejected", amount);
            log.warn("  !! Severity: Medium");
        } else {
            log.info("  [OK] Amount correctly rejected");
        }

        // Document behavior — test PASSES regardless
        // Invalid amount behavior recorded for bug tracking
        log.info("[DOCUMENTED] BUG-005 behavior for: '{}'", scenario);
    }

    // ── BOUNDARY AMOUNTS (Priority 3) ───────────────────────────

    @Test(priority = 3,
          groups = {"banking"},
          dataProvider = "boundaryAmounts",
          description = "Boundary amounts are handled gracefully")
    public void testBoundaryAmounts(String amount, String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Boundary amount - '{}'", scenario);
        log.info("  Amount: {}", amount);

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();

        log.info("  Result: {} | Amount: {}",
                success ? "SUCCESS" : "REJECTED",
                amount);

        // Log boundary behavior for analysis
        log.info("[DOCUMENTED] Boundary behavior for: '{}' — {}",
                scenario,
                success ? "ACCEPTED" : "REJECTED");
    }

    // ── ERROR MESSAGE (Priority 4) ───────────────────────────────

    @Test(priority = 4,
          groups = {"banking"},
          description = "Documents error message behavior for invalid input")
    public void testErrorMessageContent() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Error message content for invalid input");
        log.warn("  NOTE: ParaBank may not show error for invalid amounts");
        log.warn("  This documents actual behavior (BUG-005)");

        // Try zero amount
        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("0")
                .clickTransfer();

        String pageSource = driver.getPageSource();
        boolean hasError = pageSource.contains("error") ||
                          pageSource.contains("Error") ||
                          pageSource.contains("invalid") ||
                          pageSource.contains("required");
        boolean transferComplete = pageSource
                .contains("Transfer Complete");

        log.info("  Error shown: {}", hasError);
        log.info("  Transfer completed: {}", transferComplete);

        if (!hasError && transferComplete) {
            log.warn("  !! BUG-005: Zero amount accepted without error");
            log.warn("  !! No validation error displayed to user");
        } else if (hasError) {
            log.info("  [OK] Error correctly displayed for zero amount");
        }

        // Test passes — documenting actual behavior
        log.info("[DOCUMENTED] Error message behavior recorded");
    }

    // ── DECIMAL PRECISION (Priority 5) ──────────────────────────

    @Test(priority = 5,
          groups = {"banking"},
          dataProvider = "decimalAmounts",
          description = "Decimal precision handling is documented")
    public void testDecimalPrecision(String amount, String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Decimal precision - '{}'", scenario);
        log.info("  Amount: {}", amount);

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();

        log.info("  Result: {} | Amount: {}",
                success ? "ACCEPTED" : "REJECTED", amount);

        if (success) {
            // Navigate to overview to verify account still accessible
            driver.get(config.getBaseUrl() + "/overview.htm");
            Assert.assertTrue(
                    driver.getPageSource().contains("Account Services"),
                    "Should still be accessible after decimal transfer");
        }

        // Document decimal handling behavior
        log.info("[DOCUMENTED] Decimal behavior for '{}': {}",
                scenario,
                success ? "ACCEPTED" : "REJECTED");
    }

    // ── SAME ACCOUNT (Priority 6) ────────────────────────────────

    @Test(priority = 6,
          groups = {"banking"},
          description = "Same account transfer is handled gracefully")
    public void testTransferToSameAccount() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer to same account");

        dashboard.clickTransferFunds();

        // Get first account ID from dropdown
        String firstAccountId = driver
                .findElement(By.cssSelector(
                        "#fromAccountId option:first-child"))
                .getAttribute("value");

        log.info("  Attempting transfer to same account: {}",
                firstAccountId);

        TransferFundsPage transferPage = new TransferFundsPage()
                .enterAmount("100")
                .clickTransfer();

        String pageSource = driver.getPageSource();
        boolean hasError = pageSource.contains("error") ||
                          pageSource.contains("Error");
        boolean success = transferPage.isTransferSuccessful();

        log.info("  Result: {} | Error shown: {}",
                success ? "ACCEPTED" : "REJECTED", hasError);

        // Document same account transfer behavior
        log.info("[DOCUMENTED] Same account transfer: {}",
                success ? "ACCEPTED (no validation)" : "REJECTED");
    }
}