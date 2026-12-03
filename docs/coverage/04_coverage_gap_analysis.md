# DETAILED COVERAGE GAP ANALYSIS
## Indus Towers ESH Training Portal Automation Architecture

**Document ID**: COV-GAP-004  
**Classification**: Enterprise Test Automation Specification  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Verified Against Repository Baseline  

---

## 1. Executive Summary

This document expands each identified automation gap from Phase 3 into an exhaustive, technical analysis across functional, security, and data integrity dimensions. It establishes the testing boundary conditions, positive paths, negative paths, failure modes, and verification criteria necessary for implementation-ready test specification authoring.

---

## 2. In-Depth Gap Analysis by Functional Area

### 2.1 GAP-A: Course Asset Upload & Content Management
- **Target Role**: Admin
- **Screen & Route**: `/admin/courses/{id}/content` (Course Content Manager)
- **Current Baseline**: `courses_Content_Manager_Navigation_Validation` verifies navigation to the content manager screen outline, but **zero multipart file upload or asset processing tests exist**.
- **Technical Failure Modes & Risk**:
  - Unchecked file formats leading to server-side execution of malicious scripts.
  - Timeout or UI freeze when uploading large SCORM packages (up to 500MB) without chunked upload or progress indication.
  - Orphaned asset references in database if the upload succeeds but metadata association fails.
- **Detailed Scenario Breakdown**:
  1. *Valid SCORM 1.2 / 2004 ZIP Upload*: Upload a valid standard SCORM package; assert upload progress reaches 100%, extraction succeeds, manifest `imsmanifest.xml` is parsed, and lesson launch URL is generated.
  2. *Valid MP4 Video Upload*: Upload standard H.264 MP4; assert thumbnail generation, duration calculation, and video preview player initialization.
  3. *Valid PDF Document Upload*: Upload training guide PDF; assert page count extraction and integrated PDF viewer preview.
  4. *Unsupported Extension Negative*: Attempt upload of `.exe`, `.sh`, `.php`, or `.docx`; assert client validation rejection with Sonner error: *"Unsupported file format"*.
  5. *Oversized File Boundary*: Attempt upload of file exceeding system cap (e.g., >500MB); assert pre-flight rejection before consuming server bandwidth.
  6. *Corrupted / Empty Archive*: Upload a 0-byte ZIP or a ZIP with corrupted headers; assert server-side unzip failure error message: *"Invalid or corrupted SCORM archive"*.
  7. *Asset Persistence Verification*: Refresh the browser page post-upload; assert asset remains bound to the course module.
  8. *Asset Deletion & Cleanup*: Delete the uploaded asset; verify confirmation prompt and ensure asset is removed from the content outline.

---

### 2.2 GAP-B: Bulk User CSV Ingestion & Parsing
- **Target Role**: Admin
- **Screen & Route**: `/admin/users` (Bulk Upload Modal Overlay)
- **Current Baseline**: `users_Bulk_Upload_Modal_Validation` verifies modal opening and template link visibility; **actual file upload, row parsing, error reporting, and database persistence are completely unautomated**.
- **Technical Failure Modes & Risk**:
  - Processing corrupt CSV rows without atomic rollback, leaving partial/corrupt user records in the system.
  - Uninformative generic error messages when foreign keys (Department, Designation, Circle) do not exist in master tables.
  - High concurrency deadlocks during large batch ingestion (1,000+ users).
- **Detailed Scenario Breakdown**:
  1. *Valid Multi-Row CSV Ingestion*: Upload CSV with 10 synthetic users with valid emails, mobile numbers, existing Department, Designation, and Circle; assert success toast, progress bar completion, and verify all 10 users appear in the active user table.
  2. *Missing Mandatory Headers*: Upload CSV missing `Email` or `Designation` columns; assert immediate parsing error: *"Invalid CSV schema: Mandatory column missing"*.
  3. *Invalid Email Format Rows*: Upload CSV where row 3 has an invalid email format (`user@domain`); assert partial failure reporting row 3 with specific validation reason.
  4. *Duplicate Email Collision*: Upload CSV containing emails that already exist in the database; assert collision detection and informative duplicate conflict alert.
  5. *Invalid Foreign Key Values*: Upload CSV with non-existent Department name; assert validation failure: *"Department 'Operations-Invalid' does not exist"*.
  6. *Malformed Delimiters & Empty File*: Upload 0-byte CSV or CSV with semicolons instead of commas; assert malformed file rejection.
  7. *Error Report Download*: When partial ingestion occurs, click "Download Error Report"; assert error CSV downloads with original rows plus an appended `Failure Reason` column.
  8. *Database Persistence*: Query or UI-search for newly ingested users to verify all mapped attributes (Phone, Designation, Role) are accurately persisted.

---

### 2.3 GAP-C: Recovery Center End-to-End Restoration
- **Target Role**: Admin, SuperAdmin
- **Screen & Route**: `/admin/recovery-center`, `/super-admin/recovery-center`
- **Current Baseline**: `recoveryCenter_Tabs_And_Type_Filters` and `superAdmin_RecoveryCenter_Validation` verify tabs and filter chips; **the full restoration lifecycle ("Delete -> Recovery Center -> Restore -> Verify Active") is completely unautomated**.
- **Technical Failure Modes & Risk**:
  - Restoring an entity whose unique name was reassigned while it was soft-deleted, creating database unique constraint violations.
  - Permanent data loss if soft-deleted items fail to transition to active status or lose relational dependencies.
- **Detailed Scenario Breakdown**:
  1. *Course Soft-Deletion & Recovery Ingestion*: Delete a uniquely named course (`PH4_REC_COURSE_<id>`); assert toast confirmation; navigate to Recovery Center -> Deleted Items tab; assert course is listed with correct deletion timestamp and actor.
  2. *Course Restoration & Master Reappearance*: Click "Restore" button on the deleted course; assert success toast: *"Entity restored successfully"*; navigate to `/admin/courses`; assert course reappears in active courses grid with all modules intact.
  3. *User Soft-Deletion & Restoration*: Soft-delete a user; verify presence in Recovery Center; restore user; verify user returns to `/admin/users` with "Active" status and original role assignments.
  4. *Taxonomy Soft-Deletion & Restoration*: Soft-delete a Designation; verify in Recovery Center; restore and confirm availability in Add User dropdowns.
  5. *Duplicate Entity Name Conflict during Restoration*: Create entity A -> Delete A -> Create new entity with same name A -> Attempt to restore deleted A; assert 409 conflict: *"An active entity with this name already exists"*.
  6. *Parent-Child Dependency Behavior*: Attempt restoring a Site whose parent Circle was permanently deleted; assert dependency validation blocker.

---

### 2.4 GAP-D: Assessment Authoring & Lifecycle Boundaries
- **Target Role**: Admin
- **Screen & Route**: `/admin/assessments`
- **Current Baseline**: `assessments_Min_10_Questions_Policy_Negative_Validation` verifies policy blocking <10 questions.
- **Special Architectural Boundary**:
  > [!IMPORTANT]
  > **Learner Assessment Execution is Exclusively Mobile**:
  > As established in Phase 3, the web application does NOT support learner assessment taking. Learner assessment completion, timer countdowns, and mobile answer submissions belong to Mobile/Appium automation or direct Backend/API integration.
  > Therefore, Web Automation focuses strictly on **Admin Assessment Configuration, Scoring Rules, and Boundary Constraints**.
- **Detailed Scenario Breakdown (Web Admin)**:
  1. *Passing Score Boundary Values*:
     - Input `-1%`: Assert validation error: *"Passing score must be between 0 and 100"*.
     - Input `0%`: Assert acceptable boundary (valid zero threshold).
     - Input `1%` & `99%`: Assert valid intermediate scores.
     - Input `100%`: Assert valid upper boundary.
     - Input `101%`: Assert validation error: *"Passing score cannot exceed 100%"*.
  2. *Question Pool Thresholds*:
     - Attempt saving assessment with 9 questions: Blocked (verified existing).
     - Save assessment with exactly 10 questions: Valid minimum boundary.
     - Save assessment with maximum allowed questions (e.g., 100 questions): Valid upper boundary.
  3. *Time Limit Boundary*: Input `0 mins` or negative duration; assert validation constraint requiring minimum duration (e.g., >= 5 minutes).
  4. *Randomized Question Order Toggle*: Enable "Randomize Questions"; verify persistence in assessment details.

---

### 2.5 GAP-E: Event Management Lifecycle
- **Target Role**: Admin, Manager
- **Screen & Route**: `/admin/events`, `/manager/events`
- **Current Baseline**: `events_Calendar_And_Create_Event_Modal` verifies calendar view toggle and modal opening.
- **Detailed Scenario Breakdown**:
  1. *Positive Event Creation*: Fill Event Title, Category ("Webinar"), Start Date/Time, End Date/Time, Meeting Link; submit and assert toast success and calendar card appearance.
  2. *Event Editing*: Open existing event; update start time; assert calendar event moves to new timeslot.
  3. *Event Cancellation*: Cancel event with cancellation reason; assert event card updates to "Cancelled" status badge and attendees receive notification.
  4. *Date Logic Validation*: Select End Date earlier than Start Date; assert validation prompt: *"End date must be after start date"*.
  5. *Past Date Restriction*: Attempt creating an event in the past; assert restriction or warning prompt.

---

### 2.6 GAP-F: Advanced Multi-Predicate User Filtering
- **Target Role**: Admin
- **Screen & Route**: `/admin/users`
- **Current Baseline**: Single tab filtering (`All`, `Active`, `Inactive`) verified.
- **Detailed Scenario Breakdown**:
  1. *Multi-Filter Conjunction (AND Logic)*: Filter by `Role = Manager` AND `Department = Operations` AND `Circle = Delhi`; assert table updates to show only records satisfying all 3 conditions.
  2. *Search Combined with Filters*: Apply `Department = Operations` filter and search for `"Sharma"`; assert only Operations users matching the search string are returned.
  3. *Filter Reset / Clear All*: Click "Clear Filters"; assert grid resets to show all active users with search query cleared.
  4. *Zero Match Handling*: Apply filter combination matching no users; assert empty state placeholder: *"No users found matching selected criteria"*.

---

### 2.7 GAP-G: Data Export Content Verification
- **Target Role**: Admin, SuperAdmin
- **Screen & Route**: `/admin/reports`, `/admin/users`, `/super-admin/activity-log`
- **Current Baseline**: Export buttons exist and are clickable; **downloaded file existence, filename conventions, and row/column data integrity on disk are unautomated**.
- **Detailed Scenario Breakdown**:
  1. *Compliance Reports CSV Export*: Click "Export CSV"; verify file downloaded to local download directory; parse CSV headers (`User ID`, `Name`, `Course`, `Status`, `Score`, `Completion Date`); verify row count matches web table row count.
  2. *Users List Excel (.xlsx) Export*: Click "Export Excel"; read workbook using Apache POI; verify sheet names, columns, and verify email addresses match active users.
  3. *Activity Log Export*: Export audit log; verify timestamp format, actor email, and audit action strings match the filtered UI view.

---

### 2.8 GAP-H: Input Text Length Boundaries
- **Target Role**: Admin, SuperAdmin
- **Detailed Boundary Specifications**:

| Field Name | Proposed Max Length | Below Max (-1) | Exact Max | Above Max (+1) Expected Behavior |
| :--- | :---: | :---: | :---: | :--- |
| **Course Title** | **255 characters** | 254 chars (Valid) | 255 chars (Valid) | Truncated at 255 or blocked with error: *"Course title cannot exceed 255 characters"* |
| **Question Text** | **1000 characters** | 999 chars (Valid) | 1000 chars (Valid) | Character counter turns red; submit blocked or truncated at 1000 |
| **Group Name** | **100 characters** | 99 chars (Valid) | 100 chars (Valid) | Truncated at 100 or validation message displayed |
| **Ticket Description**| **2000 characters** | 1999 chars (Valid) | 2000 chars (Valid) | Truncated at 2000 or validation prompt |
| **Department Title** | **80 characters** | 79 chars (Valid) | 80 chars (Valid) | **Already Verified** in `department_Length_Boundary_Validation` |

---

### 2.9 GAP-I: REST Assured Functional API Automation
- **Target Role**: API / Backend Service Testing
- **Current Baseline**: Only 3 basic health check tests in `ApiHealthCheckTest.java` (status code, security headers, latency).
- **Backend Contract Confirmation Requirement**:
  > [!NOTE]
  > The API endpoints listed below represent standard REST conventions observed in modern web architectures. Where endpoints have not been verified via OpenAPI/Swagger documentation, they are explicitly tagged `[REQUIRES CONTRACT CONFIRMATION]`.
- **Target API Endpoints for Automation**:
  1. `POST /api/auth/login` `[REQUIRES CONTRACT CONFIRMATION]`: Payload with email/password; assert HTTP 200, JWT access token, refresh token, user role.
  2. `POST /api/auth/otp/verify` `[REQUIRES CONTRACT CONFIRMATION]`: 2FA OTP verification; assert session cookie / Bearer token.
  3. `POST /api/auth/refresh` `[REQUIRES CONTRACT CONFIRMATION]`: Refresh token rotation; assert new valid access token.
  4. `GET /api/admin/departments` `[REQUIRES CONTRACT CONFIRMATION]`: Assert HTTP 200, JSON array schema, pagination headers.
  5. `POST /api/admin/departments` `[REQUIRES CONTRACT CONFIRMATION]`: Create department via JSON payload; assert HTTP 201 Created and response payload.
  6. `DELETE /api/admin/departments/{id}` `[REQUIRES CONTRACT CONFIRMATION]`: Soft delete department; assert HTTP 200/204.
  7. `POST /api/admin/users/bulk` `[REQUIRES CONTRACT CONFIRMATION]`: Multipart POST with CSV; assert HTTP 200, ingestion summary JSON.
  8. `RBAC API Validation`: Call SuperAdmin endpoints using Admin or Manager Bearer tokens; assert HTTP 403 Forbidden.
