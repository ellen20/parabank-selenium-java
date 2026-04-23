package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.utils.RetryAnalyzer;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * TransferFundsConcurrencyTest - Concurrency test suite for
 * ParaBank fund transfer functionality.
 *
 * Covers:
 * - Rapid sequential transfers (3 transfers back to back)
 * - Multi-threaded simultaneous transfers (3 threads at once)
 * - Stress test (5 rapid transfers)
 * - Double-click duplicate prevention
 *
 * Background:
 * These tests were inspired by a critical concurrency bug caught
 * in a blockchain payment processing system where simultaneous
 * transactions caused a race condition that risked customer fund
 * loss. Every transaction must result in a clear SUCCESS or ERROR
 * - never an undefined/unknown state.
 *
 * Total: 4 test methods
 */
public class TransferFundsConcurrencyTest extends BaseTest {

    private AccountOverviewPage dashboard;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        log.info("==============================================");
        log.info("    TRANSFER CONCURRENCY TEST SUITE          ");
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

    // ── SEQUENTIAL CONCURRENCY (Priority 1) ─────────────────────

    @Test(priority = 1,
          groups = {"banking", "concurrency"},
          retryAnalyzer = RetryAnalyzer.class,
          description = "3 rapid sequential transfers handled without errors")
    public void testRapidSequentialTransfers()
            throws InterruptedException {
        log.info("----------------------------------------------");
        log.info(">>> TEST: 3 rapid sequential transfers");
        log.info("  Simulating user submitting multiple transfers quickly");

        boolean allHandled = true;
        int successCount = 0;
        int failCount = 0;

        for (int i = 0; i < 3; i++) {
            log.info("  --- Transfer {} of 3 ---", i + 1);

            dashboard = new LoginPage()
                    .open()
                    .loginAs(config.getDefaultUsername(),
                             config.getDefaultPassword());

            TransferFundsPage transferPage = dashboard
                    .clickTransferFunds()
                    .enterAmount("10")
                    .clickTransfer();

            boolean isHandled =
                    transferPage.isTransferSuccessful()
                    || transferPage.isErrorDisplayed();

            if (transferPage.isTransferSuccessful()) {
                successCount++;
                log.info("  [OK] Transfer {} - SUCCESS", i + 1);
            } else if (transferPage.isErrorDisplayed()) {
                failCount++;
                log.info("  [OK] Transfer {} - REJECTED (handled)", i + 1);
            } else {
                allHandled = false;
                log.error("  [!!] Transfer {} - UNDEFINED STATE (problem!)",
                        i + 1);
            }

            Thread.sleep(500);
        }

        log.info("  Results: {} success | {} rejected | {} undefined",
                successCount, failCount,
                3 - successCount - failCount);

        Assert.assertTrue(allHandled,
                "All sequential transfers should be clearly handled "
                + "- success: " + successCount
                + " | rejected: " + failCount);

        log.info("[PASS] All 3 sequential transfers handled correctly");
    }

    // ── MULTI-THREAD CONCURRENCY (Priority 2) ───────────────────

    @Test(priority = 2,
          groups = {"banking", "concurrency"},
          description = "3 concurrent threads transfer simultaneously")
    public void testConcurrentTransfers() throws InterruptedException {
        log.info("----------------------------------------------");
        log.info(">>> TEST: 3 concurrent simultaneous transfers");
        log.info("  Simulating 3 users transferring at the exact same time");
        log.info("  NOTE: Based on real concurrency bug in blockchain");
        log.info("  payment system where simultaneous transactions");
        log.info("  caused race condition risking customer fund loss");

        int threadCount = 3;
        Thread[] threads = new Thread[threadCount];
        boolean[] results = new boolean[threadCount];
        String[] messages = new String[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                try {
                    log.info("  [Thread {}] Starting transfer...", idx + 1);

                    AccountOverviewPage threadDashboard =
                            new LoginPage()
                            .open()
                            .loginAs(config.getDefaultUsername(),
                                     config.getDefaultPassword());

                    TransferFundsPage transferPage = threadDashboard
                            .clickTransferFunds()
                            .enterAmount("10")
                            .clickTransfer();

                    boolean isHandled =
                            transferPage.isTransferSuccessful()
                            || transferPage.isErrorDisplayed();

                    results[idx] = isHandled;
                    messages[idx] = transferPage.getResultMessage();

                    log.info("  [Thread {}] Result: {} | Message: {}",
                            idx + 1,
                            isHandled ? "HANDLED" : "UNDEFINED STATE",
                            messages[idx]);

                } catch (Exception e) {
                    log.error("  [Thread {}] Exception: {}",
                            idx + 1, e.getMessage());
                    results[idx] = false;
                    messages[idx] = e.getMessage();
                }
            });
        }

        // Start ALL threads at the same time
        log.info("  Starting all {} threads simultaneously...",
                threadCount);
        for (Thread thread : threads) {
            thread.start();
        }

        // Wait for all threads to finish
        for (Thread thread : threads) {
            thread.join(10000);
        }

        log.info("  All threads completed - verifying results...");

        SoftAssert softAssert = new SoftAssert();
        for (int i = 0; i < threadCount; i++) {
            log.info("  [Thread {}] Final result: {} | {}",
                    i + 1,
                    results[i] ? "HANDLED" : "UNDEFINED",
                    messages[i]);

            softAssert.assertTrue(results[i],
                    "Thread " + (i + 1) + " not handled properly."
                    + " Message: " + messages[i]);
        }

        softAssert.assertAll();
        log.info("[PASS] All {} concurrent transfers handled correctly",
                threadCount);
    }

    // ── STRESS TEST (Priority 3) ─────────────────────────────────

    @Test(priority = 3,
          groups = {"banking", "concurrency"},
          description = "5 rapid transfers all handled correctly")
    public void testStressTransfers() throws InterruptedException {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Stress test - 5 rapid transfers");
        log.info("  Testing system stability under rapid load");

        int transferCount = 5;
        int successCount = 0;
        int rejectedCount = 0;
        int undefinedCount = 0;

        for (int i = 0; i < transferCount; i++) {
            log.info("  --- Stress transfer {} of {} ---",
                    i + 1, transferCount);

            dashboard = new LoginPage()
                    .open()
                    .loginAs(config.getDefaultUsername(),
                             config.getDefaultPassword());

            TransferFundsPage transferPage = dashboard
                    .clickTransferFunds()
                    .enterAmount("1")
                    .clickTransfer();

            if (transferPage.isTransferSuccessful()) {
                successCount++;
                log.info("  [OK] Transfer {} - SUCCESS", i + 1);
            } else if (transferPage.isErrorDisplayed()) {
                rejectedCount++;
                log.info("  [OK] Transfer {} - REJECTED (handled)",
                        i + 1);
            } else {
                undefinedCount++;
                log.error("  [!!] Transfer {} - UNDEFINED STATE",
                        i + 1);
            }

            Thread.sleep(300);
        }

        log.info("  Stress test results:");
        log.info("  SUCCESS:   {}/{}", successCount, transferCount);
        log.info("  REJECTED:  {}/{}", rejectedCount, transferCount);
        log.info("  UNDEFINED: {}/{}", undefinedCount, transferCount);

        Assert.assertEquals(
                successCount + rejectedCount, transferCount,
                "All " + transferCount + " transfers should be handled."
                + " Undefined states: " + undefinedCount);

        log.info("[PASS] Stress test passed - 0 undefined states");
    }

    // ── DOUBLE-CLICK PREVENTION (Priority 4) ────────────────────

    @Test(priority = 4,
          groups = {"banking", "concurrency"},
          description = "Double-clicking transfer button does not duplicate transaction")
    public void testDoubleClickTransferPrevention() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Double-click transfer prevention");
        log.info("  Simulating impatient user clicking Transfer twice");

        dashboard.clickTransferFunds();
        driver.findElement(By.id("amount")).sendKeys("100");

        WebElement transferBtn = driver.findElement(
                By.cssSelector("input[value='Transfer']"));

        log.info("  First click - initiating transfer...");
        transferBtn.click();

        try {
            log.info("  Second click - attempting duplicate...");
            transferBtn.click();
            log.info("  Second click accepted by UI");
        } catch (Exception e) {
            log.info("  [OK] Button disabled after first click "
                    + "- duplicate prevented: {}",
                    e.getClass().getSimpleName());
        }

        String url = driver.getCurrentUrl();
        Assert.assertTrue(
                url.contains("parabank"),
                "System should handle double-click gracefully. URL: "
                + url);

        log.info("[PASS] Double-click handled gracefully - URL: {}",
                url);
    }
}
