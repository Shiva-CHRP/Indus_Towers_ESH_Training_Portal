# TEST SPECIFICATION: RECOVERY CENTER END-TO-END RESTORATION
## Priority P0: Critical Disaster Recovery & Entity Lifecycle

**Document ID**: SPEC-P0-004  
**Module**: Recovery Center & Soft-Deletion Lifecycle  
**Portal Role**: Admin, SuperAdmin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Recovery Lifecycle Architecture

The Recovery Center acts as the platform's recycle bin, capturing soft-deleted items across Courses, Users, Taxonomies, and Groups. A critical architectural gap is the absence of an automated test verifying the complete restoration round-trip.

```mermaid
stateDiagram-v2
    [*] --> ActiveState: Entity Created (Courses / Users)
    ActiveState --> SoftDeletedState: Admin Performs "Delete" Action
    SoftDeletedState --> RecoveryCenterListed: Appears in Recovery Center (#tab-deleted)
    RecoveryCenterListed --> RestoredHistoryListed: Admin Clicks "Restore Entity"
    RestoredHistoryListed --> ActiveState: Reappears in Active Master Grid
    RecoveryCenterListed --> PermanentlyPurged: Admin Clicks "Permanent Delete"
    PermanentlyPurged --> [*]
```

---

## 2. Detailed Test Specifications

### Test Case: REC-001 — Soft-Delete Course, Verify in Recovery Center, Restore, and Verify Active Grid

- **Test Case ID**: `REC-001`
- **Test Case Title**: Complete Round-Trip Soft-Deletion, Recovery Center Verification, and Restoration of Course Entity
- **Priority**: `P0`
- **Test Type**: `UI / State Transition / E2E`
- **Portal Role**: `Admin`
- **Module**: `Courses & Recovery Center`
- **Objective**: Verify that soft-deleting a course removes it from the active courses grid, moves it to the Recovery Center "Deleted Items" tab, and clicking "Restore" restores it to active status with all attributes intact.
- **Business Risk**: Permanent unintended deletion of critical compliance courses, losing training progress and audit histories.
- **Preconditions**:
  1. Authenticated as Admin.
  2. Synthetic Course created using unique naming convention (`PH4_REC_COURSE_<timestamp>`).
- **Test Data**:
  - Course Name: `"PH4_REC_CRS_" + System.currentTimeMillis() % 100000`
  - Course Code: `"REC-CRS-01"`
  - Description: `"Automated Recovery Center Restoration Verification Course"`
- **Execution Steps**:
  1. Navigate to `/admin/courses` and create synthetic course `PH4_REC_CRS_<id>`.
  2. Verify course appears in active courses table.
  3. Click Course Action Kebab (`...`) and click "Delete".
  4. Enter delete audit reason: `"Automated test soft-delete for recovery verification"`; confirm delete.
  5. Assert Sonner success toast: *"Course moved to Recovery Center"*.
  6. Assert course is NO LONGER visible in active `/admin/courses` table.
  7. Navigate to `/admin/recovery-center`.
  8. Click "Deleted Items" tab (`#tab-deleted`).
  9. Click "Courses" filter chip.
  10. Assert course `PH4_REC_CRS_<id>` is listed with deletion date and actor.
  11. Click "Restore" action button on the course row.
  12. Assert Sonner success toast: *"Entity restored successfully"*.
  13. Assert course disappears from "Deleted Items" tab and appears in "Restored History" tab (`#tab-history`).
  14. Navigate back to `/admin/courses`.
  15. Assert course `PH4_REC_CRS_<id>` reappears in active courses grid with original title and code.
- **Expected Results**:
  - Step 6: Course disappears from active courses table.
  - Step 10: Course appears in Recovery Center table.
  - Step 12: Success toast confirms restoration.
  - Step 13: Item moves to Restored History.
  - Step 15: Course returns to active courses grid.
- **API Validation**:
  - Soft Delete Call: `DELETE /api/admin/courses/{id}` -> `200 OK` (sets `deleted_at = timestamp`)
  - Recovery Listing: `GET /api/admin/recovery-center?type=course` -> Returns JSON containing deleted course ID.
  - Restore Call: `POST /api/admin/recovery-center/{id}/restore` -> `200 OK` (sets `deleted_at = null`)
  - Active Listing: `GET /api/admin/courses` -> Returns course in active array.
- **UI Validation**:
  - Page Objects: `Courses.java`, `RecoveryCenter.java`, `ToastUtils.java`
  - Assertions: `toastUtils.captureToast()`, `coursesPage.isCoursePresent(name)`, `recoveryPage.isItemPresentInDeletedTab(name)`
- **Negative Scenarios**: Attempting to restore a course whose course code was reassigned to a new course while it was soft-deleted (Code collision conflict).
- **Boundary Scenarios**: Multiple rapid clicks on "Restore" button (ensuring idempotency; second click disabled).
- **Cleanup**: Delete the restored course and permanently purge from Recovery Center to keep staging clean.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**:
  - `indus.pageobjects.admin.Courses` (`createCourse()`, `deleteCourse()`, `isCoursePresent()`)
  - `indus.pageobjects.admin.RecoveryCenter` (`clickDeletedItemsTab()`, `clickRestoredHistoryTab()`)
  - `indus.utils.ToastUtils` (`captureToast()`)
- **Proposed New Components**:
  - New Test Class: `src/test/java/indus/tests/RecoveryCenterRestorationTest.java`
  - New Methods in `RecoveryCenter.java`: `restoreItemByName(String name)`, `isItemPresentInDeletedTab(String name)`
- **Recommended TestNG Group**: `{"Sanity", "Regression", "E2E", "P0"}`
- **Acceptance Criteria**:
  1. Course cleanly soft-deleted and removed from active grid.
  2. Course accurately indexed in Recovery Center.
  3. Restoration returns course to active grid with 100% attribute integrity.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-REC-01`
  - Backlog ID: `BL-P0-04`
  - Related Existing Tests: `recoveryCenter_Tabs_And_Type_Filters`, `courses_Delete_Course_Positive_Validation`

---

### Test Case: REC-002 — Soft-Delete User, Verify in Recovery Center, and Restore

- **Test Case ID**: `REC-002`
- **Test Case Title**: Complete Round-Trip Soft-Deletion and Restoration of User Entity
- **Priority**: `P0`
- **Test Type**: `UI / State Transition / E2E`
- **Portal Role**: `Admin`
- **Module**: `Users & Recovery Center`
- **Objective**: Verify that soft-deleting a user moves the record to Recovery Center, and restoring returns the user to the active users table with role assignments intact.
- **Business Risk**: Inability to restore an erroneously deleted employee, risking training certification records.
- **Preconditions**: Authenticated as Admin; synthetic user created (`PH4_REC_USR_<id>@indus.com`).
- **Test Data**:
  - Email: `"PH4_USR_" + System.currentTimeMillis() % 100000 + "@indus-testing.com"`
  - Name: `"Test Recovery User"`
- **Execution Steps**:
  1. Create synthetic user in `/admin/users`.
  2. Soft-delete user from User Grid action kebab.
  3. Assert user is absent from `/admin/users`.
  4. Navigate to `/admin/recovery-center` -> "Deleted Items" -> "Users" chip.
  5. Assert user email is present in table.
  6. Click "Restore".
  7. Assert success toast.
  8. Navigate back to `/admin/users` and assert user reappears in active list.
- **Expected Results**: User disappears from active table, appears in Recovery Center, restores, and returns to active list.
- **API Validation**: `POST /api/admin/recovery-center/{userId}/restore` -> `200 OK`
- **UI Validation**: Toast validation, presence in table grids.
- **Negative Scenarios**: Restoring user when their assigned Department or Circle has been deleted.
- **Boundary Scenarios**: Restoring user with pending verification status.
- **Cleanup**: Delete user permanently.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Users.java`, `RecoveryCenter.java`, `ToastUtils.java`.
- **Proposed New Components**: Method in `RecoveryCenterRestorationTest.java`.
- **Recommended TestNG Group**: `{"Sanity", "Regression", "E2E", "P0"}`
- **Acceptance Criteria**: Restored user returns to active users list with original role and email.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-REC-01`
  - Backlog ID: `BL-P0-04`
