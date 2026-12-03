# TEST SPECIFICATION: GEOGRAPHY PARENT-CHILD DELETION CASCADE PROTECTION
## Priority P0: Critical Data Integrity & Foreign Key Protection

**Document ID**: SPEC-P0-003  
**Module**: Geography Taxonomy Masters (National, Circle, Cluster, District, Site)  
**Portal Role**: Admin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Architectural Hierarchy

The Indus Towers platform enforces a strict 5-tier geographic taxonomy tree:
$$\text{National} \longrightarrow \text{Circle} \longrightarrow \text{Cluster} \longrightarrow \text{District} \longrightarrow \text{Site}$$

Deleting a parent node while children exist corrupts operational reporting, training allocations, and compliance dashboards. The system must enforce foreign key integrity and prevent orphan record creation.

```mermaid
graph TD
    N["National (e.g., India-North)"] --> C1["Circle (e.g., Delhi)"]
    N --> C2["Circle (e.g., Punjab)"]
    C1 --> CL1["Cluster (e.g., South Delhi)"]
    CL1 --> D1["District (e.g., Saket)"]
    D1 --> S1["Site (e.g., SITE-DEL-001)"]

    style N fill:#f9f,stroke:#333,stroke-width:2px
    style C1 fill:#bbf,stroke:#333,stroke-width:1px

    linkStyle 0,1,2,3,4 stroke:#ff0000,stroke-width:2px;
```

---

## 2. Detailed Test Specifications

### Test Case: GEO-001 — Block National Deletion when Active Circles Exist

- **Test Case ID**: `GEO-001`
- **Test Case Title**: Verify Deletion of National Parent Entity is Blocked when Active Child Circles Exist
- **Priority**: `P0`
- **Test Type**: `UI / Data Integrity / Negative`
- **Portal Role**: `Admin`
- **Module**: `Masters - Geography Hierarchy`
- **Objective**: Ensure that attempting to delete a National record that has associated Circle children triggers an explicit blocker dialog or Sonner error, preserving the parent and child records.
- **Business Risk**: Catastrophic data corruption; orphaning all Circles, Clusters, Districts, and Sites under that National entity.
- **Preconditions**:
  1. Authenticated as Admin on staging portal.
  2. Isolated synthetic National entity created (`PH4_GEO_NAT_<id>`).
  3. Child Circle entity created under this National (`PH4_GEO_CIR_<id>`).
- **Test Data**:
  - Synthetic National: `PH4_NAT_CASCADE_TEST`
  - Synthetic Circle: `PH4_CIR_CHILD_TEST` (linked to `PH4_NAT_CASCADE_TEST`)
- **Execution Steps**:
  1. Log in as Admin and navigate to `/admin/national`.
  2. Locate synthetic National record `PH4_NAT_CASCADE_TEST` in data table.
  3. Click Action Kebab (`...`) and click "Delete".
  4. In the delete confirmation dialog, enter audit reason and click "Confirm Delete".
  5. Wait for server response.
  6. Capture notification / modal feedback.
  7. Assert deletion is rejected with conflict error.
  8. Refresh National page; assert record remains in table.
  9. Navigate to `/admin/circle`; assert child Circle remains uncorrupted and active.
- **Expected Results**:
  - Step 6: Sonner toast type is `"error"`.
  - Step 7: Toast message contains text: *"Cannot delete National entity with active dependent Circles"* or HTTP 409 Conflict message.
  - Step 8: Parent National record remains visible in table with unchanged attributes.
  - Step 9: Child Circle record remains present and active.
- **API Validation**:
  - HTTP Method: `DELETE`
  - Endpoint: `/api/admin/national/{id}` `[REQUIRES CONTRACT CONFIRMATION]`
  - Expected Status: `409 Conflict` or `400 Bad Request`
  - Response Body: `{"error": "Conflict", "message": "Cannot delete entity with active children", "childCount": 1}`
- **UI Validation**:
  - Page Object: `National.java`, `Circle.java`, `ToastUtils.java`
  - Toast Assertion: `Assert.assertEquals(toast.getType(), "error");`
  - Grid Assertion: `Assert.assertTrue(nationalPage.isNationalPresent("PH4_NAT_CASCADE_TEST"));`
- **Negative Scenarios**: Attempting deletion via direct API call bypassing UI buttons.
- **Boundary Scenarios**: National record with exactly 1 child vs 100 children; both must block deletion.
- **Cleanup**:
  1. Navigate to `/admin/circle` and delete child Circle `PH4_CIR_CHILD_TEST`.
  2. Navigate to `/admin/national` and delete parent National `PH4_NAT_CASCADE_TEST`.
  3. Assert both cleanly removed.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**:
  - `indus.pageobjects.admin.National` (`deleteNational()`, `isNationalPresent()`)
  - `indus.pageobjects.admin.Circle` (`createCircle()`, `deleteCircle()`)
  - `indus.utils.ToastUtils` (`captureToast()`)
- **Proposed New Components**:
  - New Test Class: `src/test/java/indus/tests/GeographyCascadeTest.java`
  - Helper method in `National.java`: `attemptDeleteExpectingFailure(String nationalName)`
- **Recommended TestNG Group**: `{"Regression", "DataIntegrity", "P0"}`
- **Acceptance Criteria**:
  1. Parent deletion is blocked.
  2. Explanatory conflict error displayed.
  3. Zero child records orphaned.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-GEO-01`
  - Backlog ID: `BL-P0-03`
  - Related Existing Tests: `national_Edit_And_Delete_Validation`, `circle_Creation`

---

### Test Case: GEO-002 — Block Circle Deletion when Active Clusters Exist

- **Test Case ID**: `GEO-002`
- **Test Case Title**: Verify Deletion of Circle Parent Entity is Blocked when Active Child Clusters Exist
- **Priority**: `P0`
- **Test Type**: `UI / Data Integrity / Negative`
- **Portal Role**: `Admin`
- **Module**: `Masters - Geography Hierarchy`
- **Objective**: Ensure that a Circle cannot be deleted while dependent Clusters exist under it.
- **Business Risk**: Orphaning Clusters and associated field training records.
- **Preconditions**: Synthetic Circle and child Cluster created.
- **Test Data**:
  - Circle: `PH4_CIR_PARENT_TEST`
  - Cluster: `PH4_CLU_CHILD_TEST` (linked to `PH4_CIR_PARENT_TEST`)
- **Execution Steps**:
  1. Navigate to `/admin/circle`.
  2. Locate `PH4_CIR_PARENT_TEST` and attempt deletion.
  3. Confirm delete prompt.
  4. Assert error toast: *"Cannot delete Circle with active dependent Clusters"*.
  5. Verify Circle remains in table.
  6. Navigate to `/admin/cluster` and verify child Cluster is intact.
- **Expected Results**: Deletion blocked with 409 conflict toast; records preserved.
- **API Validation**: `DELETE /api/admin/circle/{id}` -> `409 Conflict` `[REQUIRES CONTRACT CONFIRMATION]`
- **UI Validation**: Toast type `"error"`, Circle remains in grid.
- **Negative Scenarios**: Deleting Circle while multiple Clusters exist across different Districts.
- **Boundary Scenarios**: Exactly 1 dependent Cluster.
- **Cleanup**: Delete Cluster first, then delete Circle cleanly.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Circle.java`, `Cluster.java`, `ToastUtils.java`.
- **Proposed New Components**: Method in `GeographyCascadeTest.java`.
- **Recommended TestNG Group**: `{"Regression", "DataIntegrity", "P0"}`
- **Acceptance Criteria**: Circle deletion rejected while child Cluster exists.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-GEO-01`
  - Backlog ID: `BL-P0-03`
