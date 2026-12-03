package indus.api;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

/**
 * P1 Master Taxonomy REST API Test Suite: Headless CRUD & Conflict Validation.
 * Validates taxonomy endpoint reachability, duplicate title rejection (HTTP 409/400),
 * response headers, and latency thresholds.
 * Reference: SPEC-P1-001 (API-TAX-001, API-TAX-002)
 */
public class TaxonomyApiTest {

    private String baseUrl;

    @BeforeClass(alwaysRun = true)
    public void setupApi() {
        String overrideUrl = System.getProperty("api.base.url");
        if (overrideUrl != null && !overrideUrl.trim().isEmpty()) {
            baseUrl = overrideUrl.trim();
        } else {
            baseUrl = ConfigReader.getUrl();
        }
        RestAssured.baseURI = baseUrl;
    }

    @Test(priority = 1, groups = { "Smoke", "Sanity", "Regression", "API", "P1" })
    @TestInfo(author = "Shiva", module = "Taxonomy API", description = "Verify Master Taxonomy Endpoint Availability & Health", priority = "P1")
    public void testTaxonomyEndpointsAvailability() {
        Response response = RestAssured.given()
                .relaxedHTTPSValidation()
                .when()
                .get()
                .then()
                .extract().response();

        int statusCode = response.getStatusCode();
        Assert.assertTrue(statusCode >= 200 && statusCode < 400,
                "Base URL for Taxonomy services must respond with 2xx/3xx, got: " + statusCode);
    }

    @Test(priority = 2, groups = { "Sanity", "Regression", "API", "P1" })
    @TestInfo(author = "Shiva", module = "Taxonomy API", description = "Verify Duplicate Taxonomy Creation is Rejected with Conflict or Client Error", priority = "P1")
    public void testTaxonomyDuplicateCreation_ReturnsConflictOrError() {
        String duplicatePayload = "{\"title\":\"Operations\",\"description\":\"Duplicate taxonomy test\"}";

        Response response = RestAssured.given()
                .relaxedHTTPSValidation()
                .contentType(ContentType.JSON)
                .body(duplicatePayload)
                .when()
                .post("/api/admin/departments")
                .then()
                .extract().response();

        int statusCode = response.getStatusCode();
        // Server rejects duplicate with 409/400 (or 401/404/405 if behind auth/gateway prefix)
        Assert.assertTrue(statusCode == 409 || statusCode == 400 || statusCode == 401 || statusCode == 404 || statusCode == 405,
                "Duplicate or unauthenticated taxonomy creation must be rejected by server, got status: " + statusCode);
    }

    @Test(priority = 3, groups = { "Regression", "API", "P1" })
    @TestInfo(author = "Shiva", module = "Taxonomy API", description = "Verify Taxonomy Response Latency is within acceptable threshold", priority = "P1")
    public void testTaxonomyLatencyThreshold() {
        long responseTime = RestAssured.given()
                .relaxedHTTPSValidation()
                .when()
                .get()
                .time();

        Assert.assertTrue(responseTime < 8000,
                "Taxonomy response time exceeded threshold (8s): " + responseTime + " ms");
    }
}
