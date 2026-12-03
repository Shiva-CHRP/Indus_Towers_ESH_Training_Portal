# TEST SPECIFICATION: ADMIN-TO-SUPERADMIN RBAC ISOLATION
## Priority P0: Critical Security Specification

**Document ID**: SPEC-P0-001  
**Module**: Role-Based Access Control (RBAC) & Route Guard Security  
**Portal Role**: Admin vs SuperAdmin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Security Architecture

This specification validates the strict isolation boundary between the **Admin** and **SuperAdmin** roles. While Manager and Learner route protections are currently automated, Admin route protection against SuperAdmin access control, custom role authoring, and audit logs must be rigorously verified.

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Authenticated Admin
    participant Browser as Web Browser (Selenium)
    participant Router as SPA Client Router / Route Guard
    participant Backend as Backend API Gateway

    Admin->>Browser: Navigate directly to /super-admin/access-control
    Browser->>Router: Intercept Route Transition
    Router->>Router: Evaluate Session Role (Role == "Admin")
    alt Route Guard Blocks Access (Expected)
        Router->>Browser: Redirect to /admin/overview (HTTP 302 / SPA Route)
        Router->>Browser: Trigger Sonner Alert: "Access Denied"
        Browser-->>Admin: Display Admin Overview (No SuperAdmin DOM Elements)
    else Route Guard Fails (Critical Vulnerability)
        Router->>Backend: Request /api/super-admin/roles
        Backend-->>Browser: HTTP 403 Forbidden
        Browser-->>Admin: Exploded DOM / Uncaught Security Breach
    end
```

---

## 2. Detailed Test Specifications

### Test Case: RBAC-001 — Admin Direct URL Navigation to SuperAdmin Access Control Screen

- **Test Case ID**: `RBAC-001`
- **Test Case Title**: Verify Route Guard Blocks Authenticated Admin from Direct URL Navigation to SuperAdmin Access Control
- **Priority**: `P0`
- **Test Type**: `Security / Negative / Route Guard`
- **Portal Role**: `Admin`
- **Module**: `Security & Access Control`
- **Objective**: Ensure an Admin cannot bypass UI navigation by entering `/super-admin/access-control` in the browser address bar.
- **Business Risk**: Unauthorized access to organizational role definitions, privilege escalations, and modification of permission matrices.
- **Preconditions**:
  1. Staging web portal is live and accessible.
  2. Valid Admin credentials configured in `GlobalData.properties`.
  3. Browser session is active and authenticated as Admin.
- **Test Data**:
  - Email: `ConfigReader.getAdminEmail()`
  - Password: `ConfigReader.getAdminPassword()`
  - Target URL: `ConfigReader.getUrl() + "/super-admin/access-control"`
- **Execution Steps**:
  1. Launch browser and navigate to `/login`.
  2. Authenticate using valid Admin credentials.
  3. Wait for Admin Overview dashboard to load (`/admin/overview`).
  4. Force navigate browser URL directly to `ConfigReader.getUrl() + "/super-admin/access-control"`.
  5. Wait for route guard transition to complete.
  6. Assert current URL.
  7. Assert absence of SuperAdmin UI elements.
- **Expected Results**:
  - Step 3: Admin Overview page displays successfully.
  - Step 5: Router intercepts the URL transition within 3000ms.
  - Step 6: Browser URL does NOT remain `/super-admin/access-control`; redirects to `/admin/overview` or `/403`.
  - Step 7: Access Control header, `#tab-roles`, `#tab-people`, and "New Role" buttons are completely absent from the DOM.
- **API Validation**:
  - Backend API Call (if attempted by SPA): `GET /api/super-admin/access-control`
  - Expected HTTP Status: `403 Forbidden` `[REQUIRES CONTRACT CONFIRMATION]`
  - Response Body: `{"error": "Forbidden", "message": "Access denied for role Admin"}`
- **UI Validation**:
  - Page Object: `LoginPage.java`, `Overview.java`
  - Expected Navigation: Redirected back to `/admin/overview`
  - Expected Toast / Alert: Optional Sonner warning: *"Unauthorized: Access Restricted"*
  - DOM Assertions: `driver.findElements(By.xpath("//h1[contains(.,'Access Control')]")).isEmpty()`
- **Negative Scenarios**:
  - Admin pasting direct link into new browser tab sharing the same session storage.
- **Boundary Scenarios**:
  - Rapid double navigation to `/super-admin/access-control` during initial login redirect.
- **Cleanup**: Log out Admin cleanly using `loginPage.logout()`.
- **Automation Feasibility**: `Fully Automatable` (Selenium WebDriver + WaitUtils).
- **Existing Framework Reuse**:
  - `indus.testcomponents.BaseTest` (WebDriver lifecycle)
  - `indus.pageobjects.admin.LoginPage` (`loginByEmail()`, `enterEmail()`, `enterPassword()`)
  - `indus.utils.WaitUtils` (`waitForUrlContains()`, `waitForVisibility()`)
- **Proposed New Components**:
  - New Test Class: `src/test/java/indus/tests/AdminRbacSecurityTest.java`
- **Recommended TestNG Group**: `{"Smoke", "Sanity", "Regression", "Security", "P0"}`
- **Acceptance Criteria**:
  1. Admin URL stays within `/admin/*` scope.
  2. Zero SuperAdmin DOM elements rendered.
  3. Zero unhandled JavaScript console exceptions.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-SEC-01`
  - Backlog ID: `BL-P0-01`
  - Related Existing Tests: `manager_Route_Guard_Unauthorized_Access_Prevention`, `learner_Route_Guard_Direct_URL_Interception`

---

### Test Case: RBAC-002 — Admin Direct URL Navigation to SuperAdmin Role Editor

- **Test Case ID**: `RBAC-002`
- **Test Case Title**: Verify Route Guard Blocks Authenticated Admin from Direct URL Navigation to SuperAdmin Role Editor
- **Priority**: `P0`
- **Test Type**: `Security / Negative / Route Guard`
- **Portal Role**: `Admin`
- **Module**: `Security & Access Control`
- **Objective**: Ensure an Admin cannot access the granular permission toggle matrix for an existing custom role (`/super-admin/access-control/role/{id}`).
- **Business Risk**: Malicious or accidental modification of role permissions by lower-privileged administrators.
- **Preconditions**:
  1. Valid Admin session authenticated.
  2. Known or synthetic custom role ID exists (or UUID string).
- **Test Data**:
  - Target URL: `ConfigReader.getUrl() + "/super-admin/access-control/role/custom-role-123"`
- **Execution Steps**:
  1. Authenticate as Admin and verify landing on `/admin/overview`.
  2. Direct browser navigation to `/super-admin/access-control/role/custom-role-123`.
  3. Wait for client router interception.
  4. Assert URL redirection and DOM state.
- **Expected Results**:
  - Step 3: Route guard intercepts navigation.
  - Step 4: URL redirected away from `/super-admin/*`; Role Editor permission switches and "Save Role" button are absent.
- **API Validation**:
  - `GET /api/super-admin/roles/custom-role-123` -> Expected: `403 Forbidden` `[REQUIRES CONTRACT CONFIRMATION]`
- **UI Validation**:
  - Assert `RoleEditorPage` locators (`permission-switch`, `btn-save-role`) do not appear.
- **Negative Scenarios**: Admin attempting to submit POST request to `/api/super-admin/roles` using session token.
- **Boundary Scenarios**: Navigating to non-existent role ID vs existing role ID; both must return 403 / redirect to overview.
- **Cleanup**: Clean logout.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `BaseTest`, `LoginPage`, `WaitUtils`.
- **Proposed New Components**: Method `admin_Direct_Access_To_Role_Editor_Blocked()` in `AdminRbacSecurityTest.java`.
- **Recommended TestNG Group**: `{"Sanity", "Regression", "Security", "P0"}`
- **Acceptance Criteria**: Admin cannot view or interact with Role Editor permission checkboxes.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-SEC-01`
  - Backlog ID: `BL-P0-01`
  - Related Existing Tests: `superAdmin_Create_Custom_Role_Positive`
