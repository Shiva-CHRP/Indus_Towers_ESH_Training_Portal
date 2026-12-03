# UI COMPONENT AND EXECUTION SUITE MATRIX
## Indus Towers ESH Training Portal Automation Architecture

**Document ID**: COV-CMP-003  
**Classification**: Enterprise Test Automation Specification  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Verified Against Repository Baseline  

---

## 1. Executive Purpose

This document provides a granular evaluation of test automation coverage across **20 standardized enterprise UI component categories** deployed across the Indus Towers ESH Training Portal. It also details the **execution suite matrix**, mapping the existing 39 TestNG XML suites and recommending modular suite extensions for Phase 5 implementation.

---

## 2. 20 UI Component Categories Coverage Matrix

| # | UI Component Category | Existing Automated Coverage | Missing Coverage Gaps | Reusable Page Object | Proposed Test Scenarios | Role | Risk |
| :-: | :--- | :--- | :--- | :--- | :--- | :-: | :-: |
| **1** | **Login Forms** | Valid credentials, empty fields, malformed email, short password, 2FA OTP modal | Session expiration eviction prompt, Remember-Me persistence | `LoginPage.java` | `LOG-08`: Session timeout redirection | All | **P1** |
| **2** | **Text Inputs** | Basic string entry, department 80-char boundary | Character boundaries for Course Title (255), Question (1000), Group (100) | `Department.java`, `Courses.java`, `Group.java` | `BND-01..04`: Long string truncation & validation | Admin, SuperAdmin | **P2** |
| **3** | **Dropdowns / Comboboxes** | Single select across National, Circle, Cluster, District, Role, Category | Multi-select dropdown filtering, Async lazy-loaded option search | `Circle.java`, `Cluster.java`, `AssignTraining.java` | `FLT-02`: Multi-predicate dropdown filtering | Admin, Manager | **P2** |
| **4** | **Search Boxes** | Direct report search, Feedback text search, Department search | Debounced search latency, Special character escaping (`<script>`, SQL injection strings) | `ManagerTeamPage.java`, `Feedback.java`, `Users.java` | `SRCH-01`: XSS / SQLi string search robustness | All | **P2** |
| **5** | **Data Tables (Grids)** | Row count assertion, column text verification across 8 taxonomies & users | Column sorting (Asc/Desc), Column reordering, Sticky header scrolling | `Department.java`, `Users.java`, `ManagerTeamPage.java` | `TBL-01`: Table column sort & order integrity | Admin, Manager | **P2** |
| **6** | **Pagination Controls** | Next / Previous buttons clicked in basic navigation | Page size change (10, 25, 50, 100), First/Last page boundaries, Jump-to-page | `Users.java`, `Reports.java` | `PGN-01`: Page size switch & boundary pagination | Admin | **P2** |
| **7** | **Action Kebabs (Row Menus)** | Edit, Delete, Deactivate triggers in taxonomy tables | Kebab menu closure on outside click, Multi-action race condition prevention | `Department.java`, `Courses.java`, `Users.java` | `KBB-01`: Kebab menu state lifecycle | Admin, SuperAdmin | **P2** |
| **8** | **Modal Dialogs** | Add/Edit modals for 8 Taxonomies, New Role modal, Change Password modal | Escape key dismissal, Outside backdrop click dismissal, Unsaved changes warning | `Department.java`, `NewRoleModal.java`, `Profile.java` | `MOD-01`: Modal backdrop click & unsaved prompt | All | **P2** |
| **9** | **Confirmation Dialogs** | Cascade Confirm (409) modal, Delete entity confirmation | Reversible vs Irreversible action warnings, Focus trap in modal | `CascadeConfirmModal.java`, `Department.java` | `CNF-01`: Delete modal Cancel vs Confirm focus | Admin, SuperAdmin | **P1** |
| **10** | **Toast Notifications** | Centralized `ToastUtils` capturing Sonner toasts (`data-sonner-toast`) | Toast queue stacking (multiple rapid toasts), Toast auto-dismiss timeout | `ToastUtils.java`, `ToastResponse.java` | `TST-01`: Multiple rapid toast queue handling | All | **P1** |
| **11** | **Filter Chips** | Manager team status chips (`Overdue`, `Compliant`), Recovery Center chips | Multi-chip concurrent active combinations, Chip reset clear-all action | `ManagerTeamPage.java`, `RecoveryCenter.java` | `CHP-01`: Multi-chip selection & clear filters | Manager, Admin | **P2** |
| **12** | **Tabs Strips** | Access Control tabs (`Roles`, `People`, `Activity`), Recovery tabs | Browser Back button synchronization with active tab URL fragment | `AccessControlPage.java`, `RecoveryCenter.java` | `TAB-01`: Tab deep-linking & browser history sync | SuperAdmin, Admin | **P2** |
| **13** | **Status Badges** | Standard template lock badge, Active/Inactive status pills | Dynamic status transitions on API webhook trigger | `AccessControlPage.java`, `Users.java` | `BDG-01`: Real-time badge status transition | SuperAdmin, Admin | **P2** |
| **14** | **File Upload Controls** | Bulk upload dropzone visibility verified | Drag-and-drop CSV upload, SCORM zip upload, File size limits (>500MB rejection) | `Users.java`, `Courses.java` | `UPL-01`: Valid/Invalid CSV upload processing<br>`UPL-02`: SCORM ZIP upload & parsing | Admin | **P0/P1** |
| **15** | **Calendar Controls** | Events calendar view mode toggle (`Month`, `Week`, `Day`) | Event date picker date range bounds, Past-date selection restrictions | `Events.java` | `CAL-01`: Date boundary picker validation | Admin, Manager | **P2** |
| **16** | **Export Buttons** | Export button locator verified on Reports screen | Automated verification of downloaded file on disk (CSV/XLSX row/column integrity) | `Reports.java`, `Users.java`, `ActivityLogPage.java` | `EXP-01`: Reports Excel export file content check | Admin, SuperAdmin | **P2** |
| **17** | **Permission Switches** | Role Editor toggle switches triggering cascade confirmation | Indeterminate checkbox states, Keyboard navigation (Space/Enter to toggle) | `RoleEditorPage.java` | `PRM-01`: Keyboard accessibility on permission switches | SuperAdmin | **P1** |
| **18** | **Route Guards** | Manager blocked from `/admin/*`, Learner blocked from web portal | Admin blocked from `/super-admin/access-control` | `LearnerAccessPage.java`, `ManagerPortalTest.java` | `RBAC-01`: Admin blocked from `/super-admin/*` | Admin | **P0** |
| **19** | **Download Links** | Bulk upload sample template link visibility | Verification that sample CSV template downloads and contains valid schema headers | `Users.java` | `DWN-01`: Sample CSV template download & validation | Admin | **P1** |
| **20** | **Multi-Step Wizards** | Assign Training audience-to-course-to-schedule multi-step wizard | Wizard step backwards navigation, Step validation blocking forward progress | `AssignTraining.java` | `WZD-01`: Backward step navigation state preservation | Admin, Manager | **P1** |

---

## 3. Existing TestNG Suite Execution Matrix

The repository contains **39 TestNG XML Suite files** organized into a clean multi-tier hierarchy:

```mermaid
graph TD
    Root["testng.xml (Root Orchestration)"] --> RoleSuites["Role-Level Suites (8 Suites)"]
    Root --> ModularSuites["src/test/resources/suites/ (30 Modular Suites)"]

    RoleSuites --> R_Admin["testng-admin.xml"]
    RoleSuites --> R_Manager["testng-manager.xml"]
    RoleSuites --> R_Learner["testng-learner.xml"]
    RoleSuites --> R_SuperAdmin["testng-superadmin.xml"]
    RoleSuites --> R_Smoke["testng-smoke.xml"]
    RoleSuites --> R_Sanity["testng-sanity.xml"]
    RoleSuites --> R_Regression["testng-regression.xml"]
    RoleSuites --> R_E2E["testng-e2e.xml"]

    ModularSuites --> Tier_Smoke["smoke-*.xml (admin, manager, learner, superadmin, all)"]
    ModularSuites --> Tier_Sanity["sanity-*.xml (admin, manager, learner, superadmin, all)"]
    ModularSuites --> Tier_Regression["regression-*.xml (admin, manager, learner, superadmin, all)"]
    ModularSuites --> Tier_E2E["e2e-*.xml (admin, manager, learner, superadmin, all)"]
    ModularSuites --> Tier_Full["full-*.xml (admin, manager, learner, superadmin, all)"]
    ModularSuites --> Tier_API["api-*.xml (smoke, sanity, regression, healthcheck, all)"]
```

### 3.1 Suite Inventory by Tier & Test Count

| Suite Tier | Suite XML File | Target Test Classes | Target TestNG Groups | Verified Methods Executed |
| :--- | :--- | :--- | :--- | :---: |
| **Root Default** | `testng.xml` | `LoginTestValidation`, `AdminPortalTest`, `AdminTest`, `ManagerPortalTest`, `LearnerPortalTest`, `SuperAdminTest` | `All` | **119 UI Tests** |
| **Smoke Suite** | `src/test/resources/suites/smoke-all.xml` | All 6 UI Test Classes + `ApiHealthCheckTest` | `Smoke` | **28 Smoke Tests** |
| **Sanity Suite** | `src/test/resources/suites/sanity-all.xml` | All 6 UI Test Classes + `ApiHealthCheckTest` | `Sanity` | **54 Sanity Tests** |
| **Regression** | `src/test/resources/suites/regression-all.xml` | All 9 Test Classes | `Regression` | **125 All Tests** |
| **E2E Suite** | `src/test/resources/suites/e2e-all.xml` | `AdminPortalTest`, `AdminTest`, `ManagerPortalTest`, `SuperAdminTest` | `E2E` | **42 E2E Tests** |
| **API Suite** | `src/test/resources/suites/api-all.xml` | `ApiHealthCheckTest` | `All`, `HealthCheck` | **3 API Tests** |

---

## 4. Phase 5 Proposed Suite Structure (Zero-Modification Additions)

To maintain strict backward compatibility without touching any existing XML suite, the following **modular suite additions** are proposed for Phase 5:

1. `src/test/resources/suites/p0-critical-regression.xml`:
   - Runs `AdminRbacSecurityTest`, `AuthApiTest`, `GeographyCascadeTest`, `RecoveryCenterRestorationTest`.
   - Execution time: ~90 seconds. Ideal for PR merge gating.
2. `src/test/resources/suites/api-functional-suite.xml`:
   - Runs `AuthApiTest`, `TaxonomyApiTest`, `UserApiTest`, `CourseApiTest`.
   - Headless execution time: ~15 seconds. High-speed continuous integration feedback.
3. `src/test/resources/suites/data-integrity-suite.xml`:
   - Runs `BulkUserIngestionTest`, `CourseAssetUploadTest`, `DataExportVerificationTest`.
   - Validates file parsing, multipart uploads, and download verification.
