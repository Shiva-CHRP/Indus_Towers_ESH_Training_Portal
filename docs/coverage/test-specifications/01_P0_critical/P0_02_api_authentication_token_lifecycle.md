# TEST SPECIFICATION: REST API AUTHENTICATION & TOKEN LIFECYCLE
## Priority P0: Critical Security & Backend Architecture

**Document ID**: SPEC-P0-002  
**Module**: Authentication & Token Management Service  
**Portal Role**: API / Backend Service Testing  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & API Architecture

This specification defines automated REST Assured API test specifications for backend authentication, Two-Factor Authentication (2FA) verification, JSON Web Token (JWT) issuance, token refresh mechanics, and token expiration enforcement.

```mermaid
sequenceDiagram
    autonumber
    participant Client as REST Assured ApiClient
    participant Auth as Auth Microservice (/api/auth)
    participant Gateway as API Gateway / Protected Resource

    Client->>Auth: POST /api/auth/login (email, password)
    alt Valid SuperAdmin (2FA Enforced)
        Auth-->>Client: HTTP 200 OK (temp_token, 2fa_required: true)
        Client->>Auth: POST /api/auth/otp/verify (temp_token, otp)
        Auth-->>Client: HTTP 200 OK (access_token, refresh_token, role)
    else Valid Admin / Manager
        Auth-->>Client: HTTP 200 OK (access_token, refresh_token, role)
    end
    Client->>Gateway: GET /api/admin/overview (Bearer access_token)
    Gateway-->>Client: HTTP 200 OK (Dashboard JSON Data)
    Note over Client,Gateway: Token Expiration Elapsed
    Client->>Gateway: GET /api/admin/overview (Expired Token)
    Gateway-->>Client: HTTP 401 Unauthorized (Token Expired)
    Client->>Auth: POST /api/auth/refresh (refresh_token)
    Auth-->>Client: HTTP 200 OK (new access_token)
```

---

## 2. Detailed Test Specifications

### Test Case: API-AUTH-001 — Valid Administrative Login & JWT Schema Validation

- **Test Case ID**: `API-AUTH-001`
- **Test Case Title**: Verify Administrative Login Returns HTTP 200, Valid JWT Access Token, and Schema-Compliant Payload
- **Priority**: `P0`
- **Test Type**: `API / Security / Positive`
- **Portal Role**: `Admin`
- **Module**: `Authentication API`
- **Objective**: Ensure the `/api/auth/login` endpoint authenticates valid admin credentials and issues a cryptographically sound JWT token.
- **Business Risk**: Complete login failure across all users if API contract breaks or token payload drops required claims.
- **Preconditions**:
  1. Staging backend API is reachable.
  2. Valid admin credentials exist in staging database.
- **Test Data**:
  - Endpoint: `ConfigReader.getUrl() + "/api/auth/login"` `[REQUIRES CONTRACT CONFIRMATION]`
  - Headers: `Content-Type: application/json`, `Accept: application/json`
  - Payload:
    ```json
    {
      "email": "admin@indus.com",
      "password": "ValidPassword123!"
    }
    ```
- **Execution Steps**:
  1. Construct REST Assured `RequestSpecification` with base URI and headers.
  2. Attach JSON login payload.
  3. Execute HTTP `POST` to `/api/auth/login`.
  4. Capture response and extract status code, headers, and body.
  5. Assert status code equals `200`.
  6. Assert JSON response contains non-null `access_token` and `refresh_token`.
  7. Assert `role` equals `"Admin"`.
  8. Assert `expires_in` is a positive integer (e.g., `3600`).
- **Expected Results**:
  - Response status is `200 OK`.
  - Response time < 1500ms.
  - JWT contains 3 period-separated segments (`header.payload.signature`).
- **API Validation**:
  - HTTP Method: `POST`
  - Endpoint: `/api/auth/login` `[REQUIRES CONTRACT CONFIRMATION]`
  - Expected Status: `200 OK`
  - Response Schema:
    ```json
    {
      "token_type": "Bearer",
      "access_token": "string",
      "refresh_token": "string",
      "expires_in": 3600,
      "user": {
        "id": "string",
        "email": "string",
        "role": "Admin"
      }
    }
    ```
- **UI Validation**: N/A (Headless API test).
- **Negative Scenarios**: Cover in `API-AUTH-002`.
- **Boundary Scenarios**: Test with maximum length email (255 characters) and boundary password lengths.
- **Cleanup**: Invalidate token if logout endpoint is provided.
- **Automation Feasibility**: `Fully Automatable` (REST Assured 5.4.0).
- **Existing Framework Reuse**:
  - `indus.utils.ConfigReader` (Base URI, credentials)
  - `indus.api.ApiHealthCheckTest` (REST Assured setup patterns)
- **Proposed New Components**:
  - New Test Class: `src/test/java/indus/api/AuthApiTest.java`
  - New POJO: `src/main/java/indus/pojo/api/LoginRequest.java`, `LoginResponse.java`
- **Recommended TestNG Group**: `{"Smoke", "Sanity", "Regression", "API", "P0"}`
- **Acceptance Criteria**:
  1. Status code is 200.
  2. Tokens are valid strings and non-empty.
  3. User role matches expected role claim.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-API-01`
  - Backlog ID: `BL-P0-02`
  - Related Existing Tests: `verify_Login_With_Valid_Email`, `testBaseHealthAndAvailability`

---

### Test Case: API-AUTH-002 — Invalid Credentials Rejection & Error Schema

- **Test Case ID**: `API-AUTH-002`
- **Test Case Title**: Verify Login with Invalid Password or Non-Existent User Returns HTTP 401 Unauthorized
- **Priority**: `P0`
- **Test Type**: `API / Security / Negative`
- **Portal Role**: `Admin`
- **Module**: `Authentication API`
- **Objective**: Verify that incorrect credentials do not leak internal system details and return strict HTTP 401.
- **Business Risk**: Unauthorized access or information leakage if passwords are not strictly validated.
- **Preconditions**: Staging API online.
- **Test Data**:
  - Email: `admin@indus.com`
  - Password: `WrongPassword999!`
- **Execution Steps**:
  1. Send `POST /api/auth/login` with incorrect password.
  2. Assert response status code equals `401 Unauthorized`.
  3. Assert response body contains error message: *"Invalid credentials"*.
  4. Assert `access_token` is NOT present in response body.
- **Expected Results**: HTTP 401, zero token returned.
- **API Validation**:
  - Expected Status: `401 Unauthorized` `[REQUIRES CONTRACT CONFIRMATION]`
  - Body: `{"error": "Unauthorized", "message": "Invalid email or password"}`
- **UI Validation**: N/A.
- **Negative Scenarios**: SQL injection string in email (`' OR '1'='1`) -> returns 401 or 400, never 500.
- **Boundary Scenarios**: Empty string password (`""`), null password.
- **Cleanup**: None.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `ConfigReader`, REST Assured.
- **Proposed New Components**: Method in `AuthApiTest.java`.
- **Recommended TestNG Group**: `{"Sanity", "Regression", "API", "P0"}`
- **Acceptance Criteria**: HTTP 401 returned, no tokens issued.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-API-01`
  - Backlog ID: `BL-P0-02`

---

### Test Case: API-AUTH-003 — 2FA OTP Submission & Multi-Factor Token Issuance

- **Test Case ID**: `API-AUTH-003`
- **Test Case Title**: Verify SuperAdmin Login Requires 2FA Verification and Issues Bearer Token upon Valid OTP
- **Priority**: `P0`
- **Test Type**: `API / Security / Multi-Factor`
- **Portal Role**: `SuperAdmin`
- **Module**: `Authentication API`
- **Objective**: Validate the two-step authentication handshake for SuperAdmin accounts.
- **Business Risk**: Complete failure of SuperAdmin login pipeline or bypass of 2FA controls.
- **Preconditions**: SuperAdmin credentials configured; static OTP configured in staging environment.
- **Test Data**:
  - SuperAdmin Email: `ConfigReader.getSuperAdminEmail()`
  - OTP: `ConfigReader.getStaticOtp()` (e.g., `123456`)
- **Execution Steps**:
  1. Send `POST /api/auth/login` with SuperAdmin credentials.
  2. Assert HTTP 200 with response payload indicating `two_factor_required: true` and returning a `temp_session_token`.
  3. Send `POST /api/auth/otp/verify` with `{"temp_token": "...", "otp": "123456"}`.
  4. Assert HTTP 200 with final administrative `access_token`.
  5. Send invalid OTP (`999999`); assert HTTP 401 / 400 *"Invalid OTP"*.
- **Expected Results**: Step 2 requires OTP; Step 4 issues full token; Step 5 rejects wrong OTP.
- **API Validation**:
  - Endpoints: `POST /api/auth/login`, `POST /api/auth/otp/verify` `[REQUIRES CONTRACT CONFIRMATION]`
  - Valid Status: `200 OK`
  - Invalid OTP Status: `401 Unauthorized` / `400 Bad Request`
- **UI Validation**: Parallels `superAdmin_Login_With_2FA` UI test.
- **Negative Scenarios**: Expired OTP token, 6-digit non-numeric OTP (`"ABCDEF"`).
- **Boundary Scenarios**: 5-digit OTP, 7-digit OTP.
- **Cleanup**: Invalidate token.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `ConfigReader.getStaticOtp()`, `ConfigReader.getSuperAdminEmail()`.
- **Proposed New Components**: `testSuperAdmin2faLifecycle()` in `AuthApiTest.java`.
- **Recommended TestNG Group**: `{"Sanity", "Regression", "API", "P0"}`
- **Acceptance Criteria**: Full Bearer token issued only after valid OTP submission.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-API-01`
  - Backlog ID: `BL-P0-02`
