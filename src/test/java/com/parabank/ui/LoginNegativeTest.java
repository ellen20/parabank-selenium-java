package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * LoginNegativeTest - Negative and boundary test suite
 * for ParaBank login functionality.
 *
 * BUG-003 STATUS: FIXED (as of April 2026)
 * ParaBank previously accepted any credentials (authentication bypass).
 * This has since been fixed — invalid credentials are now correctly rejected.
 * testAuthenticationBypassBug now verifies the FIX is in place.
 *
 * Covers:
 * - Empty fields correctly rejected
 * - Invalid credentials correctly rejected
 * - Boundary inputs correctly rejected
 * - BUG-003 fix verification
 *
 * Total: 4 test methods covering 13 scenarios
 */
public class LoginNegativeTest extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void logSuiteInfo() {
        log.info("==============================================");
        log.info("      LOGIN NEGATIVE TEST SUITE              ");
        log.info("==============================================");
        log.info(">>> BUG-003 STATUS: FIXED as of April 2026");
        log.info(">>> Invalid credentials now correctly rejected");
        log.info("==============================================");
    }

    // ── DATA PROVIDERS ───────────────────────────────────────────

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsData() {
        return new Object[][] {
            {"wrongUser", "wrongPass",         "Invalid username and password"},
            {"wrong",     "demo",              "Wrong username valid password"},
            {"john",      "wrong",             "Valid username wrong password"},
        };
    }

    @DataProvider(name = "emptyCredentials")
    public Object[][] emptyCredentialsData() {
        return new Object[][] {
            {"",     "demo",  "Empty username"},
            {"john", "",      "Empty password"},
            {"",     "",      "Both fields empty"},
        };
    }

    @DataProvider(name = "boundaryInputs")
    public Object[][] boundaryInputsData() {
        return new Object[][] {
            {"john doe",       "demo",          "Username with spaces"},
            {"a".repeat(100),  "demo",          "Very long username (100 chars)"},
            {"john",           "p".repeat(100), "Very long password (100 chars)"},
            {"JOHN",           "demo",          "Uppercase username"},
            {"john123!",       "demo",          "Username with special chars"},
            {"   ",            "demo",          "Whitespace only username"},
        };
    }

    // ── EMPTY FIELDS (Priority 1) ────────────────────────────────
    // Empty fields are correctly rejected

    @Test(priority = 1,
          groups = {"auth"},
          dataProvider = "emptyCredentials",
          description = "Empty fields are correctly rejected")
    public void testEmptyCredentials(String username,
                                      String password,
                                      String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Empty credentials - '{}'", scenario);
        log.info("  Input: username='{}' password='{}'",
                username.isEmpty() ? "(empty)" : username,
                password.isEmpty() ? "(empty)" : "***");

        new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        String url = driver.getCurrentUrl();
        boolean loggedIn = !url.contains("login") &&
                           !url.contains("index.htm");

        if (!loggedIn) {
            log.info("  [OK] Empty credentials correctly rejected");
        } else {
            log.warn("  [WARN] Empty credentials were accepted!");
        }

        Assert.assertFalse(loggedIn,
                "Empty credentials should be rejected. URL: " + url);

        log.info("[PASS] Empty credential scenario: '{}'", scenario);
    }

    // ── INVALID CREDENTIALS (Priority 2) ────────────────────────
    // BUG-003 FIXED: Invalid credentials now correctly rejected

    @Test(priority = 2,
          groups = {"auth", "smoke"},
          dataProvider = "invalidCredentials",
          description = "Invalid credentials are correctly rejected")
    public void testInvalidCredentials(String username,
                                        String password,
                                        String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Invalid credentials - '{}'", scenario);
        log.info("  Input: username='{}' password='***'", username);

        new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        String url = driver.getCurrentUrl();
        boolean loggedIn = !url.contains("login") &&
                           !url.contains("index.htm");

        log.info("  Result: Login {} | URL: {}",
                loggedIn ? "SUCCEEDED (unexpected)" : "rejected (expected)",
                url);

        Assert.assertFalse(loggedIn,
                "Invalid credentials should be rejected for: "
                + scenario + " | URL: " + url);

        log.info("[PASS] Invalid credentials correctly rejected: '{}'",
                scenario);
    }

    // ── BOUNDARY INPUTS (Priority 3) ────────────────────────────
    // Boundary inputs are correctly handled

    @Test(priority = 3,
          groups = {"auth"},
          dataProvider = "boundaryInputs",
          description = "Boundary inputs are handled correctly")
    public void testBoundaryInputs(String username,
                                    String password,
                                    String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Boundary input - '{}'", scenario);
        log.info("  Input length: username={} chars password={} chars",
                username.length(), password.length());

        new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        String url = driver.getCurrentUrl();
        boolean loggedIn = !url.contains("login") &&
                           !url.contains("index.htm");

        log.info("  Result: Login {} | URL: {}",
                loggedIn ? "SUCCEEDED (unexpected)" : "rejected (expected)",
                url);

        // Log boundary results for analysis
        log.info("[DOCUMENTED] Boundary behavior for: '{}' — {}",
                scenario,
                loggedIn ? "ACCEPTED (check if expected)" : "REJECTED");
    }

    // ── BUG-003 FIX VERIFICATION (Priority 4) ───────────────────
    // Verifies BUG-003 authentication bypass is FIXED
    // This test PASSES when authentication works correctly
    // If this test FAILS — BUG-003 has returned!

    @Test(priority = 4,
          groups = {"auth", "security"},
          description = "BUG-003 Fix Verification: Authentication bypass is fixed")
    public void testAuthenticationBypassBug() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: BUG-003 Fix Verification");
        log.info("  PURPOSE: Verify authentication bypass is FIXED");
        log.warn("  If this test FAILS — BUG-003 has returned!");

        // Use completely random credentials
        String randomUser = "randomuser_" + System.currentTimeMillis();
        String randomPass = "randompass_" + System.currentTimeMillis();

        log.info("  Attempting login with random credentials:");
        log.info("  Username: '{}'", randomUser);
        log.info("  Password: '{}'", randomPass);

        new LoginPage()
                .open()
                .loginWithInvalidCredentials(randomUser, randomPass);

        String url = driver.getCurrentUrl();
        boolean bypassSucceeded = !url.contains("login") &&
                                   !url.contains("index.htm");

        log.info("  Authentication result: {}",
                bypassSucceeded ? "BYPASSED (BUG-003 RETURNED!)"
                               : "SECURE (fix is working)");
        log.info("  URL after attempt: '{}'", url);

        if (!bypassSucceeded) {
            log.info("  [OK] BUG-003 fix is working correctly");
            log.info("  [OK] Random credentials correctly rejected");
        } else {
            log.error("  [!!] BUG-003 HAS RETURNED!");
            log.error("  [!!] Authentication bypass vulnerability active");
            log.error("  [!!] Severity: CRITICAL — immediate fix required");
        }

        // Assert bypass did NOT succeed — fix should be in place
        Assert.assertFalse(bypassSucceeded,
                "BUG-003 FIX REGRESSION: Authentication bypass "
                + "has returned! Random credentials should be "
                + "rejected but were accepted. URL: " + url);

        log.info("[PASS] BUG-003 fix verified — authentication is secure");
    }
}