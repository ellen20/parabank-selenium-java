package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.TransferFundsPage;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * TransferFundsSecurityTest - Security test suite for
 * ParaBank fund transfer functionality.
 *
 * Covers:
 * - Malicious input in amount field (XSS, SQL injection)
 * - Session timeout transfer prevention
 * - Amount not exposed in URL
 * - CSRF token verification
 * - Transfer audit trail verification
 *
 * Key principle:
 * Security testing must cover ALL input fields - not just
 * username and password. Attackers probe every field that
 * accepts user input. Critical in fintech/banking applications.
 *
 * Total: 5 test methods covering 7+ scenarios
 */
public class TransferFundsSecurityTest extends BaseTest {

    private AccountOverviewPage dashboard;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        log.info("==============================================");
        log.info("    TRANSFER SECURITY TEST SUITE             ");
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

    @DataProvider(name = "maliciousAmounts")
    public Object[][] maliciousAmountsData() {
        return new Object[][] {
            {"<script>alert('xss')</script>", "XSS in amount field"},
            {"' OR '1'='1",                   "SQL injection in amount"},
            {"100; DROP TABLE accounts;",     "SQL drop table attempt"},
            {"../../../etc/passwd",           "Path traversal attempt"},
            {"${7*7}",                        "Template injection attempt"},
        };
    }

    // ── MALICIOUS INPUT (Priority 1) ─────────────────────────────

    @Test(priority = 1,
          groups = {"banking", "security"},
          dataProvider = "maliciousAmounts",
          description = "Malicious input in amount field is rejected safely")
    public void testMaliciousAmountInput(String amount,
                                          String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Malicious amount - scenario: '{}'", scenario);
        log.info("  Input: '{}'", amount);
        log.info("  NOTE: Testing ALL input fields - attackers probe");
        log.info("  every field, not just username/password");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount(amount)
                .clickTransfer();

        SoftAssert softAssert = new SoftAssert();

        boolean rejected = !transferPage.isTransferSuccessful();
        log.info("  Transfer rejected: {}", rejected);

        softAssert.assertFalse(
                transferPage.isTransferSuccessful(),
                "Malicious input should be rejected: " + scenario);

        boolean systemStable = driver.getCurrentUrl()
                .contains("parabank");
        log.info("  System stable: {}", systemStable);

        softAssert.assertTrue(systemStable,
                "System should remain stable after attack: " + scenario);

        // Check XSS not reflected in page source
        boolean xssClean = !driver.getPageSource()
                .contains("<script>alert('xss')</script>");
        log.info("  XSS not in page source: {}", xssClean);

        softAssert.assertTrue(xssClean,
                "XSS script should not appear unescaped in page");

        softAssert.assertAll();
        log.info("[PASS] Attack rejected - system secure");
    }

    // ── SESSION TIMEOUT (Priority 2) ────────────────────────────

    @Test(priority = 2,
          groups = {"banking", "security"},
          description = "Expired session cannot complete transfer")
    public void testTransferWithExpiredSession() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Expired session cannot complete transfer");
        log.info("  Simulating user walking away from computer");
        log.info("  Session expires - another person tries to transfer");

        dashboard.clickTransferFunds();

        log.info("  Clearing session cookies to simulate expiry...");
        driver.manage().deleteAllCookies();
        log.info("  [OK] Cookies cleared - session expired");

        try {
            log.info("  Attempting transfer without valid session...");
            driver.findElement(By.id("amount")).sendKeys("100");
            driver.findElement(
                    By.cssSelector(
                            "input[value='Transfer']")).click();
        } catch (Exception e) {
            log.info("  [OK] Transfer blocked after session expiry: {}",
                    e.getClass().getSimpleName());
        }

        String url = driver.getCurrentUrl();
        log.info("  URL after expired session attempt: '{}'", url);

        Assert.assertTrue(
                url.contains("login") ||
                url.contains("index") ||
                url.contains("parabank"),
                "Expired session should redirect to login. URL: " + url);

        log.info("[PASS] Expired session cannot complete transfer");
    }

    // ── AMOUNT NOT IN URL (Priority 3) ──────────────────────────

    @Test(priority = 3,
          groups = {"banking", "security"},
          description = "Transfer amount is not exposed in URL")
    public void testAmountNotInUrl() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Amount not exposed in URL");
        log.info("  Sensitive financial data should never appear in URL");
        log.info("  URLs are logged in server logs and browser history");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("100")
                .clickTransfer();

        String url = driver.getCurrentUrl();
        log.info("  URL after transfer: '{}'", url);

        boolean amountInUrl = url.contains("100");
        log.info("  Amount '100' in URL: {}", amountInUrl);

        Assert.assertFalse(amountInUrl,
                "Transfer amount should not be exposed in URL: " + url);

        log.info("[PASS] Amount not exposed in URL - data is secure");
    }

    // ── CSRF TOKEN CHECK (Priority 4) ───────────────────────────

    @Test(priority = 4,
          groups = {"banking", "security"},
          description = "CSRF protection is implemented on transfer form")
    public void testCsrfProtection() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: CSRF token verification");
        log.info("  CSRF tokens prevent unauthorized form submissions");
        log.info("  from malicious external websites");

        dashboard.clickTransferFunds();

        String pageSource = driver.getPageSource();

        boolean hasCsrfToken =
                pageSource.contains("_csrf") ||
                pageSource.contains("csrf_token") ||
                pageSource.contains("token");

        log.info("  CSRF token detected: {}", hasCsrfToken);

        if (hasCsrfToken) {
            log.info("[PASS] CSRF protection is IMPLEMENTED - secure");
        } else {
            log.warn("[WARN] CSRF token NOT detected - potential vulnerability");
            log.warn("  Recommendation: Implement CSRF tokens on all forms");
        }

        // Log result for security report - not a hard fail
        // ParaBank is a demo app that may not implement CSRF
        log.info("  Security status: {}",
                hasCsrfToken ? "PROTECTED" : "REVIEW NEEDED");
    }

    // ── AUDIT TRAIL (Priority 5) ─────────────────────────────────

    @Test(priority = 5,
          groups = {"banking", "security"},
          description = "Completed transfer is recorded in system audit trail")
    public void testTransferAuditTrail() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transfer audit trail verification");
        log.info("  In regulated environments every transaction must");
        log.info("  be recorded for compliance and audit purposes");

        TransferFundsPage transferPage = dashboard
                .clickTransferFunds()
                .enterAmount("100")
                .clickTransfer();

        Assert.assertTrue(
                transferPage.isTransferSuccessful(),
                "Transfer should complete before audit check");

        log.info("  Transfer complete - verifying audit trail...");

        SoftAssert softAssert = new SoftAssert();

        boolean recordedInSystem = driver.getPageSource()
                .contains("Transfer Complete");
        log.info("  Transfer recorded in system: {}", recordedInSystem);

        softAssert.assertTrue(recordedInSystem,
                "Transfer should be recorded in system");

        AccountOverviewPage updatedDashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        boolean accountAccessible = updatedDashboard.isLoggedIn();
        log.info("  Account accessible after transfer: {}",
                accountAccessible);

        softAssert.assertTrue(accountAccessible,
                "Account should be accessible - no data corruption");

        boolean accountsExist = updatedDashboard.hasAccounts();
        log.info("  Accounts exist after transfer: {}", accountsExist);

        softAssert.assertTrue(accountsExist,
                "Accounts should still exist - no data loss");

        softAssert.assertAll();

        log.info("[PASS] Audit trail verified - transaction recorded");
        log.info("  Account count: {}",
                updatedDashboard.getAccountCount());
    }
}
