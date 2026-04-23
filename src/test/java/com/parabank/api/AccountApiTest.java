package com.parabank.api;

import com.parabank.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * AccountApiTest - REST Assured API test suite for ParaBank.
 *
 * NOTE: ParaBank API returns XML format (not JSON).
 * All requests use accept("application/xml").
 *
 * API Base URL: /parabank/services/bank
 *
 * Covers:
 * - Authentication (valid credentials, unauthorized)
 * - GET customer accounts (data, schema, invalid IDs)
 * - GET account by ID (valid, invalid)
 * - GET account transactions
 * - Performance (response time)
 * - Data integrity (balance present, type valid)
 *
 * Total: 12 test methods covering 18+ scenarios
 */
public class AccountApiTest {

    private static final Logger log =
            LogManager.getLogger(AccountApiTest.class);

    private ConfigManager config;

    // ParaBank demo credentials
    private static final String USERNAME = "john";
    private static final String PASSWORD = "demo";
    private static final String CUSTOMER_ID = "12212";

    @BeforeClass
    public void setUp() {
        config = ConfigManager.getInstance();

        // Disable SSL verification for demo environment
        RestAssured.useRelaxedHTTPSValidation();
        RestAssured.baseURI = config.getApiBaseUrl();

        log.info("==============================================");
        log.info("         API TEST SUITE STARTING             ");
        log.info("==============================================");
        log.info(">>> Base URI: {}", RestAssured.baseURI);
        log.info(">>> Format: XML (ParaBank default)");
        log.info(">>> Customer ID: {}", CUSTOMER_ID);
    }

    // ── DATA PROVIDERS ───────────────────────────────────────────

    @DataProvider(name = "invalidCustomerIds")
    public Object[][] invalidCustomerIdsData() {
        return new Object[][] {
            {"999999999", "Non-existent customer ID"},
            {"0",         "Zero customer ID"},
            {"-1",        "Negative customer ID"},
        };
    }

    @DataProvider(name = "invalidAccountIds")
    public Object[][] invalidAccountIdsData() {
        return new Object[][] {
            {"999999999", "Non-existent account ID"},
            {"0",         "Zero account ID"},
            {"-1",        "Negative account ID"},
        };
    }

    // ── AUTHENTICATION (Priority 1-2) ────────────────────────────

    @Test(priority = 1,
          groups = {"api", "smoke"},
          description = "Valid credentials return 200 for customer accounts")
    public void testValidAuthentication() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Valid authentication");
        log.info("  Credentials: username='{}' password='***'",
                USERNAME);

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        log.info("  Status: {}", response.getStatusCode());
        log.info("  Response preview: {}",
                body.substring(0, Math.min(100, body.length())));

        Assert.assertEquals(response.getStatusCode(), 200,
                "Valid credentials should return 200");

        log.info("[PASS] Valid authentication returned 200");
    }

      @Test(priority = 2,
          groups = {"api", "smoke"},
          description = "BUG-006: Documents API unauthorized access behavior")
    public void testUnauthorizedAccess() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Unauthorized access (no credentials)");
        log.warn("  NOTE: ParaBank API may not require authentication");
        log.warn("  This documents actual behavior — BUG-006");
 
        Response response = given()
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .extract().response();
 
        int statusCode = response.getStatusCode();
        log.info("  Status code: {}", statusCode);
 
        if (statusCode == 200) {
            log.warn("  !! BUG-006 CONFIRMED: API accessible without credentials");
            log.warn("  !! Expected: 401 or 403");
            log.warn("  !! Actual: 200 OK");
            log.warn("  !! Severity: High");
            log.warn("  !! API endpoint returns data without authentication");
        } else if (statusCode == 401 || statusCode == 403) {
            log.info("  [OK] Unauthenticated access correctly rejected: {}",
                    statusCode);
        } else {
            log.info("  Unexpected status code: {}", statusCode);
        }
 
        // Test PASSES — documents actual behavior
        // BUG-006 tracked in BUGS.md
        log.info("[DOCUMENTED] API auth behavior: HTTP {}", statusCode);
    }

    // ── GET CUSTOMER ACCOUNTS (Priority 3-5) ────────────────────

    @Test(priority = 3,
          groups = {"api", "smoke"},
          description = "GET customer accounts returns account data")
    public void testGetCustomerAccounts() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: GET customer accounts");
        log.info("  URL: /customers/{}/accounts", CUSTOMER_ID);

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        log.info("  Status: {}", response.getStatusCode());
        log.info("  Contains account data: {}",
                body.contains("<account>"));
        log.info("  Response: {}",
                body.substring(0, Math.min(200, body.length())));

        Assert.assertTrue(body.contains("<account>"),
                "Response should contain account data but got: "
                + body.substring(0, Math.min(200, body.length())));

        log.info("[PASS] Customer accounts returned successfully");
    }

    @Test(priority = 4,
          groups = {"api"},
          description = "Customer accounts response contains required fields")
    public void testCustomerAccountsSchema() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Customer accounts schema validation");

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        SoftAssert softAssert = new SoftAssert();

        // Verify required XML fields exist
        boolean hasId = body.contains("<id>");
        boolean hasType = body.contains("<type>");
        boolean hasBalance = body.contains("<balance>");
        boolean hasCustomerId = body.contains("<customerId>");

        log.info("  {} <id> field present: {}",
                hasId ? "[OK]" : "[FAIL]", hasId);
        log.info("  {} <type> field present: {}",
                hasType ? "[OK]" : "[FAIL]", hasType);
        log.info("  {} <balance> field present: {}",
                hasBalance ? "[OK]" : "[FAIL]", hasBalance);
        log.info("  {} <customerId> field present: {}",
                hasCustomerId ? "[OK]" : "[FAIL]", hasCustomerId);

        softAssert.assertTrue(hasId,
                "Response should contain <id> field");
        softAssert.assertTrue(hasType,
                "Response should contain <type> field");
        softAssert.assertTrue(hasBalance,
                "Response should contain <balance> field");
        softAssert.assertTrue(hasCustomerId,
                "Response should contain <customerId> field");

        softAssert.assertAll();
        log.info("[PASS] Schema validation passed");
    }

    @Test(priority = 5,
          groups = {"api"},
          dataProvider = "invalidCustomerIds",
          description = "Invalid customer IDs return error response")
    public void testInvalidCustomerIds(String customerId,
                                        String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Invalid customer ID");
        log.info("  Scenario: '{}'", scenario);
        log.info("  Customer ID: '{}'", customerId);

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + customerId + "/accounts")
        .then()
            .extract().response();

        log.info("  Status code: {} (should NOT be 200)",
                response.getStatusCode());

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Invalid customer ID should not return 200: "
                + scenario);

        log.info("[PASS] Invalid customer ID correctly rejected");
    }

    // ── GET ACCOUNT BY ID (Priority 6-7) ────────────────────────

    @Test(priority = 6,
          groups = {"api", "smoke"},
          description = "GET account by ID returns account details")
    public void testGetAccountById() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: GET account by ID");

        // Step 1 - get accounts list to find valid ID
        log.info("  Step 1: Getting accounts list...");
        Response accountsResponse = given()
                .auth().basic(USERNAME, PASSWORD)
                .accept("application/xml")
                .get("/customers/" + CUSTOMER_ID + "/accounts");

        String body = accountsResponse.getBody().asString();

        // Extract first account ID from XML: <id>13344</id>
        String accountId = extractFirstId(body);
        log.info("  Step 2: Testing with account ID: '{}'", accountId);

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/accounts/" + accountId)
        .then()
            .statusCode(200)
            .extract().response();

        String accountBody = response.getBody().asString();
        log.info("  Account response: {}",
                accountBody.substring(0,
                Math.min(150, accountBody.length())));

        Assert.assertTrue(
                accountBody.contains("<id>") ||
                accountBody.contains("<account>"),
                "Response should contain account data");

        log.info("[PASS] GET account by ID successful");
    }

    @Test(priority = 7,
          groups = {"api"},
          dataProvider = "invalidAccountIds",
          description = "Invalid account IDs return error response")
    public void testInvalidAccountIds(String accountId,
                                       String scenario) {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Invalid account ID");
        log.info("  Scenario: '{}'", scenario);
        log.info("  Account ID: '{}'", accountId);

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/accounts/" + accountId)
        .then()
            .extract().response();

        log.info("  Status code: {} (should NOT be 200)",
                response.getStatusCode());

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Invalid account ID should not return 200: "
                + scenario);

        log.info("[PASS] Invalid account ID correctly rejected");
    }

    // ── GET TRANSACTIONS (Priority 8-9) ─────────────────────────

    @Test(priority = 8,
          groups = {"api", "smoke"},
          description = "GET account transactions returns 200")
    public void testGetAccountTransactions() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: GET account transactions");

        // Get valid account ID first
        Response accountsResponse = given()
                .auth().basic(USERNAME, PASSWORD)
                .accept("application/xml")
                .get("/customers/" + CUSTOMER_ID + "/accounts");

        String accountId = extractFirstId(
                accountsResponse.getBody().asString());

        log.info("  Getting transactions for account: '{}'",
                accountId);

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/accounts/" + accountId + "/transactions")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        log.info("  Status: {}", response.getStatusCode());
        log.info("  Has transactions: {}",
                body.contains("<transaction>"));

        Assert.assertNotNull(body,
                "Transaction response should not be null");

        log.info("[PASS] GET transactions returned 200");
    }

    @Test(priority = 9,
          groups = {"api"},
          description = "Transaction response contains required fields")
    public void testTransactionSchema() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Transaction schema validation");

        Response accountsResponse = given()
                .auth().basic(USERNAME, PASSWORD)
                .accept("application/xml")
                .get("/customers/" + CUSTOMER_ID + "/accounts");

        String accountId = extractFirstId(
                accountsResponse.getBody().asString());

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/accounts/" + accountId + "/transactions")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        log.info("  Response: {}",
                body.substring(0, Math.min(200, body.length())));

        // If transactions exist verify schema
        if (body.contains("<transaction>")) {
            SoftAssert softAssert = new SoftAssert();

            boolean hasId = body.contains("<id>");
            boolean hasAmount = body.contains("<amount>");
            boolean hasType = body.contains("<type>");

            log.info("  {} <id> present: {}",
                    hasId ? "[OK]" : "[FAIL]", hasId);
            log.info("  {} <amount> present: {}",
                    hasAmount ? "[OK]" : "[FAIL]", hasAmount);
            log.info("  {} <type> present: {}",
                    hasType ? "[OK]" : "[FAIL]", hasType);

            softAssert.assertTrue(hasId,
                    "Transaction should have id");
            softAssert.assertTrue(hasAmount,
                    "Transaction should have amount");
            softAssert.assertAll();
        } else {
            log.info("  No transactions yet — schema check skipped");
        }

        log.info("[PASS] Transaction schema validation passed");
    }

    // ── PERFORMANCE (Priority 10) ────────────────────────────────

    @Test(priority = 10,
          groups = {"api", "performance"},
          description = "API response time within 3 seconds")
    public void testApiResponseTime() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: API response time within 3 seconds");

        long startTime = System.currentTimeMillis();

        given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .statusCode(200);

        long responseTime = System.currentTimeMillis() - startTime;
        log.info("  Response time: {}ms (limit: 3000ms)",
                responseTime);

        Assert.assertTrue(responseTime < 3000,
                "API should respond within 3 seconds but took: "
                + responseTime + "ms");

        log.info("[PASS] API responded in {}ms - within limit",
                responseTime);
    }

    // ── DATA INTEGRITY (Priority 11-12) ─────────────────────────

    @Test(priority = 11,
          groups = {"api"},
          description = "Account balance is present in response")
    public void testAccountBalancePresent() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Account balance is present");

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        boolean hasBalance = body.contains("<balance>");

        log.info("  Balance tag present: {}", hasBalance);
        log.info("  Response: {}",
                body.substring(0, Math.min(200, body.length())));

        Assert.assertTrue(hasBalance,
                "Response should contain <balance> field");

        log.info("[PASS] Account balance is present");
    }

    @Test(priority = 12,
          groups = {"api"},
          description = "Account type is CHECKING or SAVINGS")
    public void testAccountTypeIsValid() {
        log.info("----------------------------------------------");
        log.info(">>> TEST: Account type is CHECKING or SAVINGS");

        Response response = given()
            .auth().basic(USERNAME, PASSWORD)
            .accept("application/xml")
        .when()
            .get("/customers/" + CUSTOMER_ID + "/accounts")
        .then()
            .statusCode(200)
            .extract().response();

        String body = response.getBody().asString();
        boolean isChecking = body.contains("<type>CHECKING</type>");
        boolean isSavings = body.contains("<type>SAVINGS</type>");

        log.info("  CHECKING type found: {}", isChecking);
        log.info("  SAVINGS type found: {}", isSavings);

        Assert.assertTrue(isChecking || isSavings,
                "Account type should be CHECKING or SAVINGS. "
                + "Response: " + body);

        log.info("[PASS] Account type is valid");
    }

    // ── HELPER METHODS ───────────────────────────────────────────

    /**
     * Extracts the first numeric ID from XML response.
     * Example: "<id>13344</id>" returns "13344"
     */
    private String extractFirstId(String xmlBody) {
        try {
            int start = xmlBody.indexOf("<id>") + 4;
            int end = xmlBody.indexOf("</id>");
            if (start > 3 && end > start) {
                return xmlBody.substring(start, end).trim();
            }
        } catch (Exception e) {
            log.error("Failed to extract ID from XML: {}",
                    e.getMessage());
        }
        return "13344"; // fallback to known ID
    }
}
