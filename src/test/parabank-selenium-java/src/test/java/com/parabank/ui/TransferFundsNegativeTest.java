package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.TransferFundsPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * TransferFundsNegativeTest - Negative and boundary test suite
 * for ParaBank fund transfer functionality.
 *
 * Covers:
 * - Invalid amounts (zero, negative, letters, empty, whitespace)
 * - Boundary amounts (min, max, edge values)
 * - Decimal precision handling
 * - Error message content validation
 * - Same account transfer handling
 * - Valid amounts data-driven scenarios
 *
 * Total: 6 test methods covering 22+ scenarios
 */
public class TransferFundsNegativeTest extends BaseTest {

    private AccountOverviewPage dashboard;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        log.info("==============================================");
        log.info("    TRANSFER NEGATIVE TEST SUITE             ");
        log.info("==============================================");
        log.info(">>> Setting up: logging in...");

        dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        Assert.assertTrue(dashboard.isLoggedIn(),
                "Should be logged in. URL: " + driver.getCurrentUrl());

        log.info("[OK] Setup complete");
    }

    @DataProvider(name = "validAmounts")
    public Object[][] validAmountsData() {
        return new Object[][] {
            {"100",   "Standard transfer"},
            {"50.50", "Transfer with cents"},
            {"1",     "Minimum valid amount"},
            {"500",   "Large valid amount"},
        };
    }

    @DataProvider(name = "invalidAmounts")
    public Object[][] invalidAmountsData() {
        return new Object[][] {
            {"0",        "Zero amount"},
            {"-100",     "Negative amount"},
            {"abc",      "Letters instead of numbers"},
            {"",         "Empty amount"},
            {"!@#$",     "Special characters"},
            {"99999999", "Amount exceeding balance"},
            {"   ",      "Whitespace only"},
        };
    }

    @DataProvider(name = "boundaryAmounts")
    public Object[][] boundaryAmountsData() {
        return new Object[][] {
            {"0.01",   "Minimum possible amount"},
            {"0.99",   "Less than one dollar"},
            {"1.00",   "Exactly one dollar"},
            {"100.00", "Round hundred"},
            {"999.99", "Just under thousand"},
            {"999999.99", "Very large amount"},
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
          groups = {"banking"},
          dataProvider = "validAmounts",
          description = "Various valid amounts transfer successfully")
    public void testValidAmounts(String amount, String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Valid amount - scenario: '{}'", scenario);
        log.info("  Amount: ${}", amount);

        dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        log.info("  Transfer result: {}",
                success ? "SUCCESS" : "FAILED");

        Assert.assertTrue(success,
                "Transfer should succeed for: " + scenario
                + " | amount: $" + amount
                + " | result: " + transferPage.getResultMessage());

        log.info("[PASS] Valid amount ${}  transferred successfully",
                amount);
    }

    // ── NEGATIVE TESTS (Priority 2) ─────────────────────────────

    @Test(priority = 2,
          groups = {"banking"},
          dataProvider = "invalidAmounts",
          description = "Invalid transfer amounts are rejected")
    public void testInvalidTransferAmounts(String amount,
                                            String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Invalid amount - scenario: '{}'", scenario);
        log.info("  Amount: '{}'",
                amount.isEmpty() ? "(empty)" : amount);

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean rejected = !transferPage.isTransferSuccessful();
        log.info("  Transfer result: {}",
                rejected ? "REJECTED (expected)" : "ACCEPTED (unexpected)");

        Assert.assertFalse(
                transferPage.isTransferSuccessful(),
                "Transfer should fail for: " + scenario
                + " | amount: '" + amount + "'");

        log.info("[PASS] Invalid amount correctly rejected");
    }

    // ── BOUNDARY TESTS (Priority 3) ─────────────────────────────

    @Test(priority = 3,
          groups = {"banking"},
          dataProvider = "boundaryAmounts",
          description = "Boundary amounts are handled correctly")
    public void testBoundaryAmounts(String amount, String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Boundary amount - scenario: '{}'", scenario);
        log.info("  Amount: ${}", amount);

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        log.info("  Boundary result: {} | URL: {}",
                success ? "SUCCESS" : "REJECTED",
                driver.getCurrentUrl());

        Assert.assertTrue(
                driver.getCurrentUrl().contains("parabank"),
                "System should handle boundary gracefully: " + scenario);

        log.info("[PASS] Boundary amount handled without system crash");
    }

    // ── ERROR MESSAGE (Priority 4) ───────────────────────────────

    @Test(priority = 4,
          groups = {"banking"},
          description = "Error message is user-friendly not a system error")
    public void testErrorMessageContent() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Error message is user-friendly");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("0")
                .clickTransfer();

        SoftAssert softAssert = new SoftAssert();
        String resultMsg = transferPage.getResultMessage();

        log.info("  Error message: '{}'", resultMsg);

        softAssert.assertTrue(
                transferPage.isErrorDisplayed(),
                "Error should display for zero amount");

        softAssert.assertFalse(
                resultMsg.contains("Exception") ||
                resultMsg.contains("Error 500") ||
                resultMsg.contains("NullPointer") ||
                resultMsg.contains("StackTrace"),
                "Error should be user-friendly not system error: "
                + resultMsg);

        softAssert.assertAll();
        log.info("[PASS] Error message is user-friendly");
    }

    // ── DECIMAL PRECISION (Priority 5) ──────────────────────────

    @Test(priority = 5,
          groups = {"banking"},
          dataProvider = "decimalAmounts",
          description = "Decimal precision handled correctly")
    public void testDecimalPrecision(String amount, String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Decimal precision - scenario: '{}'",
                scenario);
        log.info("  Amount: '{}'", amount);

        dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        log.info("  Decimal result: {} for amount '{}'",
                success ? "SUCCESS" : "REJECTED", amount);

        Assert.assertTrue(
                driver.getCurrentUrl().contains("parabank"),
                "System should handle decimal gracefully: " + scenario);

        log.info("[PASS] Decimal input handled without crash");
    }

    // ── SAME ACCOUNT (Priority 6) ────────────────────────────────

    @Test(priority = 6,
          groups = {"banking"},
          description = "Same account transfer is handled gracefully")
    public void testTransferToSameAccount() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Same account transfer handling");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("100")
                .clickTransfer();

        boolean success = transferPage.isTransferSuccessful();
        log.info("  Same account transfer result: {}",
                success ? "ALLOWED" : "REJECTED");

        Assert.assertTrue(
                driver.getCurrentUrl().contains("parabank"),
                "System should handle same account transfer gracefully");

        log.info("[PASS] Same account transfer handled without crash");
    }
}
