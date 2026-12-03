# TEST METHOD COVERAGE MATRIX
## Indus Towers ESH Training Portal Automation Architecture

**Document ID**: COV-MAT-002  
**Classification**: Enterprise Test Automation Specification  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Verified Against Repository Baseline (125 Total Test Methods)  

---

## 1. Executive Summary & Verification Methodology

Every single `@Test` method in the Indus Towers ESH Training Portal automation repository was discovered, compiled, and mapped directly from source code under `src/test/java/`.

### Verified Metrics Baseline
- **Total Executable `@Test` Methods**: **125**
- **Total Test Classes**: **9**
- **TestNG Groups Active**: `Smoke`, `Sanity`, `Regression`, `E2E`, `HealthCheck`, `All`
- **Execution Suites**: 39 XML Suites (Root, modular by role, and multi-tier)

---

## 2. Master Test Method Inventory (125 Methods)

### 2.1 API & Infrastructure Tests (`indus.api` & Utilities) — 6 Tests

| ID | Test Method | Test Class | Role | Module | Workflow | Group | Suite XML | Type | Existing Assertion | Expected Result | Coverage | Gap Ref |
| :-: | :--- | :--- | :-: | :--- | :--- | :-: | :--- | :-: | :--- | :--- | :-: | :-: |
| **API-01** | `testBaseHealthAndAvailability` | `ApiHealthCheckTest` | API | Health | HTTP GET base URL | Smoke, Sanity, Reg | `api-healthcheck.xml` | Pos | `statusCode >= 200 && < 400` | HTTP 200/302 Base endpoint live | Full | N/A |
| **API-02** | `testApiSecurityHeaders` | `ApiHealthCheckTest` | API | Security | Verify HTTP response headers | Sanity, Reg | `api-sanity.xml` | Pos | `contentType != null` | Headers present and non-empty | Partial | GAP-API-02 |
| **API-03** | `testApiLatencyThreshold` | `ApiHealthCheckTest` | API | Performance | Verify response latency | Reg | `api-regression.xml` | Boundary | `responseTime < 10000ms` | Base response within latency limit | Full | N/A |
| **UTL-01** | `testConfigReaderFallbackToGlobalData` | `ConfigReaderFallbackTest` | Unit | Config | Fallback to GlobalData.properties | Reg | `testng-regression.xml` | Pos | Value matches property | Fallback key resolves correctly | Full | N/A |
| **UTL-02** | `testConfigReaderOverridePriority` | `ConfigReaderFallbackTest` | Unit | Config | JVM system property override | Reg | `testng-regression.xml` | Boundary | Override priority honored | System prop overrides default | Full | N/A |
| **UTL-03** | `verifyAllPojosAndTestDataFiles` | `TestDataUtilVerificationTest` | Unit | Data | Jackson deserialization across 21 POJOs | Reg | `testng-regression.xml` | Pos | POJOs instantiated non-null | All 21 JSON fixtures parse cleanly | Full | N/A |

---

### 2.2 Cross-Role Authentication Matrix (`LoginTestValidation.java`) — 7 Tests

| ID | Test Method | Test Class | Role | Module | Workflow | Group | Suite XML | Type | Existing Assertion | Expected Result | Coverage | Gap Ref |
| :-: | :--- | :--- | :-: | :--- | :--- | :-: | :--- | :-: | :--- | :--- | :-: | :-: |
| **LOG-01** | `verify_Login_With_Valid_Email` | `LoginTestValidation` | Admin | Login | Valid email & password auth | Smoke, Sanity, Reg | `testng-smoke.xml` | Pos | `driver.getCurrentUrl().contains("overview")` | Lands on Overview dashboard | Full | N/A |
| **LOG-02** | `verify_Login_With_Empty_Credentials` | `LoginTestValidation` | All | Login | Submit empty form | Reg | `regression-all.xml` | Neg | Error text displayed | Required validation prompts | Full | N/A |
| **LOG-03** | `verify_Login_With_Invalid_Email_Format` | `LoginTestValidation` | All | Login | Malformed email string | Reg | `regression-all.xml` | Neg | Validation error message | Email format regex error | Full | N/A |
| **LOG-04** | `verify_Login_With_Short_Password` | `LoginTestValidation` | All | Login | Password below min length | Reg | `regression-all.xml` | Bound | Validation error message | Min-length enforcement error | Full | N/A |
| **LOG-05** | `verify_Login_With_Unregistered_Credentials` | `LoginTestValidation` | All | Login | Non-existent user | Reg | `regression-all.xml` | Neg | Toast type "error" | "Invalid credentials" toast | Full | N/A |
| **LOG-06** | `verify_SuperAdmin_Login_With_2FA` | `LoginTestValidation` | SuperAdmin | Login | 2FA OTP modal completion | Smoke, Sanity, Reg | `smoke-superadmin.xml` | Pos | `getCurrentUrl().contains("access-control")` | Lands on Access Control | Full | N/A |
| **LOG-07** | `verify_SuperAdmin_Login_With_Invalid_OTP` | `LoginTestValidation` | SuperAdmin | Login | Incorrect 2FA OTP submission | Reg | `regression-superadmin.xml` | Neg | Toast type "error" | "Invalid OTP" error toast | Full | N/A |

---

### 2.3 SuperAdmin Portal Lifecycle (`SuperAdminTest.java`) — 14 Tests

| ID | Test Method | Test Class | Role | Module | Workflow | Group | Suite XML | Type | Existing Assertion | Expected Result | Coverage | Gap Ref |
| :-: | :--- | :--- | :-: | :--- | :--- | :-: | :--- | :-: | :--- | :--- | :-: | :-: |
| **SUP-01** | `superAdmin_Login_With_2FA` | `SuperAdminTest` | SuperAdmin | Auth | 2FA Login lifecycle | Smoke, Sanity, Reg | `smoke-superadmin.xml` | Pos | Toast success & URL check | Land on `/super-admin/access-control` | Full | N/A |
| **SUP-02** | `superAdmin_AccessControl_Surface_Validation` | `SuperAdminTest` | SuperAdmin | AccessControl | Tabs header & navigation | Smoke, Sanity, Reg | `smoke-superadmin.xml` | Pos | Roles, People, Activity tabs visible | All 3 tabs switch and render | Full | N/A |
| **SUP-03** | `superAdmin_Standard_Templates_Locked_Validation` | `SuperAdminTest` | SuperAdmin | AccessControl | Standard templates lock check | Sanity, Reg | `sanity-superadmin.xml` | Neg | `badge-locked` visible, edit disabled | Standard roles cannot be edited | Full | N/A |
| **SUP-04** | `superAdmin_Create_Custom_Role_Positive` | `SuperAdminTest` | SuperAdmin | RoleMgmt | Create custom role from POJO | Smoke, Sanity, Reg, E2E | `e2e-superadmin.xml` | Pos | Role visible in table, toast success | Custom role created and listed | Full | N/A |
| **SUP-05** | `superAdmin_Create_Role_Duplicate_Name_Negative` | `SuperAdminTest` | SuperAdmin | RoleMgmt | Duplicate role name attempt | Reg | `regression-superadmin.xml` | Neg | Toast error / conflict banner | Duplicate name rejected | Full | N/A |
| **SUP-06** | `superAdmin_Permission_Grid_Cascade_Dependency_Negative_And_Confirm` | `SuperAdminTest` | SuperAdmin | PermGrid | 409 Cascade Confirm dialog | Sanity, Reg, E2E | `e2e-superadmin.xml` | Pos/Neg | Cascade modal opens, confirm persists | Dependent permissions cascade | Full | N/A |
| **SUP-07** | `superAdmin_Activity_Log_Audit_Feed_Validation` | `SuperAdminTest` | SuperAdmin | Audit | Audit feed role creation check | Sanity, Reg | `sanity-superadmin.xml` | Pos | Log item contains role name | Audit trail records role action | Full | N/A |
| **SUP-08** | `superAdmin_Organogram_Validation` | `SuperAdminTest` | SuperAdmin | Organogram | 4 View modes navigation | Sanity, Reg, E2E | `e2e-superadmin.xml` | Pos | List, Chart, Table, Canvas visible | All 4 views toggle cleanly | Full | N/A |
| **SUP-09** | `superAdmin_SkillMatrix_Validation` | `SuperAdminTest` | SuperAdmin | SkillMatrix | Skill Matrix surface & badge | Sanity, Reg | `sanity-superadmin.xml` | Pos | "Coming Soon" badge displayed | Landing page renders badge | Full | N/A |
| **SUP-10** | `superAdmin_RecoveryCenter_Validation` | `SuperAdminTest` | SuperAdmin | Recovery | Deleted/History tabs & chips | Sanity, Reg | `sanity-superadmin.xml` | Pos | Tabs & filter chips switch | Filter chips filter items | Partial | GAP-REC-01 |
| **SUP-11** | `superAdmin_RaiseTicket_Validation` | `SuperAdminTest` | SuperAdmin | Support | Status filter tabs & modal | Sanity, Reg | `sanity-superadmin.xml` | Pos | New Ticket modal opens | Status tabs filter tickets | Full | N/A |
| **SUP-12** | `superAdmin_Profile_Validation` | `SuperAdminTest` | SuperAdmin | Profile | Profile cards & Password modal | Sanity, Reg | `sanity-superadmin.xml` | Pos | Password modal opens | Profile info verified | Full | N/A |
| **SUP-13** | `superAdmin_Delete_Custom_Role_Cleanup` | `SuperAdminTest` | SuperAdmin | RoleMgmt | Delete custom role cleanup | Sanity, Reg, E2E | `e2e-superadmin.xml` | Pos | Role removed from grid, toast success | Role cleanly deleted | Full | N/A |
| **SUP-14** | `superAdmin_SignOut` | `SuperAdminTest` | SuperAdmin | Auth | Session termination | Smoke, Sanity, Reg | `smoke-superadmin.xml` | Pos | URL contains `/login` | Redirected to login page | Full | N/A |

---

### 2.4 Admin Portal 8 Master Taxonomies (`AdminPortalTest.java`) — 53 Tests

| Range | Module | Methods Included | Group | Suite XML | Type | Key Assertions Verified | Coverage |
| :---: | :--- | :--- | :-: | :--- | :-: | :--- | :-: |
| **ADM-01** | Auth | `login` | Smoke, Sanity, Reg | `smoke-admin.xml` | Pos | Redirect to `/admin/overview` | Full |
| **ADM-02..10** | Department (9 tests) | `department_Menu_Validations`, `department_Navigation_Validations`, `department_Add_Popup`, `department_Creation`, `department_Appears_In_Table`, `department_Empty_Title_Negative_Validation`, `department_Duplicate_Creation_Negative_Validation`, `department_Length_Boundary_Validation`, `department_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos, Neg, Bound | Menu, Navigation, Popup, Create from POJO, Grid presence, Empty title disabled, Duplicate toast error, 80-char boundary, Edit & Delete lifecycle | Full |
| **ADM-11..16** | Designation (6 tests) | `designation_Menu_Validations`, `designation_Navigation_Validations`, `designation_Add_Popup`, `designation_Creation`, `designation_Appears_In_Table`, `designation_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, Create from POJO, Table presence, Edit & Delete lifecycle | Full |
| **ADM-17..22** | Tower Types (6 tests) | `tower_Type_Menu_Validations`, `tower_Type_Navigation_Validations`, `tower_Type_Add_Popup`, `tower_Type_Creation`, `tower_Type_Appears_In_Table`, `tower_Type_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, Create from POJO, Table presence, Edit, Deactivate/Activate, Delete | Full |
| **ADM-23..28** | National (6 tests) | `national_Menu_Validations`, `national_Navigation_Validations`, `national_Add_Popup`, `national_Creation`, `national_Appears_In_Table`, `national_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, Create from POJO, Table presence, Edit & Delete lifecycle | Full |
| **ADM-29..34** | Circle (6 tests) | `circle_Menu_Validations`, `circle_Navigation_Validations`, `circle_Add_Popup`, `circle_Creation`, `circle_Appears_In_Table`, `circle_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, National parent select, Table presence, Edit & Delete | Full |
| **ADM-35..40** | Cluster (6 tests) | `cluster_Menu_Validations`, `cluster_Navigation_Validations`, `cluster_Add_Popup`, `cluster_Creation`, `cluster_Appears_In_Table`, `cluster_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, Circle parent select, Table presence, Edit & Delete | Full |
| **ADM-41..46** | District (6 tests) | `district_Menu_Validations`, `district_Navigation_Validations`, `district_Add_Popup`, `district_Creation`, `district_Appears_In_Table`, `district_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, Cluster parent select, Table presence, Edit & Delete | Full |
| **ADM-47..52** | Site (6 tests) | `site_Menu_Validations`, `site_Navigation_Validations`, `site_Add_Popup`, `site_Creation`, `site_Appears_In_Table`, `site_Edit_And_Delete_Validation` | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Menu, Navigation, Popup, Multi-tier geography cascade, Table presence, Edit & Delete | Full |
| **ADM-53** | Auth | `logout_from_Portal` | Smoke, Sanity, Reg | `smoke-admin.xml` | Pos | Redirection to `/login` | Full |

---

### 2.5 Admin Portal Core Workflows (`AdminTest.java`) — 26 Tests

| ID | Test Method | Role | Module | Workflow | Group | Suite XML | Type | Key Assertion | Coverage | Gap Ref |
| :-: | :--- | :-: | :--- | :--- | :-: | :--- | :-: | :--- | :-: | :-: |
| **ADM-54** | `admin_Login_And_Overview_Dashboard` | Admin | Overview | Dashboard KPIs | Smoke, Sanity, Reg | `smoke-admin.xml` | Pos | KPI cards displayed | Full | N/A |
| **ADM-55** | `users_Add_User_Positive` | Admin | Users | Create user from POJO | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Toast success, user in grid | Full | N/A |
| **ADM-56** | `users_Duplicate_Email_Negative_Validation` | Admin | Users | Duplicate email creation | Reg | `regression-admin.xml` | Neg | Toast error: email exists | Full | N/A |
| **ADM-57** | `users_Bulk_Upload_Modal_Validation` | Admin | Users | Bulk upload modal UI | Sanity, Reg | `sanity-admin.xml` | Pos | Dropzone & template link visible | Partial | GAP-CSV-01 |
| **ADM-58** | `users_Filter_Tabs_Validation` | Admin | Users | Filter tabs navigation | Sanity, Reg | `sanity-admin.xml` | Pos | Active/Inactive tabs filter | Full | N/A |
| **ADM-59** | `users_Deactivate_And_Reactivate_Validation` | Admin | Users | Status lifecycle toggle | Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Status changes Inactive -> Active | Full | N/A |
| **ADM-60** | `courses_Create_Course_Positive_Validation` | Admin | Courses | Create course from POJO | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Toast success, course in grid | Full | N/A |
| **ADM-61** | `courses_Edit_Course_Validation` | Admin | Courses | Update course metadata | Sanity, Reg | `sanity-admin.xml` | Pos | Toast success, updated title | Full | N/A |
| **ADM-62** | `courses_Archive_And_Unarchive_Validation` | Admin | Courses | Archive/restore course | Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Moves to Archive tab & restores | Full | N/A |
| **ADM-63** | `courses_Content_Manager_Navigation_Validation`| Admin | Courses | Content manager route | Sanity, Reg | `sanity-admin.xml` | Pos | Content outline renders | Partial | GAP-CRS-01 |
| **ADM-64** | `courses_Delete_Course_Positive_Validation` | Admin | Courses | Delete course cleanup | Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Toast success, removed from grid | Full | N/A |
| **ADM-65** | `question_Bank_Create_Question_Positive` | Admin | QB | MCQ 4-option question | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Question added to question bank | Full | N/A |
| **ADM-66** | `question_Bank_Duplicate_Similarity_Alert_Validation` | Admin | QB | Similarity alert check | Reg | `regression-admin.xml` | Neg | Alert dialog appears | Full | N/A |
| **ADM-67** | `assessments_Min_10_Questions_Policy_Negative_Validation` | Admin | Assess | <10 questions constraint | Reg | `regression-admin.xml` | Neg | Save button disabled / blocked | Full | N/A |
| **ADM-68** | `assign_Training_Wizard_Validation` | Admin | Training | Assignment wizard | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Toast success, assignment created | Full | N/A |
| **ADM-69** | `assign_Training_Unassign_Member_Validation` | Admin | Training | Unassign user | Sanity, Reg | `sanity-admin.xml` | Pos | Toast success, user unassigned | Full | N/A |
| **ADM-70** | `group_Master_Full_Lifecycle_Validation` | Admin | Group | Full Group lifecycle | Smoke, Sanity, Reg, E2E | `e2e-admin.xml` | Pos | Topic select, Assign/Unassign course & employee, Mass Msg/Email, Deactivate/Activate/Delete | Full | N/A |
| **ADM-71** | `organogram_View_Modes_Validation` | Admin | Organogram | 4 View modes toggle | Sanity, Reg | `sanity-admin.xml` | Pos | List, Chart, Table, Canvas toggle | Full | N/A |
| **ADM-72** | `skillMatrix_Landing_And_Competency_Levels` | Admin | SkillMatrix | Competency levels 1-5 | Sanity, Reg | `sanity-admin.xml` | Pos | Levels displayed | Full | N/A |
| **ADM-73** | `events_Calendar_And_Create_Event_Modal` | Admin | Events | Calendar & Create modal | Sanity, Reg | `sanity-admin.xml` | Pos | Month/Week/Day views & modal | Partial | GAP-EVT-01 |
| **ADM-74** | `reports_Compliance_Summary_And_ClusterWise_Navigation` | Admin | Reports | Compliance summary | Sanity, Reg | `sanity-admin.xml` | Pos | Cards & cluster table render | Partial | GAP-EXP-01 |
| **ADM-75** | `feedback_Dashboard_And_Search` | Admin | Feedback | Metrics & search filter | Sanity, Reg | `sanity-admin.xml` | Pos | Metrics displayed, search filters | Full | N/A |
| **ADM-76** | `raiseTicket_New_Ticket_Modal_And_Validation` | Admin | Support | Create ticket modal | Sanity, Reg | `sanity-admin.xml` | Pos | Ticket modal fields validated | Full | N/A |
| **ADM-77** | `recoveryCenter_Tabs_And_Type_Filters` | Admin | Recovery | Deleted/History tabs | Sanity, Reg | `sanity-admin.xml` | Pos | Tabs & type dropdown work | Partial | GAP-REC-01 |
| **ADM-78** | `profile_Personal_Information_And_Password_Modal` | Admin | Profile | Profile info & password | Sanity, Reg | `sanity-admin.xml` | Pos | Info verified & modal opens | Full | N/A |
| **ADM-79** | `admin_SignOut` | Admin | Auth | Session termination | Smoke, Sanity, Reg | `smoke-admin.xml` | Pos | Redirection to `/login` | Full | N/A |

---

### 2.6 Manager Portal Lifecycle (`ManagerPortalTest.java`) — 16 Tests

| ID | Test Method | Role | Module | Workflow | Group | Suite XML | Type | Key Assertion | Coverage | Gap Ref |
| :-: | :--- | :-: | :--- | :--- | :-: | :--- | :-: | :--- | :-: | :-: |
| **MGR-01** | `manager_Login_Success` | Manager | Auth | Valid login auth | Smoke, Sanity, Reg | `smoke-manager.xml` | Pos | Lands on `/manager/overview` | Full | N/A |
| **MGR-02** | `manager_Team_Compliance_Hero_And_KPI_Validation` | Manager | Overview | Hero & KPI stats | Smoke, Sanity, Reg | `smoke-manager.xml` | Pos | Direct reports & compliance % | Full | N/A |
| **MGR-03** | `manager_Status_Filter_Chips_Validation` | Manager | Team | Filter chips toggle | Sanity, Reg | `sanity-manager.xml` | Pos | Chips filter direct reports | Full | N/A |
| **MGR-04** | `manager_Search_Direct_Reports` | Manager | Team | Search by name/ID | Sanity, Reg | `sanity-manager.xml` | Pos | Search filters report rows | Full | N/A |
| **MGR-05** | `manager_Member_Detail_And_Reminder_Action` | Manager | Team | Drilldown & Reminder | Sanity, Reg, E2E | `e2e-manager.xml` | Pos | Toast success: reminder sent | Full | N/A |
| **MGR-06** | `manager_Group_Master_Validation` | Manager | Group | Manager-scoped group | Smoke, Sanity, Reg, E2E | `e2e-manager.xml` | Pos | Topic, Assign/Unassign, Mass msg/email, Deactivate/Delete | Full | N/A |
| **MGR-07** | `manager_Assign_Training_Screen_Validation` | Manager | Training | Assign team training | Sanity, Reg | `sanity-manager.xml` | Pos | Assign training screen opens | Full | N/A |
| **MGR-08** | `manager_Organogram_Validation` | Manager | Organogram | 4 View modes toggle | Sanity, Reg | `sanity-manager.xml` | Pos | List, Chart, Table, Canvas toggle | Full | N/A |
| **MGR-09** | `manager_Reports_Validation` | Manager | Reports | Team compliance reports | Sanity, Reg | `sanity-manager.xml` | Pos | Compliance summary displayed | Full | N/A |
| **MGR-10** | `manager_Feedback_Validation` | Manager | Feedback | Team feedback dashboard | Sanity, Reg | `sanity-manager.xml` | Pos | Feedback ratings visible | Full | N/A |
| **MGR-11** | `manager_Events_Validation` | Manager | Events | Calendar views | Sanity, Reg | `sanity-manager.xml` | Pos | Events calendar displayed | Full | N/A |
| **MGR-12** | `manager_RecoveryCenter_Validation` | Manager | Recovery | Manager recycle bin | Sanity, Reg | `sanity-manager.xml` | Pos | Recycle bin items displayed | Full | N/A |
| **MGR-13** | `manager_Profile_Validation` | Manager | Profile | Manager profile info | Sanity, Reg | `sanity-manager.xml` | Pos | Profile cards verified | Full | N/A |
| **MGR-14** | `manager_Assessment_ReadOnly_Enforcement` | Manager | Assess | Read-only enforcement | Sanity, Reg | `sanity-manager.xml` | Neg | Edit/Delete buttons absent | Full | N/A |
| **MGR-15** | `manager_Route_Guard_Unauthorized_Access_Prevention` | Manager | Security | Unauthorized route guard | Sanity, Reg | `sanity-manager.xml` | Neg | Access blocked to `/super-admin/*` and `/admin/*` | Full | N/A |
| **MGR-16** | `manager_SignOut` | Manager | Auth | Session termination | Smoke, Sanity, Reg | `smoke-manager.xml` | Pos | Redirection to `/login` | Full | N/A |

---

### 2.7 Learner Portal Barriers & Route Guards (`LearnerPortalTest.java`) — 3 Tests

| ID | Test Method | Role | Module | Workflow | Group | Suite XML | Type | Key Assertion | Coverage | Gap Ref |
| :-: | :--- | :-: | :--- | :--- | :-: | :--- | :-: | :--- | :-: | :-: |
| **LRN-01** | `learner_Mobile_Companion_App_Banner_Validation` | Learner | Barrier | Mobile app exclusivity | Smoke, Sanity, Reg | `smoke-learner.xml` | Pos | Banner visible: "Learner access via mobile companion app" | Full | N/A |
| **LRN-02** | `learner_Web_Portal_Access_Rejection` | Learner | Auth | Web login rejection | Sanity, Reg | `sanity-learner.xml` | Neg | Rejection message / mobile app prompt displayed | Full | N/A |
| **LRN-03** | `learner_Route_Guard_Direct_URL_Interception` | Learner | Security | Route guard interception | Sanity, Reg | `sanity-learner.xml` | Neg | Direct navigation to `/admin/*`, `/manager/*`, `/super-admin/*` redirected | Full | N/A |

---

## 3. End-to-End Traceability Matrix

This matrix establishes direct bi-directional traceability linking:
**Existing Tests -> Coverage Gaps -> Proposed Test Specifications -> Phase 5 Automation Target**

| Phase 3 Gap ID | Risk | Gap Description | Existing Partial Tests | Proposed Specification ID | Proposed Test Title | Future Phase 5 Target Class |
| :--- | :-: | :--- | :--- | :--- | :--- | :--- |
| **GAP-SEC-01** | **P0** | Admin-to-SuperAdmin Route Guard | None (`AdminTest` misses RBAC guard) | `RBAC-001`<br>`RBAC-002` | Admin Direct Access to `/super-admin/access-control`<br>Admin Direct Access to `/super-admin/role/*` | `indus.tests.AdminRbacSecurityTest` |
| **GAP-API-01** | **P0** | REST API Authentication & Token Lifecycle | `ApiHealthCheckTest` (Health only) | `API-AUTH-001`<br>`API-AUTH-002`<br>`API-AUTH-003` | Valid Auth Token Generation & Schema<br>Invalid Credentials & OTP 401 Rejection<br>Expired Token Eviction & Refresh Lifecycle | `indus.api.AuthApiTest` |
| **GAP-GEO-01** | **P0** | Geography Parent Deletion Cascade Constraint | `AdminPortalTest` (CRUD on isolated entities) | `GEO-001`<br>`GEO-002` | Block National Deletion when Active Circles Exist<br>Block Circle Deletion when Active Clusters Exist | `indus.tests.GeographyCascadeTest` |
| **GAP-REC-01** | **P0** | Recovery Center End-to-End Restoration | `recoveryCenter_Tabs_And_Type_Filters` (Tabs only) | `REC-001`<br>`REC-002` | Soft-Delete Course -> Recovery Center Restore -> Verify Active<br>Soft-Delete User -> Recovery Center Restore -> Verify Active | `indus.tests.RecoveryCenterRestorationTest` |
| **GAP-API-02** | **P1** | 8 Master Taxonomies REST API CRUD Suites | None | `API-TAX-001`<br>`API-TAX-002` | Taxonomy CRUD & Schema Validation<br>Taxonomy Duplicate Rejection & Conflict Code | `indus.api.TaxonomyApiTest` |
| **GAP-CSV-01** | **P1** | Bulk User CSV Ingestion & Parsing | `users_Bulk_Upload_Modal_Validation` (Modal UI only) | `CSV-001`<br>`CSV-002`<br>`CSV-003` | Valid Multi-User CSV Bulk Ingestion<br>Malformed / Header-Corrupt CSV Rejection<br>Partial Ingestion with Error Report Download | `indus.tests.BulkUserIngestionTest` |
| **GAP-CRS-01** | **P1** | Course Asset Upload (SCORM/MP4/PDF) | `courses_Content_Manager_Navigation_Validation` | `ASSET-001`<br>`ASSET-002`<br>`ASSET-003` | SCORM 1.2/2004 ZIP Package Upload & Parse<br>MP4 Video Upload & Streaming Validation<br>Unsupported File Extension Rejection | `indus.tests.CourseAssetUploadTest` |
| **GAP-ASS-01** | **P1** | Assessment Passing Score & Pool Boundaries | `assessments_Min_10_Questions_Policy_Negative_Validation` | `ASSESS-001`<br>`ASSESS-002` | Assessment Passing Score Boundary (-1, 0, 100, 101)<br>Assessment Max Question Pool Boundary Enforcement | `indus.tests.AssessmentBoundaryTest` |
