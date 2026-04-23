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
 * Covers:
 * - Invalid credentials (wrong user/pass, empty fields)
 * - Boundary inputs (long input, spaces, case sensitivity)
 *
 * Uses @DataProvider for data-driven testing:
 * - 1 method covers 6 invalid credential scenarios
 * - 1 method covers 6 boundary input scenarios
 *
 * Total: 2 test methods covering 12 scenarios
 */
public class LoginNegativeTest extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void verifyEnvironment() {
        log.info("==============================================");
        log.info("       LOGIN NEGATIVE TEST SUITE             ");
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

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsData() {
        return new Object[][] {
            {"wrongUser", "wrongPass",         "Invalid username and password"},
            {"",          "demo",              "Empty username"},
            {"john",      "",                  "Empty password"},
            {"",          "",                  "Both fields empty"},
            {"wrong",     "demo",              "Wrong username valid password"},
            {"john",      "wrong",             "Valid username wrong password"},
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

    // ── NEGATIVE TESTS (Priority 1) ─────────────────────────────
    // Data-driven - 6 invalid credential scenarios

    @Test(priority = 1,
          groups = {"smoke", "auth"},
          dataProvider = "invalidCredentials",
          description = "Invalid credentials are rejected")
    public void testInvalidCredentials(String username,
                                        String password,
                                        String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Invalid credentials");
        log.info("  Scenario: '{}'", scenario);
        log.info("  Input: username='{}' password='{}'",
                username.isEmpty() ? "(empty)" : username,
                password.isEmpty() ? "(empty)" : "***");

        LoginPage loginPage = new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error should display for: " + scenario);

        log.info("[PASS] Login correctly rejected - error displayed");
    }

    // ── BOUNDARY TESTS (Priority 2) ─────────────────────────────
    // Data-driven - 6 boundary input scenarios

    @Test(priority = 2,
          groups = {"auth"},
          dataProvider = "boundaryInputs",
          description = "Boundary inputs are handled gracefully")
    public void testBoundaryInputs(String username,
                                    String password,
                                    String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Boundary input");
        log.info("  Scenario: '{}'", scenario);
        log.info("  Input length: username={} chars password={} chars",
                username.length(), password.length());

        LoginPage loginPage = new LoginPage()
                .open()
                .loginWithInvalidCredentials(username, password);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error should display for boundary: " + scenario);

        log.info("[PASS] Boundary input correctly rejected");
    }
}
