# TEST SPECIFICATION: COURSE ASSET UPLOAD & CONTENT MANAGEMENT
## Priority P1: Core Learning Management Asset Processing

**Document ID**: SPEC-P1-003  
**Module**: Courses & Course Content Manager  
**Portal Role**: Admin  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Course Asset Architecture

The Course Content Manager (`/admin/courses/{id}/content`) allows course authors to attach interactive SCORM e-learning modules, video lectures (MP4), and reference training documentation (PDF). This specification covers file type validation, upload progress handling, server extraction, media player initialization, and asset persistence.

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Course Author (Admin)
    participant UI as Content Manager UI
    participant Backend as Asset Processing Microservice
    participant S3 as Asset Storage (S3 / Blob)

    Admin->>UI: Select Module -> Click "Upload Asset"
    Admin->>UI: Choose File (SCORM ZIP / MP4 Video / PDF)
    UI->>Backend: Multipart POST /api/admin/courses/{id}/assets
    Backend->>Backend: MIME Type & Virus Scan
    alt Valid SCORM ZIP
        Backend->>Backend: Extract ZIP Archive & Parse imsmanifest.xml
        Backend->>S3: Upload Extracted Lesson Tree
        Backend-->>UI: 200 OK (LaunchURL, AssetID, ModuleState: Ready)
        UI-->>Admin: Display Green "SCORM Package Ready" Badge
    else Unsupported Extension (.exe, .sh)
        Backend-->>UI: 400 Bad Request ("Disallowed file extension")
        UI-->>Admin: Display Sonner Error Toast
    end
```

---

## 2. Detailed Test Specifications

### Test Case: ASSET-001 — SCORM 1.2 ZIP Package Upload & Manifest Parsing

- **Test Case ID**: `ASSET-001`
- **Test Case Title**: Verify Upload, Extraction, Manifest Parsing, and Association of SCORM 1.2 ZIP Package in Course Content Manager
- **Priority**: `P1`
- **Test Type**: `UI / Multipart Upload / Functional`
- **Portal Role**: `Admin`
- **Module**: `Courses & Content Manager`
- **Objective**: Ensure that a valid SCORM 1.2 ZIP package can be uploaded, extracted by the backend, its `imsmanifest.xml` parsed, and its entry-point launch file linked to the module.
- **Business Risk**: Field technicians receiving broken e-learning courses with unplayable SCORM content.
- **Preconditions**:
  1. Authenticated as Admin.
  2. Course created in `/admin/courses`.
  3. Course Content Manager screen loaded for this course.
- **Test Data**:
  - SCORM Fixture: `src/test/resources/fixtures/sample_scorm_12.zip` (Standard SCORM package containing `imsmanifest.xml` and HTML index).
- **Execution Steps**:
  1. Navigate to `/admin/courses`.
  2. Click Action Kebab on course -> Click "Content Manager".
  3. Wait for module structure tree to render.
  4. Click "Add Module Asset" -> Select "SCORM Package".
  5. In file upload input, attach `sample_scorm_12.zip`.
  6. Assert filename displays in modal.
  7. Click "Upload & Process".
  8. Wait for upload progress bar to transition from `Uploading...` to `Extracting...` to `Ready`.
  9. Assert Sonner success toast: *"SCORM package uploaded and verified successfully"*.
  10. Assert Module card displays badge: `"SCORM 1.2 Package"`.
  11. Refresh browser; verify asset remains bound to course module.
- **Expected Results**:
  - Step 8: Upload and extraction progress succeeds without timeout.
  - Step 9: Toast success confirms manifest parsing.
  - Step 10: SCORM package badge visible.
  - Step 11: Asset persists after page refresh.
- **API Validation**:
  - Endpoint: `POST /api/admin/courses/{id}/assets` `[REQUIRES CONTRACT CONFIRMATION]`
  - Headers: `Content-Type: multipart/form-data`
  - Expected Status: `200 OK`
  - Response: `{"asset_id": "...", "type": "scorm", "version": "1.2", "entry_point": "index.html", "status": "active"}`
- **UI Validation**:
  - Page Object: `Courses.java`
  - Elements: `btnContentManager`, `btnUploadAsset`, `fileDropzone`, `scormBadge`
- **Negative Scenarios**: Cover in `ASSET-003` (unsupported extensions).
- **Boundary Scenarios**: Uploading a 50MB SCORM package (network latency boundary).
- **Cleanup**: Delete test course and associated uploaded asset.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**:
  - `indus.pageobjects.admin.Courses` (`clickContentManager()`)
  - `indus.utils.WaitUtils` (`waitForVisibility()`, `waitForClickable()`)
  - `indus.utils.ToastUtils` (`captureToast()`)
- **Proposed New Components**:
  - Test Class: `src/test/java/indus/tests/CourseAssetUploadTest.java`
  - Methods in `Courses.java`: `uploadScormAsset(String filePath)`, `isScormAssetReady()`
- **Recommended TestNG Group**: `{"Sanity", "Regression", "P1"}`
- **Acceptance Criteria**:
  1. SCORM zip uploads and extracts cleanly.
  2. Launch entry point resolved.
  3. Asset persists across browser reloads.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-CRS-01`
  - Backlog ID: `BL-P1-03`
  - Related Existing Tests: `courses_Content_Manager_Navigation_Validation`

---

### Test Case: ASSET-002 — MP4 Video Training Asset Upload & Preview Initialization

- **Test Case ID**: `ASSET-002`
- **Test Case Title**: Verify Upload of MP4 Video Asset and HTML5 Video Preview Initialization
- **Priority**: `P1`
- **Test Type**: `UI / Multimedia Upload / Positive`
- **Portal Role**: `Admin`
- **Module**: `Courses & Content Manager`
- **Objective**: Ensure that an MP4 video file can be uploaded and rendered in an HTML5 video preview player within the course outline.
- **Business Risk**: Video lecture modules failing to load on learner companion apps.
- **Preconditions**: Course Content Manager loaded.
- **Test Data**: Fixture: `src/test/resources/fixtures/sample_lecture_720p.mp4` (~5MB test MP4).
- **Execution Steps**:
  1. In Course Content Manager, click "Add Module Asset" -> Select "Video Lecture".
  2. Attach `sample_lecture_720p.mp4`.
  3. Click "Upload".
  4. Wait for processing to complete.
  5. Assert Sonner success toast: *"Video uploaded successfully"*.
  6. Assert `<video>` tag renders in preview with `controls` attribute.
- **Expected Results**: Video uploads, encodes, and initializes preview player.
- **API Validation**: Multipart upload returns `{"type": "video", "mime": "video/mp4", "duration": 120}`.
- **UI Validation**: Preview video element present in DOM.
- **Negative Scenarios**: Uploading an audio-only MP3 in video slot.
- **Boundary Scenarios**: Max video file size boundary (>200MB check).
- **Cleanup**: Delete course.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Courses.java`, `ToastUtils.java`.
- **Proposed New Components**: Method in `CourseAssetUploadTest.java`.
- **Recommended TestNG Group**: `{"Regression", "P1"}`
- **Acceptance Criteria**: MP4 uploads and renders HTML5 preview.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-CRS-01`
  - Backlog ID: `BL-P1-03`

---

### Test Case: ASSET-003 — Rejection of Unsupported / Malicious File Formats

- **Test Case ID**: `ASSET-003`
- **Test Case Title**: Verify Course Content Manager Rejects Executable and Disallowed File Extensions
- **Priority**: `P1`
- **Test Type**: `UI / Security / Negative`
- **Portal Role**: `Admin`
- **Module**: `Courses & Content Manager`
- **Objective**: Ensure file upload controls prevent upload of `.exe`, `.sh`, `.bat`, or `.php` files.
- **Business Risk**: Remote Code Execution (RCE) vulnerability if arbitrary files are stored on server.
- **Preconditions**: Content Manager asset modal open.
- **Test Data**: Malicious test file: `malicious_script.sh` or `exploit.exe`.
- **Execution Steps**:
  1. Open Asset Upload modal.
  2. Attempt attaching `malicious_script.sh`.
  3. Assert file input validation prevents file acceptance or displays warning: *"Disallowed file type"*.
  4. If submit is clickable, click submit and assert Sonner error toast: *"Security alert: Executable file formats are not permitted"*.
- **Expected Results**: File upload blocked; error banner displayed; zero file saved on server.
- **API Validation**: Status: `400 Bad Request` or `415 Unsupported Media Type` `[REQUIRES CONTRACT CONFIRMATION]`.
- **UI Validation**: Error text displayed, submit button disabled.
- **Negative Scenarios**: Double extension file (`test.mp4.exe`).
- **Boundary Scenarios**: 0-byte file upload.
- **Cleanup**: Close modal.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Courses.java`, `ToastUtils.java`.
- **Proposed New Components**: Method in `CourseAssetUploadTest.java`.
- **Recommended TestNG Group**: `{"Security", "Regression", "P1"}`
- **Acceptance Criteria**: Disallowed extensions strictly rejected.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-CRS-01`
  - Backlog ID: `BL-P1-03`
