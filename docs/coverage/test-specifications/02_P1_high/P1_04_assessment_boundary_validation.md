# TEST SPECIFICATION: ASSESSMENT BOUNDARY & SCORING RULES
## Priority P1: Core Academic Governance & Boundary Validation

**Document ID**: SPEC-P1-004  
**Module**: Assessments & Question Bank  
**Portal Role**: Admin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Architectural Boundary Note

> [!IMPORTANT]
> **Learner Assessment Execution Boundary**:  
> In accordance with findings in Phase 3, **Learner assessment taking, quiz submission, and timer countdown are exclusively available on the Mobile Companion App**.
> This test specification focuses strictly on the **Admin Assessment Configuration Engine**, ensuring policy enforcement on passing score percentages, question pool thresholds, and assessment durations.

---

## 2. Detailed Test Specifications

### Test Case: ASSESS-001 — Passing Score Percentage Boundary Enforcement

- **Test Case ID**: `ASSESS-001`
- **Test Case Title**: Verify Validation Constraints on Assessment Passing Score Boundaries (-1%, 0%, 100%, 101%)
- **Priority**: `P1`
- **Test Type**: `UI / Boundary / Validation`
- **Portal Role**: `Admin`
- **Module**: `Assessments`
- **Objective**: Ensure that the passing score field strictly enforces the valid boundary range `[0, 100]`, blocking negative numbers and values above 100%.
- **Business Risk**: Unattainable pass criteria (>100%) or unearned certifications (negative passing thresholds).
- **Preconditions**: Authenticated as Admin on `/admin/assessments`.
- **Test Data**:
  - Valid Assessment POJO: `AssessmentData` (`assessmentsData.json`)
  - Boundary Inputs: `-1`, `0`, `50`, `100`, `101`
- **Execution Steps**:
  1. Navigate to `/admin/assessments`.
  2. Click "Create Assessment" button.
  3. Enter valid Title, Duration (30 mins), and select 10 questions.
  4. Test Below-Minimum Boundary (-1):
     - Enter `-1` in Passing Score input.
     - Click "Save Assessment".
     - Assert validation error: *"Passing score must be between 0 and 100"*.
     - Assert assessment is NOT saved.
  5. Test Above-Maximum Boundary (101):
     - Enter `101` in Passing Score input.
     - Click "Save Assessment".
     - Assert validation error: *"Passing score cannot exceed 100%"*.
  6. Test Valid Lower Boundary (0):
     - Enter `0` in Passing Score input.
     - Click "Save Assessment".
     - Assert success toast: *"Assessment created successfully"*.
  7. Test Valid Upper Boundary (100):
     - Create another assessment with Passing Score `100`.
     - Click "Save Assessment".
     - Assert success toast: *"Assessment created successfully"*.
- **Expected Results**:
  - Inputs `-1` and `101` are blocked with client and server validation prompts.
  - Inputs `0` and `100` are accepted and persisted.
- **API Validation**:
  - Endpoint: `POST /api/admin/assessments` `[REQUIRES CONTRACT CONFIRMATION]`
  - Negative Payload (`"passing_score": -1`): Status `400 Bad Request`
  - Positive Payload (`"passing_score": 100`): Status `201 Created`
- **UI Validation**:
  - Page Object: `Assessments.java`
  - Error locator: `//span[contains(@class,'text-destructive')]`
- **Negative Scenarios**: Non-numeric inputs (`"abc"`), decimal values (`75.5%` - verify if allowed or rounded).
- **Boundary Scenarios**: Exact boundaries: `-1`, `0`, `100`, `101`.
- **Cleanup**: Delete created boundary test assessments.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**:
  - `indus.pageobjects.admin.Assessments` (`createAssessment()`)
  - `indus.utils.ToastUtils` (`captureToast()`)
- **Proposed New Components**:
  - Test Class: `src/test/java/indus/tests/AssessmentBoundaryTest.java`
  - Method in `Assessments.java`: `enterPassingScore(String score)`, `getPassingScoreError()`
- **Recommended TestNG Group**: `{"Sanity", "Regression", "Boundary", "P1"}`
- **Acceptance Criteria**:
  1. Scores <0 and >100 rejected.
  2. Scores 0 and 100 accepted.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-ASS-01`
  - Backlog ID: `BL-P1-04`
  - Related Existing Tests: `assessments_Min_10_Questions_Policy_Negative_Validation`

---

### Test Case: ASSESS-002 — Assessment Question Pool Upper & Lower Thresholds

- **Test Case ID**: `ASSESS-002`
- **Test Case Title**: Verify Enforcement of Minimum (10) and Maximum (100) Question Pool Thresholds
- **Priority**: `P1`
- **Test Type**: `UI / Boundary / Validation`
- **Portal Role**: `Admin`
- **Module**: `Assessments`
- **Objective**: Verify that assessments enforce the mandatory minimum policy of 10 questions and do not exceed the platform ceiling (e.g. 100 questions).
- **Business Risk**: Skewed evaluation validity if assessments are authored with insufficient questions.
- **Preconditions**: Question Bank contains at least 15 valid questions.
- **Test Data**: Question pool sizes: 9, 10, 100, 101.
- **Execution Steps**:
  1. Navigate to `/admin/assessments` -> Click "Create Assessment".
  2. Select exactly 9 questions from Question Bank pool.
  3. Attempt saving; assert save is disabled or blocked with policy error: *"Minimum 10 questions required"*.
  4. Select 1 additional question (total 10); assert save button becomes enabled.
  5. Save assessment; assert success toast.
- **Expected Results**: 9 questions blocked; 10 questions accepted.
- **API Validation**: `POST /api/admin/assessments` with 9 questions returns `422 Unprocessable Entity` or `400 Bad Request`.
- **UI Validation**: Save button `aria-disabled="true"` or disabled attribute present.
- **Negative Scenarios**: Deselecting questions after initial selection.
- **Boundary Scenarios**: Exactly 9 vs 10 questions.
- **Cleanup**: Delete test assessment.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Assessments.java`, `QuestionBank.java`.
- **Proposed New Components**: Method in `AssessmentBoundaryTest.java`.
- **Recommended TestNG Group**: `{"Regression", "Boundary", "P1"}`
- **Acceptance Criteria**: Minimum 10 question rule strictly enforced.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-ASS-01`
  - Backlog ID: `BL-P1-04`
