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
 * Covers:
 * - SQL injection attempts (username and password fields)
 * - XSS attack attempts
 * - Path traversal attempts
 * - Back button after logout session security
 * - Forgot login link navigation
 *
 * Total: 3 test methods covering 8+ scenarios
 */
public class LoginSecurityTest extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void verifyEnvironment() {
        log.info("==============================================");
        log.info("       LOGIN SECURITY TEST SUITE             ");
        log.info("==============================================");
        log.info(">>> Verifying ParaBank is accessible...");

        driver.get(config.getBaseUrl());

        Assert.assertTrue(
                driver.getTitle().contains("ParaBank"),
                "ParaBank should be accessible. URL: "
                + driver.getCurrentUrl());

        log.info("[OK] ParaBank accessible");
    }

    // ── DATA PROVIDERS ───────────────────────────────────────────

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
    // Data-driven - 6 attack vector scenarios

    @Test(priority = 1,
          groups = {"auth", "security"},
          dataProvider = "securityInputs",
          description = "Attack vectors in login fields are rejected")
    public void testSecurityInputs(String username,
                                    String password,
                                    String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Security attack");
        log.info("  Scenario: '{}'", scenario);

        LoginPage loginPage = new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Security attack should be rejected: " + scenario);

        log.info("[PASS] Attack rejected - system is secure");
    }

    // ── SESSION SECURITY (Priority 2) ────────────────────────────

    @Test(priority = 2,
          groups = {"auth", "security"},
          description = "Back button after logout does not restore session")
    public void testBackButtonAfterLogout() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Back button after logout security check");
        log.info("  Verifying session is fully invalidated on logout");

        new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword())
                .logout();

        log.info("  Logged out - pressing browser back button...");
        driver.navigate().back();

        String url = driver.getCurrentUrl();
        log.info("  URL after back button: '{}'", url);

        Assert.assertFalse(
                url.contains("overview"),
                "Back button should not restore session. URL: " + url);

        log.info("[PASS] Session correctly invalidated after logout");
    }

    // ── NAVIGATION SECURITY (Priority 3) ────────────────────────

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
