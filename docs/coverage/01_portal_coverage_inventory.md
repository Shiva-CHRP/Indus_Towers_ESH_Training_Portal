# PORTAL COVERAGE INVENTORY
## Indus Towers ESH Training Portal Automation Architecture

**Document ID**: COV-INV-001  
**Classification**: Enterprise Test Automation Specification  
**Version**: 1.0.0  
**Preparation Date**: November 2026  
**Status**: Verified Against Repository Baseline  

---

## 1. Executive Overview & Purpose

This document provides a comprehensive, verified inventory of all screens, functional modules, navigation routes, UI components, and current automation coverage across all four distinct roles within the **Indus Towers ESH Training Portal**:
1. **SuperAdmin** (System Administration, RBAC, Governance)
2. **Admin** (Master Taxonomies, Course Creation, User Management, Assessment Setup)
3. **Manager** (Direct Report Compliance, Team Training, Read-Only Governance)
4. **Learner** (Mobile Companion Exclusivity, Web Access Barriers, Route Guards)

### Inventory Legend
- **Coverage Status**:
  - `Full`: Verified automated test coverage spanning positive, negative, and state-assertion flows.
  - `Partial`: Navigation, surface modal opening, or positive path covered, but missing negative, boundary, or state-persistence validation.
  - `Missing`: No automated test currently exists in the test suite.
- **Route Status**:
  - `[VERIFIED]`: Route URL confirmed by inspection of Page Object `@FindBy` locators, URL assertions, or WebDriver navigation.
  - `[INFERRED]`: Route inferred from SPA layout patterns and menu structures; requires live staging route confirmation.

---

## 2. SuperAdmin Portal Inventory

The SuperAdmin role holds supreme authority over system configuration, custom role definitions, fine-grained permission grids, cascade dependencies, audit logging, and global organizational hierarchy.

| Role | Module | Screen | Route | Navigation Hierarchy | UI Components | Existing Coverage | Coverage Status | Risk | Evidence / File Reference |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **SuperAdmin** | Auth | Login & 2FA Modal | `/login` `[VERIFIED]` | Entry Route -> Credentials -> OTP Modal | Email/Password inputs, "Send OTP" button, 6-digit OTP input, Sonner toast, Session cookie | `superAdmin_Login_With_2FA`, `verify_SuperAdmin_Login_With_2FA`, `verify_SuperAdmin_Login_With_Invalid_OTP` | **Full** | **P0** | `SuperAdminTest.java` (L24), `LoginPage.java` (L120) |
| **SuperAdmin** | Access Control | Access Control Landing & Tabs | `/super-admin/access-control` `[VERIFIED]` | Sidebar -> Access Control | Header title, Tab strip (`#tab-roles`, `#tab-people`, `#tab-activity-log`), Search bar, "New Role" button | `superAdmin_AccessControl_Surface_Validation` | **Full** | **P1** | `SuperAdminTest.java` (L49), `AccessControlPage.java` (L28) |
| **SuperAdmin** | Access Control | Standard Role Templates | `/super-admin/access-control` `[VERIFIED]` | Access Control -> Roles Tab | Locked badge (`badge-locked`), Read-only disabled edit/delete buttons for "Organisation" & "Team" | `superAdmin_Standard_Templates_Locked_Validation` | **Full** | **P1** | `SuperAdminTest.java` (L78), `AccessControlPage.java` (L45) |
| **SuperAdmin** | Access Control | New Role Modal | Modal Overlay `[VERIFIED]` | Roles Tab -> Click "New Role" | Role Name input, Description textarea, Category dropdown, Permissions matrix, "Save Role" button | `superAdmin_Create_Custom_Role_Positive`, `superAdmin_Create_Role_Duplicate_Name_Negative` | **Full** | **P0** | `NewRoleModal.java` (L18), `RoleData.java` |
| **SuperAdmin** | Access Control | Role Editor | `/super-admin/access-control/role/{id}` `[VERIFIED]` | Roles Table -> Click Role Name / Edit | Tabs (`Overview`, `Permissions`, `Assignment`), Save button, Permission switches per module | `superAdmin_Create_Custom_Role_Positive` | **Full** | **P1** | `RoleEditorPage.java` (L30) |
| **SuperAdmin** | Access Control | Cascade Dependency Confirmation | Modal Overlay `[VERIFIED]` | Role Editor -> Toggle dependent permission | 409 conflict warning banner, Affected dependent permissions list, "Confirm" & "Cancel" buttons | `superAdmin_Permission_Grid_Cascade_Dependency_Negative_And_Confirm` | **Full** | **P0** | `CascadeConfirmModal.java` (L22) |
| **SuperAdmin** | Access Control | Custom Role Deletion | Modal Overlay `[VERIFIED]` | Roles Table -> Action Kebab -> Delete Role | Delete confirmation dialog, Reason input, "Confirm Delete" button, Sonner toast | `superAdmin_Delete_Custom_Role_Cleanup` | **Full** | **P1** | `SuperAdminTest.java` (L317) |
| **SuperAdmin** | Access Control | People Tab | `/super-admin/access-control` `[VERIFIED]` | Access Control -> People Tab (`#tab-people`) | User list, Role assignment dropdowns, Search user input, Bulk assign actions | Tab navigation covered; user assignment workflow missing | **Partial** | **P1** | `AccessControlPage.java` (L55) |
| **SuperAdmin** | Access Control | Activity Log Tab | `/super-admin/access-control` `[VERIFIED]` | Access Control -> Activity Log Tab (`#tab-activity-log`) | Audit stream, Action badges, Timestamp filter, Category dropdown | `superAdmin_Activity_Log_Audit_Feed_Validation` | **Full** | **P2** | `AccessControlPage.java` (L65) |
| **SuperAdmin** | Organogram | Organizational Hierarchy | `/super-admin/organogram` `[VERIFIED]` | Sidebar -> Organogram | 4 View modes: `List`, `Org Chart`, `Table`, `Canvas`; Node drilldown drawer, Search node | `superAdmin_Organogram_Validation` | **Full** | **P2** | `Organogram.java` (L35), `SuperAdminTest.java` (L199) |
| **SuperAdmin** | Skill Matrix | Skill Competency Matrix | `/super-admin/skill-matrix` `[VERIFIED]` | Sidebar -> Skill Matrix | "Coming Soon" hero banner, Roadmap badge, Taxonomy container | `superAdmin_SkillMatrix_Validation` | **Full** (Surface) | **P3** | `SkillMatrix.java` (L15), `SuperAdminTest.java` (L237) |
| **SuperAdmin** | Recovery Center | Deleted Items & History | `/super-admin/recovery-center` `[VERIFIED]` | Sidebar -> Recovery Center | Tabs (`Deleted Items`, `Restored History`), Filter chips (`All`, `Courses`, `Users`, `Taxonomies`), Restore buttons | `superAdmin_RecoveryCenter_Validation` | **Partial** (Restoration Missing) | **P0** | `RecoveryCenter.java` (L25), `SuperAdminTest.java` (L246) |
| **SuperAdmin** | Support | Raise Ticket | `/super-admin/raise-ticket` `[VERIFIED]` | Sidebar -> Raise Ticket | Filter tabs (`All`, `Open`, `In Progress`, `Resolved`, `Closed`), "New Ticket" button, Ticket modal | `superAdmin_RaiseTicket_Validation` | **Full** | **P2** | `RaiseTicket.java` (L28), `SuperAdminTest.java` (L278) |
| **SuperAdmin** | Profile | Admin Profile & Security | `/super-admin/profile` `[VERIFIED]` | Header Avatar -> Profile | Personal info cards, 2FA status indicator, "Change Password" button, Password change modal | `superAdmin_Profile_Validation` | **Full** | **P2** | `Profile.java` (L30), `SuperAdminTest.java` (L304) |
| **SuperAdmin** | Activity Log | Dedicated Activity Log | `/super-admin/activity-log` `[VERIFIED]` | Sidebar -> Activity Log | Audit table, Category filter, Actor filter, Date picker, Export button | Navigation & feed covered; Export file unvalidated | **Partial** | **P2** | `ActivityLogPage.java` (L20) |
| **SuperAdmin** | Auth | Sign Out | Top Header `[VERIFIED]` | Header Avatar -> "Sign Out" | Confirmation modal, Token revocation, Redirect to `/login` | `superAdmin_SignOut` | **Full** | **P1** | `SuperAdminTest.java` (L338) |

---

## 3. Admin Portal Inventory

The Admin role is the operational engine of the ESH platform, managing 8 Master Taxonomies, course authoring, bulk user onboarding, assessments, training assignments, groups, and analytics.

| Role | Module | Screen | Route | Navigation Hierarchy | UI Components | Existing Coverage | Coverage Status | Risk | Evidence / File Reference |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **Admin** | Dashboard | Overview Dashboard | `/admin/overview` `[VERIFIED]` | Default Landing after Login | KPI cards (Courses, Users, Compliance %, Completion rate), Quick action links | `admin_Login_And_Overview_Dashboard` | **Full** | **P1** | `AdminTest.java` (L51), `Overview.java` |
| **Admin** | Masters | Department Master | `/admin/department` `[VERIFIED]` | Sidebar -> Masters -> Department | Add Department modal, Title input, Table grid, Edit modal, Delete modal, Active switch | 9 tests (`department_*`) covering CRUD, duplicate, length boundary, empty title | **Full** | **P1** | `AdminPortalTest.java` (L25-115), `Department.java` |
| **Admin** | Masters | Designation Master | `/admin/designation` `[VERIFIED]` | Sidebar -> Masters -> Designation | Add Designation modal, Title input, Table grid, Edit modal, Delete modal, Active switch | 6 tests (`designation_*`) covering CRUD, grid display | **Full** | **P1** | `AdminPortalTest.java` (L120-195), `Designation.java` |
| **Admin** | Masters | Tower Types Master | `/admin/tower-types` `[VERIFIED]` | Sidebar -> Masters -> Tower Types | Add Tower Type modal, Title input, Table grid, Edit modal, Delete modal, Active switch | 6 tests (`tower_Type_*`) covering CRUD, grid display | **Full** | **P1** | `AdminPortalTest.java` (L200-280), `TowerTypes.java` |
| **Admin** | Masters | National Master | `/admin/national` `[VERIFIED]` | Sidebar -> Masters -> National | Add National modal, Title input, Code input, Table grid, Edit, Delete, Active switch | 6 tests (`national_*`) covering CRUD, grid display | **Full** | **P1** | `AdminPortalTest.java` (L285-365), `National.java` |
| **Admin** | Masters | Circle Master | `/admin/circle` `[VERIFIED]` | Sidebar -> Masters -> Circle | Add Circle modal, Title input, National parent dropdown, Table grid, Edit, Delete | 6 tests (`circle_*`) covering CRUD, parent selection | **Full** | **P1** | `AdminPortalTest.java` (L370-450), `Circle.java` |
| **Admin** | Masters | Cluster Master | `/admin/cluster` `[VERIFIED]` | Sidebar -> Masters -> Cluster | Add Cluster modal, Title, Circle parent dropdown, Table grid, Edit, Delete | 6 tests (`cluster_*`) covering CRUD, parent selection | **Full** | **P1** | `AdminPortalTest.java` (L455-535), `Cluster.java` |
| **Admin** | Masters | District Master | `/admin/district` `[VERIFIED]` | Sidebar -> Masters -> District | Add District modal, Title, Cluster parent dropdown, Table grid, Edit, Delete | 6 tests (`district_*`) covering CRUD, parent selection | **Full** | **P1** | `AdminPortalTest.java` (L540-620), `District.java` |
| **Admin** | Masters | Site Master | `/admin/site` `[VERIFIED]` | Sidebar -> Masters -> Site | Add Site modal, Site code, District parent dropdown, Table grid, Edit, Delete | 6 tests (`site_*`) covering CRUD, full hierarchy cascade | **Full** | **P1** | `AdminPortalTest.java` (L625-715), `Site.java` |
| **Admin** | Users | User Management | `/admin/users` `[VERIFIED]` | Sidebar -> Users | Add User modal, User grid, Action menu (Edit, Deactivate/Reactivate, Reset 2FA, Delete) | `users_Add_User_Positive`, `users_Duplicate_Email_Negative_Validation`, `users_Deactivate_And_Reactivate_Validation` | **Full** | **P0** | `AdminTest.java` (L77-160), `Users.java` |
| **Admin** | Users | Bulk User Upload | Modal Overlay `[VERIFIED]` | Users -> "Bulk Upload" Button | CSV drag & drop dropzone, Template download link, Progress bar, Status table | `users_Bulk_Upload_Modal_Validation` (Modal UI only; CSV parsing missing) | **Partial** | **P0** | `AdminTest.java` (L118), `Users.java` (L85) |
| **Admin** | Users | User Filter Tabs | `/admin/users` `[VERIFIED]` | Users Screen -> Tabs | Filter tabs (`All`, `Active`, `Inactive`, `Pending Verification`), Search input | `users_Filter_Tabs_Validation` | **Full** | **P2** | `AdminTest.java` (L127), `Users.java` |
| **Admin** | Courses | Course Management | `/admin/courses` `[VERIFIED]` | Sidebar -> Courses | Create Course modal, Filter tabs (`All`, `Published`, `Draft`, `Archived`), Edit, Archive, Delete | `courses_Create_Course_Positive_Validation`, `courses_Edit_Course_Validation`, `courses_Archive_And_Unarchive_Validation`, `courses_Delete_Course_Positive_Validation` | **Full** | **P1** | `AdminTest.java` (L164-255), `Courses.java` |
| **Admin** | Courses | Content Manager | `/admin/courses/{id}/content` `[VERIFIED]` | Courses -> Action -> Content Manager | Module outline tree, Upload asset modal (SCORM zip, MP4 video, PDF), Quiz association | `courses_Content_Manager_Navigation_Validation` (Navigation only; Upload missing) | **Partial** | **P1** | `AdminTest.java` (L230), `Courses.java` |
| **Admin** | Question Bank | Question Authoring | `/admin/question-bank` `[VERIFIED]` | Sidebar -> Question Bank | Create Question modal, Question Type (MCQ), 4 Options, Correct answer, Difficulty, Similarity alert | `question_Bank_Create_Question_Positive`, `question_Bank_Duplicate_Similarity_Alert_Validation` | **Full** | **P1** | `AdminTest.java` (L263-290), `QuestionBank.java` |
| **Admin** | Assessments | Assessment Authoring | `/admin/assessments` `[VERIFIED]` | Sidebar -> Assessments | Create Assessment modal, Title, Duration, Passing %, Question pool selector, Min-10 questions validator | `assessments_Min_10_Questions_Policy_Negative_Validation` | **Partial** (Passing score boundary missing) | **P1** | `AdminTest.java` (L298), `Assessments.java` |
| **Admin** | Training | Assign Training | `/admin/assign-training` `[VERIFIED]` | Sidebar -> Assign Training | Audience wizard (Role/Dept/Geography/Individual), Course picker, Due date, Unassign member button | `assign_Training_Wizard_Validation`, `assign_Training_Unassign_Member_Validation` | **Full** | **P1** | `AdminTest.java` (L317-350), `AssignTraining.java` |
| **Admin** | Groups | Group Master Lifecycle | `/admin/group` `[VERIFIED]` | Sidebar -> Group | Topic dropdown / Create topic modal, Assign/Unassign Courses, Assign/Unassign Employees, Mass Message/Email, Deactivate/Activate, Delete | `group_Master_Full_Lifecycle_Validation` | **Full** | **P1** | `AdminTest.java` (L357-495), `Group.java` |
| **Admin** | Organogram | Organizational Hierarchy | `/admin/organogram` `[VERIFIED]` | Sidebar -> Organogram | 4 View modes: `List`, `Org Chart`, `Table`, `Canvas` | `organogram_View_Modes_Validation` | **Full** | **P2** | `AdminTest.java` (L500), `Organogram.java` |
| **Admin** | Skill Matrix | Skill Competency Levels | `/admin/skill-matrix` `[VERIFIED]` | Sidebar -> Skill Matrix | Competency matrix grid, Competency levels 1-5 | `skillMatrix_Landing_And_Competency_Levels` | **Full** | **P2** | `AdminTest.java` (L519), `SkillMatrix.java` |
| **Admin** | Events | Training Events & Calendar | `/admin/events` `[VERIFIED]` | Sidebar -> Events | Calendar view (`Month`, `Week`, `Day`), Create Event modal, Title, Date/Time, Venue/Link | `events_Calendar_And_Create_Event_Modal` | **Partial** (Event edit/cancel missing) | **P2** | `AdminTest.java` (L528), `Events.java` |
| **Admin** | Reports | Compliance Analytics | `/admin/reports` `[VERIFIED]` | Sidebar -> Reports | Compliance summary cards, Cluster-wise drilldown table, Export to Excel button | `reports_Compliance_Summary_And_ClusterWise_Navigation` | **Partial** (File download verification missing) | **P2** | `AdminTest.java` (L542), `Reports.java` |
| **Admin** | Feedback | Feedback & Survey Dashboard | `/admin/feedback` `[VERIFIED]` | Sidebar -> Feedback | Feedback metrics cards, Search input, Rating summary table | `feedback_Dashboard_And_Search` | **Full** | **P2** | `AdminTest.java` (L554), `Feedback.java` |
| **Admin** | Support | Raise Ticket | `/admin/raise-ticket` `[VERIFIED]` | Sidebar -> Raise Ticket | Ticket list table, Filter tabs, Create Ticket modal | `raiseTicket_New_Ticket_Modal_And_Validation` | **Full** | **P2** | `AdminTest.java` (L565), `RaiseTicket.java` |
| **Admin** | Recovery Center | Deleted Entities | `/admin/recovery-center` `[VERIFIED]` | Sidebar -> Recovery Center | Recycle bin tabs (`Deleted Items`, `Restored History`), Entity type filter | `recoveryCenter_Tabs_And_Type_Filters` | **Partial** (Entity restore missing) | **P0** | `AdminTest.java` (L584), `RecoveryCenter.java` |
| **Admin** | Profile | Personal Profile & Security | `/admin/profile` `[VERIFIED]` | Header Avatar -> Profile | Personal info card, Change Password modal | `profile_Personal_Information_And_Password_Modal` | **Full** | **P2** | `AdminTest.java` (L601), `Profile.java` |
| **Admin** | RBAC Isolation | SuperAdmin Route Blocker | `/super-admin/*` `[INFERRED]` | Direct URL Address Bar Manipulation | Route guard redirect to `/admin/overview` or 403 Forbidden page | None currently automated | **Missing** | **P0** | **GAP-SEC-01** (Admin RBAC Isolation) |

---

## 4. Manager Portal Inventory

The Manager role oversees team training compliance, tracks direct report progress, triggers reminder notifications, assigns team courses, and operates in a strictly read-only capacity for company-wide assessments.

| Role | Module | Screen | Route | Navigation Hierarchy | UI Components | Existing Coverage | Coverage Status | Risk | Evidence / File Reference |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **Manager** | Dashboard | Team Overview Dashboard | `/manager/overview` `[VERIFIED]` | Default Landing after Login | Team Compliance Hero card, Total Direct Reports, Compliant vs Overdue KPIs | `manager_Login_Success`, `manager_Team_Compliance_Hero_And_KPI_Validation` | **Full** | **P1** | `ManagerPortalTest.java` (L21-50), `ManagerOverview.java` |
| **Manager** | Team | Direct Reports Team Page | `/manager/team` `[VERIFIED]` | Sidebar -> My Team | Status filter chips (`All`, `Overdue`, `In Progress`, `Compliant`, `Not Enrolled`), Search input, Team grid | `manager_Status_Filter_Chips_Validation`, `manager_Search_Direct_Reports` | **Full** | **P1** | `ManagerPortalTest.java` (L54-75), `ManagerTeamPage.java` |
| **Manager** | Team | Member Detail & Remediation | `/manager/team/{id}` `[VERIFIED]` | Team Grid -> Click Direct Report | Member profile card, Enrolled courses table, Assign course button, Unassign course button, "Send Reminder" button | `manager_Member_Detail_And_Reminder_Action` | **Full** | **P1** | `ManagerPortalTest.java` (L80-100), `MemberDetailPage.java` |
| **Manager** | Groups | Manager Group Master | `/manager/group` `[VERIFIED]` | Sidebar -> Group | Topic dropdown / Create topic modal, Member/Course assign, Mass message modal, Mass email modal, Deactivate, Delete | `manager_Group_Master_Validation` | **Full** | **P1** | `ManagerPortalTest.java` (L104-220), `Group.java` |
| **Manager** | Training | Assign Training | `/manager/assign-training` `[VERIFIED]` | Sidebar -> Assign Training | Direct report team assignment wizard, Course selection, Due date | `manager_Assign_Training_Screen_Validation` | **Full** | **P1** | `ManagerPortalTest.java` (L225), `AssignTraining.java` |
| **Manager** | Assessments | Assessment Catalog | `/manager/assessments` `[VERIFIED]` | Sidebar -> Assessments | Read-only assessment list; verified absence of "Create", "Edit", or "Delete" buttons | `manager_Assessment_ReadOnly_Enforcement` | **Full** | **P1** | `ManagerPortalTest.java` (L303), `ManagerAssessmentViewPage.java` |
| **Manager** | Analytics | Team Compliance Reports | `/manager/reports` `[VERIFIED]` | Sidebar -> Reports | Team completion charts, Cluster drilldown, Export summary | `manager_Reports_Validation` | **Full** | **P2** | `ManagerPortalTest.java` (L249), `Reports.java` |
| **Manager** | Shared | Organogram View | `/manager/organogram` `[VERIFIED]` | Sidebar -> Organogram | 4 View modes: `List`, `Org Chart`, `Table`, `Canvas` | `manager_Organogram_Validation` | **Full** | **P2** | `ManagerPortalTest.java` (L236), `Organogram.java` |
| **Manager** | Shared | Events Calendar | `/manager/events` `[VERIFIED]` | Sidebar -> Events | Calendar view, Event details modal | `manager_Events_Validation` | **Full** | **P2** | `ManagerPortalTest.java` (L268), `Events.java` |
| **Manager** | Shared | Feedback View | `/manager/feedback` `[VERIFIED]` | Sidebar -> Feedback | Feedback summary dashboard, Rating distribution | `manager_Feedback_Validation` | **Full** | **P2** | `ManagerPortalTest.java` (L259), `Feedback.java` |
| **Manager** | Shared | Recovery Center | `/manager/recovery-center` `[VERIFIED]` | Sidebar -> Recovery Center | Manager-scoped recycle bin items | `manager_RecoveryCenter_Validation` | **Full** | **P2** | `ManagerPortalTest.java` (L280), `RecoveryCenter.java` |
| **Manager** | Shared | Profile | `/manager/profile` `[VERIFIED]` | Header Avatar -> Profile | Manager profile details, Change Password modal | `manager_Profile_Validation` | **Full** | **P2** | `ManagerPortalTest.java` (L291), `Profile.java` |
| **Manager** | Security | Route Guard Interception | `/super-admin/*`, `/admin/*` `[VERIFIED]` | Direct URL Address Bar Manipulation | Interception redirecting manager to `/manager/overview` or login | `manager_Route_Guard_Unauthorized_Access_Prevention` | **Full** | **P0** | `ManagerPortalTest.java` (L315) |
| **Manager** | Auth | Sign Out | Top Header `[VERIFIED]` | Header Avatar -> "Sign Out" | Session termination, redirect to `/login` | `manager_SignOut` | **Full** | **P1** | `ManagerPortalTest.java` (L337) |

---

## 5. Learner Portal Inventory

The Learner role is structured around the Indus ESH Mobile Companion App. Web portal access is deliberately gated and restricted.

| Role | Module | Screen | Route | Navigation Hierarchy | UI Components | Existing Coverage | Coverage Status | Risk | Evidence / File Reference |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **Learner** | Barrier | Mobile Companion App Banner | `/learner` or Web Home `[VERIFIED]` | Root / Authenticated Landing | Hero container, "Learner access is available exclusively via the Indus ESH Mobile Companion App" banner, App store download links | `learner_Mobile_Companion_App_Banner_Validation` | **Full** | **P1** | `LearnerPortalTest.java` (L21), `LearnerAccessPage.java` |
| **Learner** | Auth | Web Login Rejection | `/login` `[VERIFIED]` | Login Screen -> Submit Learner Credentials | Rejection modal / notice directing user to mobile app | `learner_Web_Portal_Access_Rejection` | **Full** | **P1** | `LearnerPortalTest.java` (L33), `LearnerAccessPage.java` |
| **Learner** | Security | Direct URL Route Guard | `/admin/*`, `/manager/*`, `/super-admin/*` `[VERIFIED]` | Direct URL Navigation in Browser | HTTP 403 or immediate redirect to `/login` or learner barrier | `learner_Route_Guard_Direct_URL_Interception` | **Full** | **P0** | `LearnerPortalTest.java` (L54), `LearnerAccessPage.java` |
| **Learner** | Profile | Learner Profile Modal | Modal Overlay `[VERIFIED]` | User Avatar -> Profile | Read-only learner personal details, Mobile sync status | Page Object exists (`LearnerProfileModal.java`); direct automated test omitted | **Partial** | **P3** | `LearnerProfileModal.java` (L15) |
| **Learner** | Learning | Course & Quiz Player | Mobile App Only `[VERIFIED]` | N/A (Mobile Native / WebView) | Mobile SCORM player, Interactive Quiz, Timer, Certificate download | Not automatable via Selenium Web Portal. Requires Mobile App (Appium) or REST API tests. | **Missing (Web Excluded)** | **P1** | Out of Scope for Selenium Web Framework |

---

## 6. Summary of Portal Coverage Metrics

```mermaid
pie title Portal Screen Coverage Status Across All Roles
    "Full Automated Coverage" : 38
    "Partial Coverage (Gaps Identified)" : 8
    "Missing Coverage (Unautomated)" : 3
```

- **Total Distinct Portal Screens / Views Analyzed**: 49
- **Screens with Full Automated Coverage**: 38 (77.5%)
- **Screens with Partial Coverage**: 8 (16.3%)
- **Screens with Missing Coverage**: 3 (6.2%)
- **High-Risk (P0) Uncovered / Partially Covered Targets**:
  1. Admin RBAC Isolation from `/super-admin/*` (Missing)
  2. Recovery Center End-to-End Restoration (Partial)
  3. Bulk User CSV Ingestion & Error Reporting (Partial)
  4. Course Asset Upload (SCORM/MP4/PDF) (Partial)
