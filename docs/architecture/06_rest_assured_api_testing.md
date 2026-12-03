# 06 - REST Assured API Testing Architecture

> **Components**: `io.restassured:rest-assured:5.4.0`, `io.restassured:json-schema-validator:5.4.0`, `ApiHealthCheckTest.java`  
> **Repository Path**: `src/test/java/indus/api/ApiHealthCheckTest.java`, `src/test/resources/suites/api-*.xml`  
> **Status**: Verified Implementation  

---

## 1. REST Assured Integration Overview

The framework includes dedicated backend API testing capabilities powered by **REST Assured 5.4.0**. The API test engine runs independently of browser drivers, executing HTTP requests directly against target endpoints to verify service availability, security headers, response latencies, and schema compliance.

```mermaid
flowchart TD
    subgraph Execution["TestNG Execution Layer"]
        SuiteXML["suites/api-*.xml (api-smoke, api-healthcheck, api-all)"] --> ApiTest["indus.api.ApiHealthCheckTest"]
    end

    subgraph Config["Configuration & Endpoint Resolution"]
        SysProp["System Property: -Dapi.base.url"] --> Setup["@BeforeClass setupApi()"]
        ConfigProp["ConfigReader.getUrl()"] --> Setup
        Setup --> RestAssuredBase["RestAssured.baseURI = targetUrl"]
    end

    subgraph Client["REST Assured Request Pipeline"]
        RestAssuredBase --> ReqSpec["RestAssured.given()<br/>.relaxedHTTPSValidation()"]
    end

    subgraph Assertions["Verification & Assertion Engine"]
        ReqSpec --> T1["testBaseHealthAndAvailability()<br/>(Status Code 200..399)"]
        ReqSpec --> T2["testApiSecurityHeaders()<br/>(Content-Type != null)"]
        ReqSpec --> T3["testApiLatencyThreshold()<br/>(Response Time < 10,000 ms)"]
        ReqSpec --> Schema["JsonSchemaValidator<br/>(Validates payload schema)"]
    end

    subgraph Target["Target Infrastructure"]
        T1 --> Endpoint["https://industower-ui-staging.xrdashboard.com"]
        T2 --> Endpoint
        T3 --> Endpoint
        Schema --> Endpoint
    end
```

---

## 2. API Test Implementation (`src/test/java/indus/api/ApiHealthCheckTest.java`)

`ApiHealthCheckTest.java` does not extend `BaseTest` because it does not require a browser session or Page Objects.

### 2.1. Dynamic Base URL Resolution
```java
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
```

### 2.2. Verified Test Methods
1. **`testBaseHealthAndAvailability()`** (Priority 1, Groups: `Smoke`, `Sanity`, `Regression`, `All`, `HealthCheck`):
   Executes an HTTP `GET` request using `.relaxedHTTPSValidation()` and asserts that the response HTTP status code is in the valid $2\text{xx}$ or $3\text{xx}$ range:
   ```java
   Response response = RestAssured.given()
           .relaxedHTTPSValidation()
           .when().get()
           .then().extract().response();
   int statusCode = response.getStatusCode();
   Assert.assertTrue(statusCode >= 200 && statusCode < 400,
           "Expected 2xx/3xx response from base URL, got: " + statusCode);
   ```
2. **`testApiSecurityHeaders()`** (Priority 2, Groups: `Sanity`, `Regression`, `All`):
   Verifies that the server returns valid security and content headers, confirming `Content-Type` is populated.
3. **`testApiLatencyThreshold()`** (Priority 3, Groups: `Regression`, `All`):
   Measures server round-trip latency and asserts that response duration does not exceed the enterprise threshold ($10\,000\text{ ms}$):
   ```java
   long responseTime = RestAssured.given()
           .relaxedHTTPSValidation()
           .when().get()
           .time();
   Assert.assertTrue(responseTime < 10000,
           "Response time exceeded threshold (10s): " + responseTime + " ms");
   ```

---

## 3. JSON Schema Validation Integration

The framework includes `io.rest-assured:json-schema-validator:5.4.0` in `pom.xml`. This enables structural payload contract verification against standard JSON Schema definitions stored in `src/test/resources/schemas/`:

```java
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

RestAssured.given()
    .relaxedHTTPSValidation()
    .when()
    .get("/api/v1/health")
    .then()
    .assertThat()
    .body(matchesJsonSchemaInClasspath("schemas/healthcheck-schema.json"));
```

---

## 4. API TestNG XML Suite Catalog

API executions are scoped via dedicated suite definitions in `src/test/resources/suites/`:

| Suite File | Included Groups | Target Class | Primary Purpose |
| :--- | :--- | :--- | :--- |
| `suites/api-smoke.xml` | `Smoke` | `ApiHealthCheckTest` | Fast backend connectivity verification |
| `suites/api-sanity.xml` | `Sanity` | `ApiHealthCheckTest` | Service health & security header validation |
| `suites/api-regression.xml` | `Regression` | `ApiHealthCheckTest` | Full latency and contract verification |
| `suites/api-healthcheck.xml`| `HealthCheck` | `ApiHealthCheckTest` | Standalone infrastructure ping |
| `suites/api-all.xml` | `All` | `ApiHealthCheckTest` | Comprehensive API test execution |

---

## 5. Architectural Invariants for API Testing

1. **Driver Independence**: API tests must never initialize a `WebDriver` instance, keeping memory footprints low and enabling sub-second test execution.
2. **SSL Resilience**: Endpoints in dev and staging environments often utilize self-signed or internal certificates; all REST Assured calls mandate `.relaxedHTTPSValidation()`.
3. **Non-Blocking Execution**: In the portable runner (`AutomationMain.java`), selecting `--category API` automatically suppresses browser discovery checks in `PreflightChecker`.
