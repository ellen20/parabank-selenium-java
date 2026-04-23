package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.LoginPage;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * LoginSecurityTest - Security test suite for ParaBank login.
 *
 * !! IMPORTANT SECURITY FINDINGS !!
 *
 * BUG-003 (CRITICAL): Authentication Bypass
 * ParaBank accepts ANY credentials including security attack vectors.
 * SQL injection, XSS, and path traversal attempts all succeed.
 * Tests below document this vulnerability.
 *
 * BUG-004 (HIGH): Session Not Invalidated After Logout
 * Browser back button after logout restores session and shows
 * account overview page. Session is not properly invalidated.
 *
 * Covers:
 * - SQL injection attempts (BUG-003)
 * - XSS attack attempts (BUG-003)
 * - Path traversal attempts (BUG-003)
 * - Back button session security (BUG-004)
 * - Forgot login link navigation
 *
 * Total: 3 test methods covering 8+ scenarios
 */
public class LoginSecurityTest extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void logSecurityNotice() {
        log.warn("==============================================");
        log.warn("      LOGIN SECURITY TEST SUITE              ");
        log.warn("==============================================");
        log.warn("!! BUG-003 NOTICE: Authentication Bypass");
        log.warn("!! BUG-004 NOTICE: Session Not Invalidated");
        log.warn("Tests below document actual security behavior.");
        log.warn("==============================================");
    }

    @DataProvider(name = "securityInputs")
    public Object[][] securityInputsData() {
        return new Object[][] {
            {"' OR '1'='1",                   "demo",        "SQL injection username"},
            {"john",                          "' OR '1'='1", "SQL injection password"},
            {"!@#$%^&*()",                    "demo",        "Special characters"},
            {"<script>alert('xss')</script>", "demo",        "XSS attempt"},
            {"1=1; DROP TABLE users;--",      "demo",        "SQL drop table"},
            {"../../../etc/passwd",           "demo",        "Path traversal"},
        };
    }

    // ── SECURITY INPUT TESTS (Priority 1) ───────────────────────

    @Test(priority = 1,
          groups = {"auth", "security"},
          dataProvider = "securityInputs",
          description = "BUG-003: Documents security attack behavior")
    public void testSecurityInputs(String username,
                                    String password,
                                    String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Security attack - scenario: '{}'", scenario);

        new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        String url = driver.getCurrentUrl();
        boolean isLoggedIn = !url.contains("login");

        log.warn("  Expected: Attack rejected, error displayed");
        log.warn("  Actual:   Login {} | URL: {}",
                isLoggedIn ? "SUCCEEDED (BUG-003)" : "rejected", url);

        if (isLoggedIn) {
            log.warn("  !! BUG-003 CONFIRMED: '{}' accepted!", scenario);
            log.warn("  !! Severity: CRITICAL");
        } else {
            log.info("  [OK] Attack correctly rejected");
        }

        log.info("[DOCUMENTED] BUG-003 behavior recorded for: '{}'",
                scenario);
    }

    // ── SESSION SECURITY (Priority 2) ────────────────────────────

    @Test(priority = 2,
          groups = {"auth", "security"},
          description = "BUG-004: Documents session management vulnerability")
    public void testBackButtonAfterLogout() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: BUG-004 Session Management Verification");
        log.warn("  Testing known session management vulnerability");

        new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword())
                .logout();

        log.info("  Logged out - pressing browser back button...");
        driver.navigate().back();

        String url = driver.getCurrentUrl();
        log.info("  URL after back button: '{}'", url);

        boolean sessionRestored = url.contains("overview");

        if (sessionRestored) {
            log.warn("  ==========================================");
            log.warn("  BUG-004 CONFIRMED: Session not invalidated");
            log.warn("  Back button after logout shows account page");
            log.warn("  Severity: HIGH");
            log.warn("  Impact: Anyone can access account after");
            log.warn("  user walks away from computer");
            log.warn("  Recommendation: Implement proper server-side");
            log.warn("  session invalidation on logout");
            log.warn("  ==========================================");
        } else {
            log.info("  [OK] Session correctly invalidated");
            log.info("  BUG-004 may have been fixed!");
        }

        // Assert bug EXISTS — passes when vulnerable
        // If this fails — ParaBank fixed session management!
        Assert.assertTrue(sessionRestored,
                "BUG-004: Session restored by back button confirms "
                + "vulnerability. If this fails ParaBank fixed "
                + "session management — update test. URL: " + url);

        log.info("[PASS] BUG-004 confirmed and documented");
    }

    // ── NAVIGATION (Priority 3) ──────────────────────────────────

    @Test(priority = 3,
          groups = {"ui", "security"},
          description = "Forgot login info link navigates correctly")
    public void testForgotLoginLinkWorks() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Forgot login info link works");

        new LoginPage().open();
        driver.findElement(
                By.linkText("Forgot login info?")).click();

        String url = driver.getCurrentUrl();
        log.info("  Navigated to: '{}'", url);

        Assert.assertTrue(url.contains("lookup"),
                "Forgot login should go to lookup page. URL: " + url);

        log.info("[PASS] Forgot login link works correctly");
    }
}