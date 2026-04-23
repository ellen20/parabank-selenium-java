package com.parabank.ui;

import com.parabank.base.BaseTest;
import com.parabank.pages.LoginPage;
import com.parabank.utils.RetryAnalyzer;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * LoginUITest - UI verification for ParaBank login page.
 *
 * Covers:
 * - Page loads successfully
 * - Page title is correct
 * - Page URL is correct
 * - All form elements are visible
 * - Password field masks input
 * - Register link navigates correctly
 *
 * Total: 6 test methods
 */
public class LoginUITest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void verifyEnvironment() {
        log.info("==============================================");
        log.info("         LOGIN UI TEST SUITE                 ");
        log.info("==============================================");
        log.info(">>> Verifying ParaBank is accessible...");

        driver.get(config.getBaseUrl());

        Assert.assertTrue(
                driver.getTitle().contains("ParaBank"),
                "ParaBank should be accessible. URL: "
                + driver.getCurrentUrl());

        log.info("[OK] ParaBank accessible - URL: {}",
                driver.getCurrentUrl());
    }

    @Test(priority = 1,
          groups = {"smoke", "ui"},
          retryAnalyzer = RetryAnalyzer.class,
          description = "Login page loads successfully")
    public void testLoginPageLoads() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-1: Login page loads successfully");

        LoginPage loginPage = new LoginPage().open();

        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Login page should load. URL: "
                + driver.getCurrentUrl());

        log.info("[PASS] Login page loaded - URL: {}",
                driver.getCurrentUrl());
    }

    @Test(priority = 2,
          groups = {"ui"},
          dependsOnMethods = {"testLoginPageLoads"},
          description = "Login page title is correct")
    public void testLoginPageTitle() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-2: Login page title is correct");

        new LoginPage().open();
        String title = driver.getTitle();

        Assert.assertTrue(title.contains("ParaBank"),
                "Expected 'ParaBank' in title but got: " + title);

        log.info("[PASS] Page title correct - '{}'", title);
    }

    @Test(priority = 3,
          groups = {"ui"},
          dependsOnMethods = {"testLoginPageLoads"},
          description = "Login page URL is correct")
    public void testLoginPageUrl() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-3: Login page URL is correct");

        new LoginPage().open();
        String url = driver.getCurrentUrl();

        Assert.assertTrue(url.contains("parabank.parasoft.com"),
                "Expected parabank.parasoft.com in URL but got: "
                + url);

        log.info("[PASS] Page URL correct - '{}'", url);
    }

    @Test(priority = 4,
          groups = {"ui"},
          dependsOnMethods = {"testLoginPageLoads"},
          description = "All login form elements are visible")
    public void testLoginFormElementsExist() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-4: All login form elements visible");

        new LoginPage().open();
        SoftAssert softAssert = new SoftAssert();

        // Username field
        boolean usernameVisible = driver
                .findElement(By.name("username")).isDisplayed();
        softAssert.assertTrue(usernameVisible,
                "Username field should be visible");
        log.info("  {} Username field: {}",
                usernameVisible ? "[OK]" : "[FAIL]",
                usernameVisible ? "VISIBLE" : "NOT VISIBLE");

        // Password field
        boolean passwordVisible = driver
                .findElement(By.name("password")).isDisplayed();
        softAssert.assertTrue(passwordVisible,
                "Password field should be visible");
        log.info("  {} Password field: {}",
                passwordVisible ? "[OK]" : "[FAIL]",
                passwordVisible ? "VISIBLE" : "NOT VISIBLE");

        // Login button
        boolean loginBtnVisible = driver
                .findElement(By.cssSelector(
                        "input[value='Log In']")).isDisplayed();
        softAssert.assertTrue(loginBtnVisible,
                "Login button should be visible");
        log.info("  {} Login button: {}",
                loginBtnVisible ? "[OK]" : "[FAIL]",
                loginBtnVisible ? "VISIBLE" : "NOT VISIBLE");

        // Register link
        boolean registerVisible = driver
                .findElement(By.linkText("Register")).isDisplayed();
        softAssert.assertTrue(registerVisible,
                "Register link should be visible");
        log.info("  {} Register link: {}",
                registerVisible ? "[OK]" : "[FAIL]",
                registerVisible ? "VISIBLE" : "NOT VISIBLE");

        // Forgot login link
        boolean forgotVisible = driver
                .findElement(
                        By.linkText("Forgot login info?"))
                .isDisplayed();
        softAssert.assertTrue(forgotVisible,
                "Forgot login link should be visible");
        log.info("  {} Forgot login link: {}",
                forgotVisible ? "[OK]" : "[FAIL]",
                forgotVisible ? "VISIBLE" : "NOT VISIBLE");

        softAssert.assertAll();
        log.info("[PASS] All form elements are visible");
    }

    @Test(priority = 5,
          groups = {"ui", "security"},
          dependsOnMethods = {"testLoginPageLoads"},
          description = "Password field masks input for security")
    public void testPasswordFieldMasked() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-5: Password field masks input");

        new LoginPage().open();

        String inputType = driver
                .findElement(By.name("password"))
                .getAttribute("type");

        log.info("  Password field type: '{}'", inputType);

        Assert.assertEquals(inputType, "password",
                "Password field should mask input but got type: "
                + inputType);

        log.info("[PASS] Password field correctly masked");
    }

    @Test(priority = 6,
          groups = {"ui"},
          dependsOnMethods = {"testLoginPageLoads"},
          description = "Register link navigates to registration page")
    public void testRegisterLinkNavigates() {
        log.info("----------------------------------------------");
        log.info(">>> TEST-6: Register link navigates correctly");

        new LoginPage().open();
        driver.findElement(By.linkText("Register")).click();

        String url = driver.getCurrentUrl();

        Assert.assertTrue(url.contains("register"),
                "Register link should go to registration page. URL: "
                + url);

        log.info("[PASS] Register link navigated to - '{}'", url);
    }
}
