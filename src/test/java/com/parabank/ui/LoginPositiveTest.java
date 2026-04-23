package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * LoginPositiveTest - Positive test suite for ParaBank login.
 *
 * Covers:
 * - Valid login succeeds
 * - Logout redirects to login page
 * - Re-login after logout works
 *
 * Total: 3 test methods
 */
public class LoginPositiveTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void verifyEnvironment() {
        log.info("==============================================");
        log.info("       LOGIN POSITIVE TEST SUITE             ");
        log.info("==============================================");
        log.info(">>> Verifying ParaBank is accessible...");

        driver.get(config.getBaseUrl());

        Assert.assertTrue(
                driver.getTitle().contains("ParaBank"),
                "ParaBank should be accessible. URL: "
                + driver.getCurrentUrl());

        log.info("[OK] ParaBank accessible");
    }

    @Test(priority = 1,
          groups = {"smoke", "auth"},
          retryAnalyzer = RetryAnalyzer.class,
          description = "Valid user can log in successfully")
    public void testValidLogin() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-1: Valid login");
        log.info("  Credentials: username='{}' password='***'",
                config.getDefaultUsername());

        AccountOverviewPage dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        Assert.assertTrue(dashboard.isLoggedIn(),
                "Expected Accounts Overview but got: "
                + driver.getCurrentUrl());

        log.info("[PASS] Login successful - URL: {}",
                driver.getCurrentUrl());
    }

    @Test(priority = 2,
          groups = {"smoke", "auth"},
          dependsOnMethods = {"testValidLogin"},
          description = "Logged in user can log out successfully")
    public void testLogout() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-2: User can log out");

        LoginPage loginPage = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword())
                .logout();

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Expected login page after logout but got: "
                + driver.getCurrentUrl());

        log.info("[PASS] Logout successful - redirected to: {}",
                driver.getCurrentUrl());
    }

    @Test(priority = 3,
          groups = {"auth"},
          dependsOnMethods = {"testLogout"},
          description = "User can log in again after logging out")
    public void testLoginAfterLogout() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-3: User can re-login after logout");

        AccountOverviewPage dashboard = new LoginPage()
                .open()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword())
                .logout()
                .loginAs(config.getDefaultUsername(),
                         config.getDefaultPassword());

        Assert.assertTrue(dashboard.isLoggedIn(),
                "Expected dashboard after re-login but got: "
                + driver.getCurrentUrl());

        log.info("[PASS] Re-login successful");
    }
}
