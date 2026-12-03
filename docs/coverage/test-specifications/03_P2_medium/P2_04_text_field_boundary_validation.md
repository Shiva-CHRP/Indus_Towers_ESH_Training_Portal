# TEST SPECIFICATION: TEXT FIELD LENGTH BOUNDARY ENFORCEMENT
## Priority P2: Form Validation & Input Length Boundaries

**Document ID**: SPEC-P2-004  
**Module**: Input Fields Across Courses, Question Bank, and Group Master  
**Portal Role**: Admin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Boundary Values

While `AdminPortalTest` has validated the 80-character boundary for Department titles, several primary text fields across the portal require rigorous input boundary testing:
1. **Course Title**: Maximum 255 characters
2. **Question Text**: Maximum 1000 characters
3. **Group Name**: Maximum 100 characters

---

## 2. Detailed Test Specifications

### Test Case: BND-001 — Course Title 255-Character Boundary Enforcement

- **Test Case ID**: `BND-001`
- **Test Case Title**: Verify Course Title Field Boundary Enforcement at 254, 255, and 256 Characters
- **Priority**: `P2`
- **Test Type**: `UI / Boundary / Validation`
- **Portal Role**: `Admin`
- **Module**: `Courses`
- **Objective**: Ensure the Course Title field accepts up to 255 characters and truncates or rejects strings exceeding 255 characters.
- **Business Risk**: Database column overflow exceptions (`Data truncation: Data too long for column 'title'`) causing 500 Internal Server Errors.
- **Preconditions**: Authenticated as Admin on `/admin/courses`.
- **Test Data**:
  - Valid Boundary (-1): 254 characters ("A" x 254)
  - Exact Boundary: 255 characters ("B" x 255)
  - Above Boundary (+1): 256 characters ("C" x 256)
- **Execution Steps**:
  1. Navigate to `/admin/courses` -> Click "Create Course".
  2. Input 254 characters into Course Title; assert accepted without error.
  3. Input 255 characters into Course Title; assert accepted without error.
  4. Attempt inputting 256 characters into Course Title.
  5. Assert input field truncates value at 255 characters (HTML `maxlength="255"`) OR displays validation error: *"Course title cannot exceed 255 characters"*.
- **Expected Results**: Field strictly caps input at 255 characters or displays validation message.
- **API Validation**: `POST /api/admin/courses` with 256 chars returns `400 Bad Request`.
- **UI Validation**: `input.getAttribute("value").length() <= 255`.
- **Negative Scenarios**: Empty string, whitespace-only title.
- **Boundary Scenarios**: 254, 255, 256 characters.
- **Cleanup**: Close modal without saving.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Courses.java`, `WaitUtils.java`.
- **Proposed New Components**: Test class `FieldBoundaryTest.java`.
- **Recommended TestNG Group**: `{"Regression", "Boundary", "P2"}`
- **Acceptance Criteria**: Max length 255 enforced cleanly without server crash.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-BND-01`
  - Backlog ID: `BL-P2-04`
  - Related Existing Tests: `department_Length_Boundary_Validation`

---

### Test Case: BND-002 — Question Text 1000-Character Boundary Enforcement

- **Test Case ID**: `BND-002`
- **Test Case Title**: Verify Question Text Area Boundary Enforcement at 1000 Characters
- **Priority**: `P2`
- **Test Type**: `UI / Boundary / Validation`
- **Portal Role**: `Admin`
- **Module**: `Question Bank`
- **Objective**: Ensure the Question Text input area accommodates comprehensive scenario questions up to 1000 characters while preventing overflow beyond 1000.
- **Business Risk**: Truncated questions causing misleading assessments for learners.
- **Preconditions**: Create Question modal open in `/admin/question-bank`.
- **Test Data**: String lengths: 999, 1000, 1001 characters.
- **Execution Steps**:
  1. Open Create Question modal.
  2. Enter 1000 characters into Question Text area.
  3. Assert character counter reads `1000 / 1000`.
  4. Attempt typing additional character (1001).
  5. Assert additional character is rejected or character counter turns red indicating limit exceeded.
- **Expected Results**: Text area strictly limits input to 1000 characters.
- **API Validation**: `POST /api/admin/question-bank` with 1001 chars returns `400 Bad Request`.
- **UI Validation**: Character counter UI feedback, `maxlength="1000"` enforcement.
- **Negative Scenarios**: Submitting empty question text.
- **Boundary Scenarios**: 999, 1000, 1001 characters.
- **Cleanup**: Close modal.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `QuestionBank.java`.
- **Proposed New Components**: Method in `FieldBoundaryTest.java`.
- **Recommended TestNG Group**: `{"Regression", "Boundary", "P2"}`
- **Acceptance Criteria**: Character counter and input limit capped at 1000.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-BND-01`
  - Backlog ID: `BL-P2-04`
