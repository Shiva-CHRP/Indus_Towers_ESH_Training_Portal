# TEST SPECIFICATION: ADVANCED MULTI-PREDICATE USER FILTERING
## Priority P2: Medium Operational Search & Filtering

**Document ID**: SPEC-P2-002  
**Module**: User Management Filtering & Search  
**Portal Role**: Admin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Filter Logic Architecture

The User Management screen (`/admin/users`) contains multiple filter dimensions (Role, Department, Designation, Circle, Status) and a text search bar. This specification tests the logical conjunction (AND) across multiple active filters, search string integration, and the "Clear All Filters" reset mechanism.

---

## 2. Detailed Test Specifications

### Test Case: FLT-001 — Multi-Predicate AND-Filtering Across Role, Department, and Circle

- **Test Case ID**: `FLT-001`
- **Test Case Title**: Verify User Grid Correctly Evaluates Multi-Predicate AND Logic Across Role, Department, and Circle
- **Priority**: `P2`
- **Test Type**: `UI / Functional / Search & Filter`
- **Portal Role**: `Admin`
- **Module**: `User Management`
- **Objective**: Ensure that applying multiple concurrent filters displays only users satisfying all selected criteria simultaneously.
- **Business Risk**: Misleading user audits or targeted training assignments due to broken query predicates.
- **Preconditions**: Staging database populated with diverse users across multiple roles, departments, and circles.
- **Test Data**:
  - Filter 1: `Role = "Manager"`
  - Filter 2: `Department = "Operations"`
  - Filter 3: `Circle = "Delhi"`
- **Execution Steps**:
  1. Navigate to `/admin/users`.
  2. Select `Role: Manager` from Role filter dropdown.
  3. Select `Department: Operations` from Department dropdown.
  4. Select `Circle: Delhi` from Circle dropdown.
  5. Wait for table rows to update.
  6. Assert all displayed rows have `Role == "Manager"`.
  7. Assert all displayed rows have `Department == "Operations"`.
  8. Assert all displayed rows have `Circle == "Delhi"`.
- **Expected Results**: Table displays only direct conjunction results; zero records from other circles/departments appear.
- **API Validation**: `GET /api/admin/users?role=Manager&department=Operations&circle=Delhi` -> Returns filtered array.
- **UI Validation**:
  - Page Object: `Users.java`
  - Assert table cells across all rendered rows.
- **Negative Scenarios**: Applying filter combination matching zero users; assert *"No users match selected filters"*.
- **Boundary Scenarios**: Selecting all available filter dimensions simultaneously.
- **Cleanup**: Click "Clear Filters".
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Users.java`, `WaitUtils.java`.
- **Proposed New Components**: Test method in `AdvancedUserFilteringTest.java`.
- **Recommended TestNG Group**: `{"Regression", "Filtering", "P2"}`
- **Acceptance Criteria**: Grid results strictly conform to all active filter criteria.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-FLT-01`
  - Backlog ID: `BL-P2-02`
  - Related Existing Tests: `users_Filter_Tabs_Validation`
