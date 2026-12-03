# TEST SPECIFICATION: EVENT MANAGEMENT LIFECYCLE
## Priority P2: Training Events & Calendar Workflows

**Document ID**: SPEC-P2-003  
**Module**: Training Events & Calendar  
**Portal Role**: Admin, Manager  
**Author**: Senior Enterprise Automation Architect  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Ready for Implementation (Phase 5)  

---

## 1. Scope & Event Calendar Architecture

The Events module (`/admin/events`, `/manager/events`) enables training coordinators to schedule webinars, safety drills, and classroom sessions. This specification validates the complete event lifecycle: scheduling, editing date/time, attendee association, cancellation with status badge updates, and date validation boundaries.

---

## 2. Detailed Test Specifications

### Test Case: EVT-001 — Training Event Scheduling, Editing, and Cancellation Lifecycle

- **Test Case ID**: `EVT-001`
- **Test Case Title**: Complete Lifecycle of Training Event: Creation, Timeslot Update, and Cancellation
- **Priority**: `P2`
- **Test Type**: `UI / State Transition / Lifecycle`
- **Portal Role**: `Admin`
- **Module**: `Events & Calendar`
- **Objective**: Verify that an admin can schedule a safety training event, update its meeting link and start time, and subsequently cancel it with an audit reason.
- **Business Risk**: Missed mandatory safety training sessions due to unsynchronized calendar events.
- **Preconditions**: Authenticated as Admin on `/admin/events`.
- **Test Data**:
  - Event POJO: `EventData` (`eventsData.json`)
  - Title: `"PH4_SAFETY_DRILL_" + System.currentTimeMillis() % 100000`
  - Category: `"Safety Webinar"`
  - Date: Future date (e.g. Current date + 5 days)
- **Execution Steps**:
  1. Navigate to `/admin/events`.
  2. Click "Create Event" button.
  3. Fill Event Title, Category, Start Date/Time, End Date/Time, Meeting Link.
  4. Click "Save Event".
  5. Assert Sonner success toast: *"Event scheduled successfully"*.
  6. Assert event card appears on the calendar grid.
  7. Click the event card -> Click "Edit Event".
  8. Update meeting link and title suffix to `_UPDATED`.
  9. Click "Save Changes".
  10. Assert toast success and verify updated title on calendar card.
  11. Click event card -> Click "Cancel Event".
  12. Enter cancellation reason: *"Rescheduling due to operational requirements"*; confirm cancellation.
  13. Assert event displays `"Cancelled"` status badge on calendar.
- **Expected Results**: Event created, updated, and cancelled cleanly with accurate status transitions.
- **API Validation**: `POST /api/admin/events` -> `201 Created`, `PUT /api/admin/events/{id}` -> `200 OK`, `DELETE /api/admin/events/{id}` -> `200 OK`.
- **UI Validation**:
  - Page Object: `Events.java`
  - Elements: `createEventModal`, `calendarGrid`, `eventCard`, `statusBadge`
- **Negative Scenarios**: Cover in `EVT-002` (date boundary logic).
- **Boundary Scenarios**: Event spanning midnight across 2 calendar dates.
- **Cleanup**: Delete test event from database/archive.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Events.java`, `ToastUtils.java`.
- **Proposed New Components**: Test class `EventLifecycleTest.java`.
- **Recommended TestNG Group**: `{"Sanity", "Regression", "P2"}`
- **Acceptance Criteria**: Full lifecycle transitions confirmed; status badge displays "Cancelled".
- **Traceability**:
  - Phase 3 Gap ID: `GAP-EVT-01`
  - Backlog ID: `BL-P2-03`
  - Related Existing Tests: `events_Calendar_And_Create_Event_Modal`

---

### Test Case: EVT-002 — Event Date Logic & Past-Date Selection Boundary Validation

- **Test Case ID**: `EVT-002`
- **Test Case Title**: Verify Event Date Logic Blocks End Date Earlier than Start Date and Rejects Past Dates
- **Priority**: `P2`
- **Test Type**: `UI / Boundary / Negative`
- **Portal Role**: `Admin`
- **Module**: `Events & Calendar`
- **Objective**: Ensure the event date picker prevents scheduling events in the past or selecting an end time earlier than the start time.
- **Business Risk**: Corrupted calendar timelines and invalid scheduling.
- **Preconditions**: Create Event modal open.
- **Test Data**:
  - Start Date: `Tomorrow at 10:00 AM`
  - Invalid End Date: `Tomorrow at 09:00 AM` (Earlier than start)
  - Past Date: `Yesterday at 10:00 AM`
- **Execution Steps**:
  1. Open Create Event modal.
  2. Select Start Date: Tomorrow 10:00 AM.
  3. Attempt selecting End Date: Tomorrow 09:00 AM.
  4. Assert date validation prompt: *"End time must be after start time"*.
  5. Attempt selecting Past Date in Start Date field.
  6. Assert past dates are disabled in date picker calendar widget.
- **Expected Results**: Invalid date sequences are blocked by form validation.
- **API Validation**: `POST /api/admin/events` with invalid dates returns `400 Bad Request`.
- **UI Validation**: Error text displayed, submit button disabled.
- **Negative Scenarios**: Submitting form with empty date fields.
- **Boundary Scenarios**: End time equal to Start time (0-minute duration).
- **Cleanup**: Close modal.
- **Automation Feasibility**: `Fully Automatable`.
- **Existing Framework Reuse**: `Events.java`.
- **Proposed New Components**: Method in `EventLifecycleTest.java`.
- **Recommended TestNG Group**: `{"Regression", "Boundary", "P2"}`
- **Acceptance Criteria**: Form prevents invalid chronological sequences.
- **Traceability**:
  - Phase 3 Gap ID: `GAP-EVT-01`
  - Backlog ID: `BL-P2-03`
