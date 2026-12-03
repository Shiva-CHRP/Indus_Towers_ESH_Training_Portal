# TEST SPECIFICATION: BULK USER CSV INGESTION & PARSING
## Priority P1: Core High-Volume Operational Ingestion

**Document ID**: SPEC-P1-002  
**Module**: User Management & Bulk Data Import  
**Portal Role**: Admin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & CSV Ingestion Workflow

The Bulk User Ingestion feature enables administrators to onboard hundreds of field engineers simultaneously. This specification tests the end-to-end import pipeline, parsing engine, validation rules, partial failure handling, and error reporting.

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Admin User
    participant UI as Bulk Upload Modal (/admin/users)
    participant Parser as Ingestion Engine / Multipart API
    participant DB as User Database
    participant Storage as Error Report Generator

    Admin->>UI: Select CSV File & Click "Upload and Ingest"
    UI->>Parser: POST multipart/form-data (/api/admin/users/bulk)
    Parser->>Parser: Validate CSV Headers (Email, Name, Role, Dept, Circle)
    alt Headers Invalid
        Parser-->>UI: 400 Bad Request ("Missing Mandatory Column: Circle")
        UI-->>Admin: Display Red Error Banner
    else Headers Valid
        loop For Each CSV Row
            Parser->>Parser: Validate Row Syntax & Foreign Keys
            alt Row Valid
                Parser->>DB: Insert User Record (Status: Pending/Active)
            else Row Invalid (e.g. Bad Email format)
                Parser->>Storage: Log Row Failure & Reason to Error CSV
            end
        end
        Parser-->>UI: 200 OK (Total: 10, Success: 8, Failed: 2, ErrorReportURL)
        UI-->>Admin: Display Ingestion Summary & "Download Error Report" Link
    end
```

---

## 2. Detailed Test Specifications

### Test Case: CSV-001 — Valid Multi-User CSV Bulk Ingestion & Database Persistence

- **Test Case ID**: `CSV-001`
- **Test Case Title**: Verify Successful Bulk Ingestion of 10 Users via Valid CSV and Persistence in User Grid
- **Priority**: `P1`
- **Test Type**: `UI / Multipart Upload / E2E`
- **Portal Role**: `Admin`
- **Module**: `User Management`
- **Objective**: Ensure that a well-formatted CSV with 10 synthetic user rows is parsed, uploaded, ingested without errors, and all users appear in `/admin/users`.
- **Business Risk**: Blocked enterprise user onboarding, delaying compliance training rollout for new hires.
- **Preconditions**: Authenticated as Admin; synthetic CSV generated with 10 unique users.
- **Test Data**:
  - Fixture: `src/test/resources/fixtures/valid_users_10.csv`
  - Columns: `FirstName,LastName,Email,Phone,Role,Department,Designation,Circle`
  - Dynamic Generation: Suffix timestamps appended to emails (`ph4_user_<timestamp>_1@indus.com`).
- **Execution Steps**:
  1. Navigate to `/admin/users`.
  2. Click "Bulk Upload" button.
  3. Wait for Bulk Upload modal overlay to appear.
  4. Upload `valid_users_10.csv` into file dropzone (`input[type='file']`).
  5. Assert filename displays in dropzone.
  6. Click "Start Ingestion" button.
  7. Wait for ingestion progress bar to reach 100%.
  8. Assert Sonner success toast: *"10 users ingested successfully"*.
  9. Assert summary modal displays: `Total Rows: 10 | Succeeded: 10 | Failed: 0`.
  10. Close modal; refresh user grid; search for newly ingested user emails; assert active presence.
- **Expected Results**:
  - Ingestion progress reaches 100%.
  - 10 users created and searchable in `/admin/users`.
  - Zero row failures reported.
- **API Validation**:
  - Multipart POST: `/api/admin/users/bulk` `[REQUIRES CONTRACT CONFIRMATION]`
  - Response: `{"total": 10, "success": 10, "failed": 0, "errors": []}`
- **UI Validation**:
  - Page Object: `Users.java`
  - Elements: `bulkUploadModal`, `fileInput`, `btnStartIngest`, `progressBar`
- **Negative Scenarios**: Cover in `CSV-002` and `CSV-003`.
- **Boundary Scenarios**: Ingesting a single-row CSV (valid minimum batch); 100-row CSV (large batch performance check).
- **Cleanup**: Bulk deactivate/delete created synthetic users.
- **Automation Feasibility**: `Fully Automatable` (Selenium file upload via `sendKeys(absolutePath)`).
- **Existing Framework Reuse**:
  - `indus.pageobjects.admin.Users` (`clickBulkUpload()`)
  - `indus.utils.ToastUtils` (`captureToast()`)
- **Proposed New Components**:
  - Test Class: `src/test/java/indus/tests/BulkUserIngestionTest.java`
  - Methods in `Users.java`: `uploadCsvFile(String path)`, `getIngestionSummary()`
  - Fixture Utility: `src/test/java/indus/utils/CsvTestFixtureGenerator.java`
- **Recommended TestNG Group**: `{"Sanity", "Regression", "E2E", "P1"}`
- **Acceptance Criteria**:
  1. All 10 users successfully ingested.
  2. Summary modal reports 10/10 success.
  3. Ingested users display in UI with accurate attributes.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-CSV-01`
  - Backlog ID: `BL-P1-02`
  - Related Existing Tests: `users_Bulk_Upload_Modal_Validation`, `users_Add_User_Positive`

---

### Test Case: CSV-002 — Rejection of CSV with Missing Mandatory Header Columns

- **Test Case ID**: `CSV-002`
- **Test Case Title**: Verify Bulk Upload Rejects CSV with Missing Mandatory Columns and Aborts Ingestion
- **Priority**: `P1`
- **Test Type**: `UI / Negative / Schema Validation`
- **Portal Role**: `Admin`
- **Module**: `User Management`
- **Objective**: Ensure the CSV pre-flight parsing parser rejects files missing mandatory columns (e.g. `Email` or `Circle`) before corrupting database records.
- **Business Risk**: Incomplete records created without mandatory relational foreign keys.
- **Preconditions**: Authenticated as Admin on `/admin/users`.
- **Test Data**: Fixture: `src/test/resources/fixtures/missing_headers_users.csv` (lacks `Email` column).
- **Execution Steps**:
  1. Open Bulk Upload modal.
  2. Attach `missing_headers_users.csv`.
  3. Click "Start Ingestion".
  4. Assert parsing error banner appears.
  5. Assert Sonner error toast: *"Invalid CSV: Mandatory column 'Email' is missing"*.
  6. Assert database record count is unchanged.
- **Expected Results**: Ingestion aborted; explanatory schema error displayed; zero database writes.
- **API Validation**: Status: `400 Bad Request` `[REQUIRES CONTRACT CONFIRMATION]`.
- **UI Validation**: Error banner displayed in modal; Submit button disabled.
- **Negative Scenarios**: Empty file (0 bytes), CSV with trailing malformed commas.
- **Boundary Scenarios**: CSV with extra unknown columns (should ignore or warn, not crash).
- **Cleanup**: Close modal.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Users.java`, `ToastUtils.java`.
- **Proposed New Components**: Method in `BulkUserIngestionTest.java`.
- **Recommended TestNG Group**: `{"Regression", "Negative", "P1"}`
- **Acceptance Criteria**: Pre-flight validation blocks ingestion on schema mismatch.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-CSV-01`
  - Backlog ID: `BL-P1-02`
