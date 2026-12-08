package indus.tests;

import java.util.Arrays;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.GroupData;
import indus.pojo.ManagerTeamData;
import indus.pojo.SupportTicketData;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * Reporting Manager Portal Functional, Read-Only & RBAC Isolation Suite.
 */
@Listeners(Listener.class)
public class ManagerPortalTest extends BaseTest {

	private static final ManagerTeamData TEAM_DATA = TestDataUtil.getSingleManagerTeamData();
	private static final GroupData GROUP_DATA = TestDataUtil.getSingleGroupData();
	private static final SupportTicketData TICKET_DATA = TestDataUtil.getSingleSupportTicketData();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Manager Auth", description = "Verify Manager login and landing on My Team dashboard")
	public void manager_Login_Success() {
		authManagement.loginAsManager();
	}

	@Test(priority = 2, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "My Team", description = "Verify Manager Team Compliance Hero widget and KPI cards")
	public void manager_Team_Compliance_Hero_And_KPI_Validation() {
		managerPortalManagement.verifyMyTeamComplianceAndLeaderboard(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "My Team", description = "Verify Team status filter chips interaction")
	public void manager_Status_Filter_Chips_Validation() {
		managerPortalManagement.verifyStatusFiltersAndDirectReportSearch(TEAM_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "My Team", description = "Verify searching direct reports by name or email")
	public void manager_Search_Direct_Reports() {
		managerPortalManagement.verifyStatusFiltersAndDirectReportSearch(TEAM_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 5, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Member Detail", description = "Verify drilling into Member Detail view and assigned courses")
	public void manager_Member_Detail_And_Reminder_Action() {
		managerPortalManagement.verifyMemberDetailAndOptionalReminder(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 6, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Group Master", description = "Verify Manager Group Master create, edit, course assign, status toggles, and delete")
	public void manager_Group_Master_Validation() {
		groupManagement.executeGroupLifecycle(GROUP_DATA, UNIQUE_SUFFIX, false, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Assign Training", description = "Verify Manager Assign Training screen access and action availability")
	public void manager_Assign_Training_Screen_Validation() {
		assignTrainingManagement.verifyManagerAssignScreenAccessible(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 8, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Organogram", description = "Verify Manager Organogram view modes and search")
	public void manager_Organogram_Validation() {
		adminInsightsManagement.verifyOrganogramViews("Sharma", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 9, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Reports", description = "Verify Manager Reports export and Cluster-Wise navigation")
	public void manager_Reports_Validation() {
		adminInsightsManagement.verifyReportsAndClusterExport(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 10, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Feedback", description = "Verify Manager Feedback dashboard and search")
	public void manager_Feedback_Validation() {
		adminInsightsManagement.verifyFeedbackSearch("Safety", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 11, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Events", description = "Verify Manager Events calendar navigation and Create modal")
	public void manager_Events_Validation() {
		eventsManagement.verifyEventScreenAndCreateModal("Safety", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 12, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Recovery Center", description = "Verify Manager Recovery Center tabs navigation")
	public void manager_RecoveryCenter_Validation() {
		adminInsightsManagement.verifyRecoveryCenterNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 13, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Helpdesk", description = "Verify Manager Helpdesk tabs, ticket modal, and search")
	public void manager_Helpdesk_Validation() {
		adminInsightsManagement.verifyRaiseTicketValidation(TICKET_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 14, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Profile", description = "Verify Manager Profile details and Change Password modal")
	public void manager_Profile_Validation() {
		adminInsightsManagement.verifyProfileAndChangePasswordModal(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 15, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Assessment Read-Only", description = "Verify Assessments view for Manager has no Edit or Delete capabilities")
	public void manager_Assessment_ReadOnly_Enforcement() {
		managerPortalManagement.verifyAssessmentReadOnly("mock-assessment-id", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 16, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Security & RBAC", description = "Verify direct URL navigation to Admin/SuperAdmin routes is blocked for Manager")
	public void manager_Route_Guard_Unauthorized_Access_Prevention() {
		managerPortalManagement.verifyRestrictedAdminRoutesBlocked(
				Arrays.asList("/admin/users", "/admin/masters/department", "/super-admin/access-control"),
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 17, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"manager_Login_Success"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out from Manager portal")
	public void manager_SignOut() {
		authManagement.signOut();
	}
}
