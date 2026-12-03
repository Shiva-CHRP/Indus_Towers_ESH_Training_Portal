# RISK-PRIORITIZED BACKLOG AND ROADMAP
## Indus Towers ESH Training Portal Automation Architecture

**Document ID**: COV-ROA-006  
**Classification**: Enterprise Test Automation Specification  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Verified Against Repository Baseline  

---

## 1. Executive Purpose & Governance

This document establishes the **enterprise implementation roadmap** and **risk-prioritized improvement backlog** for the Indus Towers ESH Training Portal automation framework.

All items are categorized by risk priority (**P0: Critical**, **P1: High**, **P2: Medium**, **P3: Low**) and sized using standardized relative effort sizing (**XS**, **S**, **M**, **L**, **XL**), without arbitrary calendar dates or uncommitted sprint deadlines.

```mermaid
flowchart TD
    subgraph P0["P0: Critical (Immediate Action)"]
        B01["BL-P0-01: Admin RBAC Route Guard"]
        B02["BL-P0-02: REST API Auth & Token Lifecycle"]
        B03["BL-P0-03: Geography Parent Deletion Protection"]
        B04["BL-P0-04: Recovery Center Round-Trip Restoration"]
    end

    subgraph P1["P1: High (Core Functional Integrity)"]
        B05["BL-P1-01: 8 Master Taxonomy API CRUD Suites"]
        B06["BL-P1-02: Bulk User CSV Ingestion & Error Reporting"]
        B07["BL-P1-03: Course Asset Upload (SCORM/MP4/PDF)"]
        B08["BL-P1-04: Assessment Boundary & Scoring Rules"]
    end

    subgraph P2["P2: Medium (Administrative Efficiency)"]
        B09["BL-P2-01: Data Export File Content Integrity"]
        B10["BL-P2-02: Advanced Multi-Predicate User Filtering"]
        B11["BL-P2-03: Event Management Lifecycle"]
        B12["BL-P2-04: Input Text Length Boundary Enforcement"]
    end

    subgraph P3["P3: Low (Cosmetic & Edge Cases)"]
        B13["BL-P3-01: Skill Matrix Full Competency Workflow"]
        B14["BL-P3-02: Organogram Interactive Canvas Controls"]
        B15["BL-P3-03: Responsive Layout & Theme Validation"]
    end

    P0 --> P1 --> P2 --> P3
```

---

## 2. Priority P0: Critical Risk Backlog Items

### BL-P0-01: Admin-to-SuperAdmin Route Guard RBAC Interception
- **Priority**: **P0 (Critical)** | **Relative Effort**: **S** | **Type**: UI Security Automation
- **Business & Security Impact**: Severe privilege escalation vulnerability if an Admin role can manipulate the browser URL bar to access SuperAdmin access controls, roles, or permission grids.
- **Technical Risk**: Client-side single page app (SPA) router misconfiguration allowing route rendering before token permission verification.
- **Test Objective**: Verify that when an authenticated Admin attempts direct navigation to `/super-admin/access-control` or `/super-admin/role/*`, the router immediately intercepts the request and redirects to `/admin/overview` with an access-denied notification or HTTP 403.
- **Prerequisites**: Valid Admin credentials (`ConfigReader.getAdminEmail()`, `ConfigReader.getAdminPassword()`).
- **Existing Reusable Components**: `LoginPage.java`, `BaseTest.java`, `WaitUtils.java`.
- **New Page Object Requirements**: None. Standard WebDriver URL navigation and `WaitUtils.waitForUrlContains()` assertions.
- **Test Data Requirements**: Standard Admin credentials from `GlobalData.properties`.
- **Cleanup Strategy**: None required (read-only navigation).
- **Dependencies**: None.
- **Acceptance Criteria**:
  1. Direct URL navigation to `/super-admin/access-control` by an Admin does NOT render the Access Control screen.
  2. Browser URL transitions back to `/admin/overview` or an explicit `/403` forbidden page.
  3. No administrative or SuperAdmin tabs are visible in the DOM.

---

### BL-P0-02: REST API Authentication & Token Lifecycle Automation
- **Priority**: **P0 (Critical)** | **Relative Effort**: **M** | **Type**: REST Assured API Automation
- **Business & Security Impact**: Backend authentication vulnerabilities, token tampering, or broken 2FA validation can compromise the entire training portal.
- **Technical Risk**: Expiration logic failures allowing expired JWT tokens to authenticate administrative API calls.
- **Test Objective**: Automate REST Assured tests validating:
  1. Valid credential login returning HTTP 200 and schema-valid JWT.
  2. 2FA OTP submission and session cookie issuance.
  3. Invalid credential rejection returning HTTP 401 Unauthorized.
  4. Token refresh endpoint rotating expired access tokens.
  5. Expired / tampered token rejection with HTTP 401.
- **Prerequisites**: Staging backend API accessible; API endpoint contract confirmed.
- **Existing Reusable Components**: `ApiHealthCheckTest.java`, `ConfigReader.java`, REST Assured 5.4.0.
- **New Page Object Requirements**: None. Pure API suite: `AuthApiTest.java`.
- **Test Data Requirements**: `LoginValidationData.java`, `loginValidationData.json`.
- **Cleanup Strategy**: Invalidate issued tokens if backend supports logout endpoint.
- **Dependencies**: Backend team confirmation of auth endpoint URLs (`/api/auth/*`).
- **Acceptance Criteria**:
  1. Status code matches exact contract (200 on success, 401 on bad credentials, 403 on unauthorized).
  2. Response JSON strictly matches OpenAPI contract.
  3. Expired token cannot query protected endpoints.

---

### BL-P0-03: Geography Parent Deletion Cascade Protection
- **Priority**: **P0 (Critical)** | **Relative Effort**: **M** | **Type**: UI & API Data Integrity Automation
- **Business & Security Impact**: Deleting a parent geographic entity (National or Circle) while child entities (Clusters, Districts, Sites) exist would orphan operational sites, corrupting compliance reporting.
- **Technical Risk**: Lack of foreign key constraint checks in application service layer allowing orphan cascading.
- **Test Objective**: Verify that the portal blocks deletion of parent entities when active child dependencies exist:
  1. National deletion blocked when active Circles exist.
  2. Circle deletion blocked when active Clusters exist.
  3. Cluster deletion blocked when active Districts exist.
  4. District deletion blocked when active Sites exist.
  5. Verify warning modal or toast error: *"Cannot delete entity with active dependencies"*.
- **Prerequisites**: Synthetic geography hierarchy created using unique prefix (`PH4_GEO_<id>`).
- **Existing Reusable Components**: `National.java`, `Circle.java`, `Cluster.java`, `District.java`, `Site.java`, `ToastUtils.java`.
- **New Page Object Requirements**: Extend `National.java` and `Circle.java` with `attemptDeleteExpectingBlocked()` method.
- **Test Data Requirements**: `geographyHierarchy.json` with synthetic hierarchy.
- **Cleanup Strategy**: Bottom-up deletion: Delete Site -> Delete District -> Delete Cluster -> Delete Circle -> Delete National.
- **Dependencies**: Staging database must permit synthetic record creation and deletion.
- **Acceptance Criteria**:
  1. Delete action on parent triggers Sonner error toast or modal blocker.
  2. Parent entity remains present in the data table.
  3. Child entities remain present and uncorrupted.
  4. Bottom-up deletion succeeds cleanly once children are deleted.

---

### BL-P0-04: Recovery Center End-to-End Restoration Lifecycle
- **Priority**: **P0 (Critical)** | **Relative Effort**: **M** | **Type**: UI E2E State Automation
- **Business & Security Impact**: Accidental deletion of critical courses, users, or taxonomies cannot be rectified if the Recovery Center restore action fails or corrupts records.
- **Technical Risk**: Restore action transitions entity status in database but fails to re-index entity in active UI grids.
- **Test Objective**: Automate full round-trip lifecycle:
  1. Create synthetic entity (Course / User).
  2. Soft-delete entity from active master grid.
  3. Navigate to Recovery Center -> Deleted Items tab; verify entity presence.
  4. Click "Restore"; verify success toast.
  5. Navigate back to active master grid; verify entity reappears with original attributes.
- **Prerequisites**: Admin authentication; unique entity naming (`PH4_REC_<timestamp>`).
- **Existing Reusable Components**: `Courses.java`, `RecoveryCenter.java`, `ToastUtils.java`.
- **New Page Object Requirements**: Extend `RecoveryCenter.java` with `restoreEntityByName(String name)` and `verifyEntityInDeletedItems(String name)`.
- **Test Data Requirements**: `coursesData.json` synthetic course record.
- **Cleanup Strategy**: Permanent deletion of synthetic entity after restoration verification.
- **Dependencies**: Recovery Center backend service active on staging.
- **Acceptance Criteria**:
  1. Soft-deleted item moves from active grid to Recovery Center.
  2. Restored item moves back from Recovery Center to active grid.
  3. All module contents and metadata remain uncorrupted post-restore.

---

## 3. Priority P1: High Risk Backlog Items

### BL-P1-01: 8 Master Taxonomy REST API CRUD Automation Suites
- **Priority**: **P1 (High)** | **Relative Effort**: **L** | **Type**: REST Assured API Automation
- **Objective**: Implement fast, headless REST Assured API test suites covering CRUD for Department, Designation, TowerTypes, National, Circle, Cluster, District, and Site.
- **Reusable Components**: `ApiClient.java`, Jackson POJOs (`DepartmentData`, `CircleData`, etc.).
- **Acceptance Criteria**: API tests execute in <20 seconds headless, validating status codes, JSON schema, and database persistence.

### BL-P1-02: Bulk User CSV Ingestion & Error Reporting
- **Priority**: **P1 (High)** | **Relative Effort**: **L** | **Type**: UI & Multipart File Automation
- **Objective**: Automate valid CSV upload, malformed CSV rejection, partial failure reporting, and error report download.
- **Reusable Components**: `Users.java`, `ToastUtils.java`, Apache Commons IO.
- **Acceptance Criteria**: Valid users are persisted; invalid rows trigger downloadable error CSV with exact line failure reasons.

### BL-P1-03: Course Asset Upload (SCORM / MP4 / PDF)
- **Priority**: **P1 (High)** | **Relative Effort**: **M** | **Type**: UI & Multipart File Automation
- **Objective**: Automate upload of valid SCORM 1.2 ZIP packages, MP4 video assets, and PDF guides into Course Content Manager.
- **Reusable Components**: `Courses.java`, `WaitUtils.java`.
- **Acceptance Criteria**: Upload reaches 100%, extraction succeeds, assets persist upon page refresh, and unsupported file formats are rejected.

### BL-P1-04: Assessment Boundary Validation & Scoring Rules
- **Priority**: **P1 (High)** | **Relative Effort**: **S** | **Type**: UI Boundary Automation
- **Objective**: Automate boundary enforcement on Assessment passing scores (`-1%`, `0%`, `100%`, `101%`) and question pool thresholds.
- **Reusable Components**: `Assessments.java`, `WaitUtils.java`.
- **Acceptance Criteria**: Invalid scores are blocked by client/server validation; valid boundaries (0%, 100%) save successfully.

---

## 4. Priority P2 & P3 Backlog Items Summary

| Backlog ID | Priority | Module | Test Objective | Relative Effort |
| :--- | :-: | :--- | :--- | :-: |
| **BL-P2-01** | **P2** | Reports / Export | Verify downloaded CSV/XLSX file existence, column headers, and row count integrity on disk. | **M** |
| **BL-P2-02** | **P2** | Users | Automate multi-predicate AND-filtering (`Role` + `Department` + `Circle`) and filter reset. | **S** |
| **BL-P2-03** | **P2** | Events | Automate Event creation, editing, cancellation, and date boundary validation. | **M** |
| **BL-P2-04** | **P2** | Text Inputs | Enforce character limits on Course Title (255), Question (1000), and Group Name (100). | **S** |
| **BL-P3-01** | **P3** | Skill Matrix | Expand UI automation once the backend service leaves "Coming Soon" roadmap status. | **M** |
| **BL-P3-02** | **P3** | Organogram | Automate interactive canvas zoom, pan, and node expansion interactions. | **S** |
| **BL-P3-03** | **P3** | UI Regression | Automate responsive viewport scaling and cross-browser visual consistency checks. | **M** |

---

## 5. Phased Implementation Roadmap (Phases 4 to 7)

```mermaid
flowchart LR
    P4["Phase 4: Specification Authoring (CURRENT)"] --> P5["Phase 5: Automation Script Development"]
    P5 --> P6["Phase 6: Execution, Debugging & CI Integration"]
    P6 --> P7["Phase 7: Maintenance, Analytics & Extent Reporting"]

    subgraph Phase5Scope["Phase 5 Development Slices"]
        S1["Slice 1: P0 Critical Tests (RBAC, API Auth, Geo Cascade, Recovery)"]
        S2["Slice 2: P1 High Tests (Taxonomy APIs, Bulk CSV, SCORM Upload, Assessment)"]
        S3["Slice 3: P2/P3 Tests (Export Validation, Filters, Events, Boundaries)"]
    end

    P5 --- Phase5Scope
```

### Roadmap Execution Guidelines
1. **Phase 4**: Complete exhaustive, implementation-ready test specifications (Current Phase).
2. **Phase 5 (Slice 1 - P0 Focus)**: Implement the 4 critical P0 test classes without modifying existing tests. Run validation suites locally.
3. **Phase 5 (Slice 2 - P1 Focus)**: Implement the 4 high-priority P1 test classes. Integrate REST Assured functional test suites.
4. **Phase 6**: Execute complete test suites across staging; debug environmental or synchronization flakiness; optimize headless execution.
5. **Phase 7**: Finalize ExtentReports dashboards, CI pipeline integration, and automated test maintenance workflows.
