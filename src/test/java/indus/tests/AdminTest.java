package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.AssessmentData;
import indus.pojo.CourseData;
import indus.pojo.EventData;
import indus.pojo.GroupData;
import indus.pojo.QuestionBankData;
import indus.pojo.SupportTicketData;
import indus.pojo.UserData;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * Core Admin Operational Functional Suite following strict execution hierarchy:
 * Users CRUD -> Groups CRUD -> Question Bank CRUD -> Assessments ->
 * Courses CRUD -> Assigning Courses to All CRUD -> Events CRUD -> Insights/Profile -> SignOut.
 */
@Listeners(Listener.class)
public class AdminTest extends BaseTest {

	private static final UserData USER_DATA = TestDataUtil.getSingleUserData();
	private static final GroupData GROUP_DATA = TestDataUtil.getSingleGroupData();
	private static final QuestionBankData QUESTION_DATA = TestDataUtil.getSingleQuestionBankData();
	private static final AssessmentData ASSESSMENT_DATA = TestDataUtil.getSingleAssessmentData();
	private static final CourseData COURSE_DATA = TestDataUtil.getSingleCourseData();
	private static final EventData EVENT_DATA = TestDataUtil.getSingleEventData();
	private static final SupportTicketData TICKET_DATA = TestDataUtil.getSingleSupportTicketData();

	private String createdUserEmail;
	private String uniqueQuestionKeyword;
	private String uniqueQuestionText;
	private String createdCourseTitle;
	private String updatedCourseTitle;

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Admin Auth & Overview", description = "Admin login and Overview dashboard metrics verification")
	public void admin_Login_And_Overview_Dashboard() {
		authManagement.loginAsAdmin();
		adminInsightsManagement.verifyOverviewDashboard(softAssert);
		softAssert.assertAll();
	}

	// ── 1. USERS – CRUD ──────────────────────────────────────────────────────
	@Test(priority = 2, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Users", description = "Create a new synthetic user and verify presence in User Management grid")
	public void users_Add_User_Positive() {
		createdUserEmail = usersManagement.createSyntheticUser(USER_DATA, UNIQUE_SUFFIX, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Users", description = "Verify duplicate email creation triggers validation rejection")
	public void users_Duplicate_Email_Negative_Validation() {
		String emailToTest = createdUserEmail != null ? createdUserEmail : USER_DATA.getEmail();
		usersManagement.verifyDuplicateEmailRejected(USER_DATA, emailToTest, UNIQUE_SUFFIX, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Users", description = "Verify Bulk Upload modal opens and closes cleanly")
	public void users_Bulk_Upload_Modal_Validation() {
		users.goToUsers();
		users.clickBulkUpload();
		softAssert.assertTrue(users.isBulkUploadModalOpen(), "Bulk Upload modal must open");
		users.cancelBulkUpload();
		softAssert.assertAll();
	}

	@Test(priority = 5, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Users", description = "Verify User Management role filter tabs and reset filter behavior")
	public void users_Filter_Tabs_Validation() {
		usersManagement.verifyUsersScreenAndTabs(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 6, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"users_Add_User_Positive"})
	@TestInfo(author = "Shiva", module = "Users", description = "Edit created user full name and verify update in table")
	public void users_Edit_User_Validation() {
		usersManagement.editUserAndVerify(createdUserEmail, "Auto Edited " + UNIQUE_SUFFIX, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Sanity", "Regression"}, dependsOnMethods = {"users_Add_User_Positive"})
	@TestInfo(author = "Shiva", module = "Users", description = "Deactivate and reactivate synthetic user via table action menu")
	public void users_Deactivate_And_Reactivate_Validation() {
		usersManagement.deactivateAndReactivateUser(createdUserEmail, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 8, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"users_Add_User_Positive"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Users", description = "Cleanly delete synthetic user created during suite")
	public void users_Delete_User_Cleanup() {
		if (createdUserEmail != null) {
			usersManagement.deleteUserAndVerify(createdUserEmail, "Automated User CRUD cleanup", softAssert);
			softAssert.assertAll();
		}
	}

	// ── 2. GROUPS – CRUD ─────────────────────────────────────────────────────
	@Test(priority = 10, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Groups", description = "Complete Group Master CRUD lifecycle including course assignment, communications, status toggles, and delete")
	public void group_Master_Full_Lifecycle_Validation() {
		groupManagement.executeGroupLifecycle(GROUP_DATA, UNIQUE_SUFFIX, true, softAssert);
		softAssert.assertAll();
	}

	// ── 3. QUESTION BANK – CRUD ──────────────────────────────────────────────
	@Test(priority = 12, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Question Bank", description = "Create Question Bank entry and verify search visibility")
	public void question_Bank_Create_Question_Positive() {
		uniqueQuestionKeyword = "QB_" + UNIQUE_SUFFIX;
		uniqueQuestionText = QUESTION_DATA.getQuestionText() + " [" + uniqueQuestionKeyword + "]";
		questionBankManagement.createQuestionAndVerify(QUESTION_DATA, uniqueQuestionText, uniqueQuestionKeyword,
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 13, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Question Bank", description = "Verify duplicate question similarity alert when matching question text is typed")
	public void question_Bank_Duplicate_Similarity_Alert_Validation() {
		String textToCheck = uniqueQuestionText != null ? uniqueQuestionText : QUESTION_DATA.getQuestionText();
		questionBankManagement.verifyDuplicateSimilarityAlert(textToCheck, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 14, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"question_Bank_Create_Question_Positive"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Question Bank", description = "Cleanly delete synthetic question from Question Bank")
	public void question_Bank_Delete_Question_Cleanup() {
		if (uniqueQuestionKeyword != null) {
			questionBankManagement.deleteQuestionAndVerify(uniqueQuestionKeyword,
					"Automated Question Bank cleanup", softAssert);
			softAssert.assertAll();
		}
	}

	// ── 4. ASSESSMENTS – CRUD / POLICY ───────────────────────────────────────
	@Test(priority = 16, groups = {"Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Assessments", description = "Verify Assessment creation enforces minimum 10-question policy and passing score boundary")
	public void assessments_Min_10_Questions_Policy_Negative_Validation() {
		assessmentManagement.verifyMinQuestionsPolicyAndPassingScoreBoundary(ASSESSMENT_DATA, UNIQUE_SUFFIX,
				softAssert);
		softAssert.assertAll();
	}

	// ── 5. COURSES – CRUD ────────────────────────────────────────────────────
	@Test(priority = 18, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Courses", description = "Create Course in Catalog and verify presence")
	public void courses_Create_Course_Positive_Validation() {
		createdCourseTitle = COURSE_DATA.getCourseTitle() + " " + UNIQUE_SUFFIX;
		updatedCourseTitle = createdCourseTitle + " Edited";
		courseManagement.createCourseAndVerify(createdCourseTitle, COURSE_DATA.getCourseCode() + "-" + UNIQUE_SUFFIX,
				COURSE_DATA.getDescription(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 19, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"courses_Create_Course_Positive_Validation"})
	@TestInfo(author = "Shiva", module = "Courses", description = "Edit created Course details and verify updated title in Catalog")
	public void courses_Edit_Course_Validation() {
		courseManagement.editCourseAndVerify(createdCourseTitle, updatedCourseTitle, "Hindi",
				COURSE_DATA.getDescription() + " - Updated by Automation", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 20, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"courses_Edit_Course_Validation"})
	@TestInfo(author = "Shiva", module = "Courses", description = "Archive and unarchive edited Course cleanly")
	public void courses_Archive_And_Unarchive_Validation() {
		courseManagement.archiveAndUnarchiveCourse(updatedCourseTitle);
	}

	@Test(priority = 21, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Courses", description = "Navigate to Course Content Manager and return cleanly")
	public void courses_Content_Manager_Navigation_Validation() {
		courseManagement.verifyContentManagerNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 22, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"courses_Create_Course_Positive_Validation"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Courses", description = "Cleanly delete synthetic course created during suite")
	public void courses_Delete_Course_Positive_Validation() {
		String target = (updatedCourseTitle != null && courses.isCoursePresent(updatedCourseTitle))
				? updatedCourseTitle
				: createdCourseTitle;
		if (target != null) {
			courseManagement.deleteCourseAndVerify(target, "Automated Course CRUD cleanup", softAssert);
			softAssert.assertAll();
		}
	}

	// ── 6. ASSIGNING COURSES TO ALL – CRUD ───────────────────────────────────
	@Test(priority = 24, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Assign Training", description = "Complete 3-step Assign Training wizard and verify assignment")
	public void assign_Training_Wizard_Validation() {
		assignTrainingManagement.verifyAssignTrainingLifecycleAndUnassign(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 25, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"assign_Training_Wizard_Validation"})
	@TestInfo(author = "Shiva", module = "Assign Training", description = "Verify Assign Training screen and detail navigation remain consistent")
	public void assign_Training_Unassign_Member_Validation() {
		assignTraining.goToAssignTraining();
		softAssert.assertTrue(assignTraining.assignTrainingName().contains("Assign"),
				"Assign Training screen heading must remain visible");
		softAssert.assertAll();
	}

	@Test(priority = 26, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Auto Assignment Rules", description = "Verify Auto-Assignment Policy heading, view modes, search, and Create Policy trigger")
	public void autoAssignmentRules_Navigation_And_Views() {
		adminInsightsManagement.verifyAutoAssignmentRules(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 27, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Certificates", description = "Verify Certificate Templates tabs and search")
	public void certificates_Tabs_And_Search() {
		adminInsightsManagement.verifyCertificates(softAssert);
		softAssert.assertAll();
	}

	// ── 7. EVENTS – CRUD ─────────────────────────────────────────────────────
	@Test(priority = 28, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Events", description = "Complete In-Person Event Create, Edit, and Delete CRUD lifecycle")
	public void events_Calendar_And_Create_Event_Modal() {
		eventsManagement.runInPersonEventCrudLifecycle(EVENT_DATA, UNIQUE_SUFFIX, softAssert);
		softAssert.assertAll();
	}

	// ── 8. INSIGHTS, GOVERNANCE & PROFILE ────────────────────────────────────
	@Test(priority = 29, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Organogram", description = "Verify Organogram views (List, Table, Org Chart, Canvas) and search")
	public void organogram_View_Modes_Validation() {
		adminInsightsManagement.verifyOrganogramViews("Sharma", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 30, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Skill Matrix", description = "Verify Skill Matrix page sections render")
	public void skillMatrix_Landing_And_Competency_Levels() {
		adminInsightsManagement.verifySkillMatrix(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 31, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Reports", description = "Verify Compliance Reports export button and Cluster-Wise navigation")
	public void reports_Compliance_Summary_And_ClusterWise_Navigation() {
		adminInsightsManagement.verifyReportsAndClusterExport(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 32, groups = {"Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Feedback", description = "Verify Feedback dashboard heading and search")
	public void feedback_Dashboard_And_Search() {
		adminInsightsManagement.verifyFeedbackSearch("Safety", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 33, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Audit Log", description = "Verify Admin Audit Log dashboard and search")
	public void auditLog_Screen_And_Search() {
		adminInsightsManagement.verifyAuditLog(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 34, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Device Management", description = "Verify Admin Device Management tabs and search")
	public void deviceManagement_Tabs_And_Search() {
		adminInsightsManagement.verifyDeviceManagement(false, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 35, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Helpdesk", description = "Verify Helpdesk tabs, New Ticket modal fields, and search")
	public void raiseTicket_New_Ticket_Modal_And_Validation() {
		adminInsightsManagement.verifyRaiseTicketValidation(TICKET_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 36, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Recovery Center", description = "Verify Recovery Center Deleted Items and Restored History tabs")
	public void recoveryCenter_Tabs_And_Type_Filters() {
		adminInsightsManagement.verifyRecoveryCenterNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 37, groups = {"Sanity", "Regression"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"})
	@TestInfo(author = "Shiva", module = "Profile", description = "Verify Admin Profile sections and Change Password modal")
	public void profile_Personal_Information_And_Password_Modal() {
		adminInsightsManagement.verifyProfileAndChangePasswordModal(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 38, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"admin_Login_And_Overview_Dashboard"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out from Admin portal")
	public void admin_SignOut() {
		authManagement.signOut();
	}
}
