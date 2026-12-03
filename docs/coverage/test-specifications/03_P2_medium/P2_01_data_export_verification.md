# TEST SPECIFICATION: DATA EXPORT FILE INTEGRITY
## Priority P2: Medium Operational Data Assurance

**Document ID**: SPEC-P2-001  
**Module**: Reports, Users & Activity Log Data Export  
**Portal Role**: Admin, SuperAdmin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Export Verification Architecture

This specification validates the automated generation, download, and file-content verification of CSV and Excel (`.xlsx`) exports across Reports, User Management, and the SuperAdmin Activity Log. It verifies that downloaded files match the UI table data and maintain schema integrity.

---

## 2. Detailed Test Specifications

### Test Case: EXP-001 — Compliance Reports CSV Export File Integrity Verification

- **Test Case ID**: `EXP-001`
- **Test Case Title**: Verify Reports CSV Export File Existence, Filename Convention, Column Headers, and Row Count
- **Priority**: `P2`
- **Test Type**: `UI / File Download / Data Integrity`
- **Portal Role**: `Admin`
- **Module**: `Reports`
- **Objective**: Ensure clicking "Export CSV" on the compliance report screen downloads a valid CSV file to the local filesystem containing expected column headers and row counts matching the UI grid.
- **Business Risk**: Misleading compliance reporting to senior leadership due to corrupted or truncated data exports.
- **Preconditions**:
  1. Authenticated as Admin on `/admin/reports`.
  2. Browser download directory configured to known temporary test path (`target/downloads/`).
- **Test Data**:
  - Expected Headers: `User ID,Employee Name,Designation,Department,Circle,Course Name,Status,Score,Completion Date`
  - Filename Pattern: `Indus_Compliance_Report_*.csv`
- **Execution Steps**:
  1. Navigate to `/admin/reports`.
  2. Note total row count displayed in UI table (e.g. 25 rows).
  3. Click "Export CSV" button.
  4. Wait for file download to complete in `target/downloads/`.
  5. Assert file exists on disk.
  6. Assert filename matches naming convention `Indus_Compliance_Report_YYYYMMDD.csv`.
  7. Parse CSV file using Apache Commons CSV or OpenCSV.
  8. Assert header row matches expected columns exactly.
  9. Assert total data rows in CSV equals the UI table row count.
- **Expected Results**:
  - File downloads within 5 seconds.
  - File size > 0 bytes.
  - Headers and row counts match UI table state.
- **API Validation**: Direct export endpoint: `GET /api/admin/reports/export?format=csv` -> `200 OK`, `Content-Disposition: attachment`.
- **UI Validation**:
  - Page Object: `Reports.java`
  - Locator: `btnExportCsv` (`//button[contains(.,'Export CSV')]`)
- **Negative Scenarios**: Exporting when table has zero records (assert empty CSV with headers only, no crash).
- **Boundary Scenarios**: Exporting report with 5,000+ rows (large file streaming check).
- **Cleanup**: Delete downloaded CSV file from `target/downloads/`.
- **Automation Feasibility**: `Fully Automatable` (Selenium ChromeOptions download directory configuration + Java `Files.readAllLines()`).
- **Existing Framework Reuse**:
  - `indus.pageobjects.admin.Reports` (`clickExport()`)
  - `indus.utils.WebDriverFactory` (ChromeOptions download prefs)
- **Proposed New Components**:
  - New Test Class: `src/test/java/indus/tests/DataExportVerificationTest.java`
  - Utility: `src/test/java/indus/utils/FileDownloadValidator.java`
- **Recommended TestNG Group**: `{"Regression", "DataExport", "P2"}`
- **Acceptance Criteria**: Downloaded CSV file contains accurate headers, non-empty rows, and matches UI table.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-EXP-01`
  - Backlog ID: `BL-P2-01`
  - Related Existing Tests: `reports_Compliance_Summary_And_ClusterWise_Navigation`
