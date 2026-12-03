# TEST SPECIFICATION: 8 MASTER TAXONOMIES REST API CRUD
## Priority P1: High Speed Headless Architecture & Schema Validation

**Document ID**: SPEC-P1-001  
**Module**: Master Taxonomy Services (8 Taxonomies)  
**Portal Role**: Admin / API Microservices  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Taxonomy API Architecture

This specification defines automated REST Assured API tests covering the full CRUD lifecycle across all **8 Master Taxonomies**:
1. Department (`/api/admin/departments`)
2. Designation (`/api/admin/designations`)
3. Tower Types (`/api/admin/tower-types`)
4. National (`/api/admin/national`)
5. Circle (`/api/admin/circles`)
6. Cluster (`/api/admin/clusters`)
7. District (`/api/admin/districts`)
8. Site (`/api/admin/sites`)

Headless API execution enables complete regression verification of the master data layer in **< 20 seconds**, providing instant CI/CD feedback.

---

## 2. Detailed Test Specifications

### Test Case: API-TAX-001 — Master Taxonomy CRUD & JSON Schema Validation

- **Test Case ID**: `API-TAX-001`
- **Test Case Title**: Complete Headless REST API CRUD Lifecycle and JSON Schema Validation Across Master Taxonomies
- **Priority**: `P1`
- **Test Type**: `API / Functional / Positive`
- **Portal Role**: `Admin`
- **Module**: `Taxonomy API Services`
- **Objective**: Verify that master taxonomy entities can be created, retrieved by ID, updated, and soft-deleted via REST API, with 100% adherence to OpenAPI response schemas.
- **Business Risk**: Corrupted taxonomy payloads causing client rendering errors, dropdown population failures, or data loss.
- **Preconditions**: Valid Admin JWT Bearer token obtained from `POST /api/auth/login`.
- **Test Data**:
  - Department Entity: `DepartmentData` POJO (`departmentHierarchy.json`)
  - Unique Suffix: `String.valueOf(System.currentTimeMillis() % 100000)`
- **Execution Steps**:
  1. Authenticate and obtain Admin Bearer token.
  2. Send `POST /api/admin/departments` with body `{"title": "PH4_API_DEPT_<suffix>", "description": "API Test Department"}`.
  3. Assert HTTP status code equals `201 Created` (or `200 OK`).
  4. Extract created `id` from response.
  5. Validate JSON response against schema `department-schema.json`.
  6. Send `GET /api/admin/departments/{id}` with Bearer token.
  7. Assert HTTP `200 OK` and verify title matches.
  8. Send `PUT /api/admin/departments/{id}` with updated title: `"PH4_API_DEPT_UPDATED_<suffix>"`.
  9. Assert HTTP `200 OK` and verify updated title in response.
  10. Send `DELETE /api/admin/departments/{id}`.
  11. Assert HTTP `200 OK` or `204 No Content`.
  12. Send `GET /api/admin/departments/{id}`; assert entity status is `deleted` or HTTP `404 Not Found`.
- **Expected Results**:
  - Step 3: Entity created, ID returned.
  - Step 5: JSON schema validation passes.
  - Step 7: Entity retrieved accurately.
  - Step 9: Update persisted.
  - Step 11: Soft delete succeeds.
  - Step 12: Deleted entity excluded from active query.
- **API Validation**:
  - Endpoints:
    - `POST /api/admin/departments` `[REQUIRES CONTRACT CONFIRMATION]`
    - `GET /api/admin/departments/{id}` `[REQUIRES CONTRACT CONFIRMATION]`
    - `PUT /api/admin/departments/{id}` `[REQUIRES CONTRACT CONFIRMATION]`
    - `DELETE /api/admin/departments/{id}` `[REQUIRES CONTRACT CONFIRMATION]`
  - Headers: `Authorization: Bearer <token>`, `Content-Type: application/json`
  - Expected Status Codes: `201`, `200`, `204`, `404`
- **UI Validation**: Optional UI cross-check verifying entity appears in `/admin/department` table after step 2.
- **Negative Scenarios**: Cover in `API-TAX-002`.
- **Boundary Scenarios**: Title string with exact 80 characters (valid upper boundary); 81 characters (rejected with 400 Bad Request).
- **Cleanup**: Handled automatically in Step 10 (DELETE endpoint).
- **Automation Feasibility**: `Fully Automatable` (REST Assured 5.4.0).
- **Existing Framework Reuse**:
  - `indus.pojo.DepartmentData`
  - `indus.utils.TestDataUtil`
  - `indus.api.ApiHealthCheckTest` (REST Assured setup)
- **Proposed New Components**:
  - New Test Class: `src/test/java/indus/api/TaxonomyApiTest.java`
  - Schema Fixture: `src/test/resources/schemas/department-schema.json`
- **Recommended TestNG Group**: `{"Sanity", "Regression", "API", "P1"}`
- **Acceptance Criteria**:
  1. All 4 HTTP operations (POST, GET, PUT, DELETE) succeed with expected status codes.
  2. JSON responses strictly comply with OpenAPI specification schemas.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-API-02`
  - Backlog ID: `BL-P1-01`
  - Related Existing Tests: `department_Creation`, `department_Edit_And_Delete_Validation`

---

### Test Case: API-TAX-002 — Duplicate Taxonomy Name Collision Rejection

- **Test Case ID**: `API-TAX-002`
- **Test Case Title**: Verify Master Taxonomy API Rejects Duplicate Entity Names with HTTP 409 Conflict
- **Priority**: `P1`
- **Test Type**: `API / Negative / Data Integrity`
- **Portal Role**: `Admin`
- **Module**: `Taxonomy API Services`
- **Objective**: Ensure the backend database enforces unique constraints on taxonomy titles and returns an informative HTTP 409 conflict payload.
- **Business Risk**: Duplicate master records confusing users and corrupting assignment categorization.
- **Preconditions**: Synthetic Department `PH4_DUP_DEPT` created via API.
- **Test Data**: Title: `"PH4_DUP_DEPT_TEST"`
- **Execution Steps**:
  1. Send `POST /api/admin/departments` with title `"PH4_DUP_DEPT_TEST"`; assert HTTP 201.
  2. Send second `POST /api/admin/departments` with identical title `"PH4_DUP_DEPT_TEST"`.
  3. Capture response status and body.
  4. Assert HTTP status code equals `409 Conflict` (or `400 Bad Request`).
  5. Assert response contains error string: *"Department with this title already exists"*.
- **Expected Results**: Duplicate creation blocked; HTTP 409 returned.
- **API Validation**: Status `409 Conflict` `[REQUIRES CONTRACT CONFIRMATION]`.
- **UI Validation**: Parallels `department_Duplicate_Creation_Negative_Validation`.
- **Negative Scenarios**: Case-insensitive duplication (`"ph4_dup_dept_test"` vs `"PH4_DUP_DEPT_TEST"`).
- **Boundary Scenarios**: Duplicate title with leading/trailing whitespace (`" PH4_DUP_DEPT_TEST "`).
- **Cleanup**: Delete initial department `PH4_DUP_DEPT_TEST`.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `DepartmentData.java`, REST Assured.
- **Proposed New Components**: Method in `TaxonomyApiTest.java`.
- **Recommended TestNG Group**: `{"Regression", "API", "P1"}`
- **Acceptance Criteria**: Database unique constraint enforced; 409 returned.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-API-02`
  - Backlog ID: `BL-P1-01`
