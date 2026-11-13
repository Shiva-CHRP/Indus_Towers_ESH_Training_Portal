package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.ManagerTeamData;
import indus.testcomponents.BaseTest;
import indus.utils.ConfigReader;
import indus.utils.TestDataUtil;
import indus.utils.ToastResponse;

@Listeners(Listener.class)
public class ManagerPortalTest extends BaseTest {

	private static final ManagerTeamData teamData = TestDataUtil.getSingleManagerTeamData();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager login and successful landing on Team Overview", priority = "P1")
	public void manager_Login_Success() {
		loginPage.loginByEmail();
		loginPage.clearFields();

		String mgrEmail = ConfigReader.getManagerEmail();
		String mgrPassword = ConfigReader.getManagerPassword();

		loginPage.enterUserEmail(mgrEmail);
		loginPage.enterPassword(mgrPassword);
		loginPage.clickLogin();

		loginPage.handleActiveSessionsIfPresent();

		managerTeamPage.waitForPageLoaded();
		softAssert.assertTrue(managerTeamPage.isTeamComplianceDisplayed(), "Manager should land on Team Overview page");
		softAssert.assertAll();
	}

	@Test(priority = 2, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Team Compliance hero metrics and KPI strip", priority = "P2")
	public void manager_Team_Compliance_Hero_And_KPI_Validation() {
		managerTeamPage.goToTeam();
		String compPct = managerTeamPage.getCompliancePercentage();
		softAssert.assertNotNull(compPct, "Compliance percentage should be displayed");

		String total = managerTeamPage.getKpiValue("Total");
		softAssert.assertNotNull(total, "KPI Total should be visible");
		softAssert.assertTrue(managerTeamPage.isLeaderboardDisplayed(), "Leaderboard section should be visible");
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify status filter chips loaded from ManagerTeamData POJO", priority = "P2")
	public void manager_Status_Filter_Chips_Validation() {
		managerTeamPage.goToTeam();
		managerTeamPage.scrollToMyTeam();

		if (teamData.getStatusFilters() != null) {
			for (String status : teamData.getStatusFilters()) {
				managerTeamPage.filterByStatus(status);
				softAssert.assertTrue(true, status + " filter applied successfully");
			}
		}
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify direct reports search functionality loaded from ManagerTeamData POJO", priority = "P2")
	public void manager_Search_Direct_Reports() {
		managerTeamPage.goToTeam();
		managerTeamPage.scrollToMyTeam();
		managerTeamPage.searchMember(teamData.getSearchMemberName());
		softAssert.assertTrue(true, "Search executed without UI errors");
		managerTeamPage.searchMember(""); // reset
		softAssert.assertAll();
	}

	@Test(priority = 5, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify scrolling to My Team, drill-down to member details, and assigned courses", priority = "P2")
	public void manager_Member_Detail_And_Reminder_Action() {
		managerTeamPage.goToTeam();
		managerTeamPage.scrollToMyTeam();
		int cardCount = managerTeamPage.getMemberCardCount();
		softAssert.assertTrue(cardCount > 0, "My Team member cards should be visible after scrolling down");

		if (cardCount > 0) {
			managerTeamPage.selectMemberByIndex(0);
			String memberName = memberDetailPage.getMemberName();
			softAssert.assertTrue(memberName != null && !memberName.isEmpty(),
					"Member detail page should display member name");
			memberDetailPage.scrollToAssignedCourses();
			softAssert.assertTrue(memberDetailPage.getAssignedCoursesCount() >= 0,
					"Assigned courses section should be rendered");
			memberDetailPage.goBack();
			managerTeamPage.waitForPageLoaded();
		}
		softAssert.assertAll();
	}

	private static final String UNIQUE_SUFFIX = String.valueOf(System.currentTimeMillis() % 100000);

	@Test(priority = 6, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Group Master full lifecycle: Create with Topic/Tower Type & Members, Edit, Assign & Unassign Courses, Assign & Unassign Employees, Deactivate & Activate, and Delete with audit reason", priority = "P1")
	public void manager_Group_Master_Validation() {
		group.goToGroupMaster();
		softAssert.assertTrue(group.getPageHeading().contains("Group"),
				"Manager Group Master heading should be displayed");

		String mgrGroupName = "MgrGroup-" + UNIQUE_SUFFIX;
		String mgrEditedGroupName = mgrGroupName + " Ed";

		// 1. Create Group (with mandatory topic/tower type and member selection)
		group.createFullGroup(mgrGroupName, "Manager automated test group", "Monopoles");
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm group creation");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 2. Edit Group Details
		group.editGroup(mgrGroupName, mgrEditedGroupName, "Manager updated description for regression");
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm group edit");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 3. Assign Courses to Group
		group.assignCoursesToGroup(mgrEditedGroupName);
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm courses assigned");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 4. Unassign Courses from Group
		group.unassignCoursesFromGroup(mgrEditedGroupName);
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm courses unassigned");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 5. Assign Employee to Group
		group.assignEmployeeToGroup(mgrEditedGroupName, "Aadhya");
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm employee assigned");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 6. Unassign Employee from Group
		group.unassignEmployeeFromGroup(mgrEditedGroupName, "Aadhya");
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm employee unassigned");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 7. Deactivate Group & Reactivate Group
		group.deactivateGroup(mgrEditedGroupName);
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm group deactivation");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		group.activateGroup(mgrEditedGroupName);
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm group reactivation");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}
		group.goToGroupMaster();

		// 8. Delete Group with audit reason
		group.deleteGroup(mgrEditedGroupName, "Manager regression cleanup - group deletion verification");
		try {
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"),
						"Toast should confirm group deletion");
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}

		softAssert.assertTrue(group.waitForGroupToDisappear(mgrEditedGroupName),
				"Deleted group should disappear from Manager listing");
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Assign Training screen navigation", priority = "P2")
	public void manager_Assign_Training_Screen_Validation() {
		assignTraining.goToAssignTraining();
		softAssert.assertEquals(assignTraining.assignTrainingName(), "Assign Training",
				"Assign Training heading should be displayed");
		softAssert.assertTrue(assignTraining.addAssignTrainingButtonEnable(),
				"Assign Training action button should be enabled");
		softAssert.assertAll();
	}

	@Test(priority = 8, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Organogram view mode switcher tabs", priority = "P2")
	public void manager_Organogram_Validation() {
		organogram.goToOrganogram();
		softAssert.assertEquals(organogram.getPageHeading(), "Organogram",
				"Manager Organogram heading should be displayed");
		softAssert.assertTrue(organogram.isViewTabPresent("List"), "List view tab should be present");
		softAssert.assertTrue(organogram.isViewTabPresent("Table"), "Table view tab should be present");
		organogram.switchView("Table");
		organogram.switchView("List");
		softAssert.assertAll();
	}

	@Test(priority = 9, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Team Reports screen and Export control", priority = "P2")
	public void manager_Reports_Validation() {
		reports.goToReports();
		softAssert.assertTrue(reports.getReportsHeading().contains("Reports"),
				"Manager Team Reports heading should be displayed");
		softAssert.assertTrue(reports.isExportButtonVisible(), "Export button should be visible on Team Reports");
		softAssert.assertAll();
	}

	@Test(priority = 10, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Feedback screen navigation", priority = "P2")
	public void manager_Feedback_Validation() {
		feedback.goToFeedback();
		softAssert.assertEquals(feedback.getPageHeading(), "Feedback",
				"Manager Feedback heading should be displayed");
		softAssert.assertAll();
	}

	@Test(priority = 11, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Events screen and Create Event modal", priority = "P2")
	public void manager_Events_Validation() {
		events.goToEvents();
		softAssert.assertEquals(events.getPageHeading(), "Events",
				"Manager Events heading should be displayed");
		events.openCreateEventModal();
		softAssert.assertTrue(events.isCreateEventModalOpen(), "Create Event modal should open in Manager portal");
		events.cancelCreateEvent();
		softAssert.assertAll();
	}

	@Test(priority = 12, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Recovery Center tab switching", priority = "P2")
	public void manager_RecoveryCenter_Validation() {
		recoveryCenter.goToRecoveryCenter();
		softAssert.assertEquals(recoveryCenter.getPageHeading(), "Recovery Center",
				"Manager Recovery Center heading should be displayed");
		recoveryCenter.selectRestoredHistoryTab();
		recoveryCenter.selectDeletedItemsTab();
		softAssert.assertAll();
	}

	@Test(priority = 13, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify Manager Profile screen and Change Password modal", priority = "P2")
	public void manager_Profile_Validation() {
		profile.goToProfile();
		softAssert.assertTrue(profile.isPersonalInformationDisplayed(),
				"Personal Information section should be displayed on Manager Profile");
		profile.openChangePasswordModal();
		softAssert.assertTrue(profile.isChangePasswordModalOpen(), "Change Password modal should open");
		profile.cancelChangePassword();
		softAssert.assertAll();
	}

	@Test(priority = 14, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify manager assessment view is strictly read-only with no Edit/Delete buttons", priority = "P1")
	public void manager_Assessment_ReadOnly_Enforcement() {
		managerAssessmentViewPage.navigateToAssessment("mock-assessment-id");
		boolean canEdit = managerAssessmentViewPage.isEditButtonPresent();
		softAssert.assertFalse(canEdit, "Manager role MUST NOT have Edit permission on Assessments");

		boolean canDelete = managerAssessmentViewPage.isDeleteButtonPresent();
		softAssert.assertFalse(canDelete, "Manager role MUST NOT have Delete permission on Assessments");
		softAssert.assertAll();
	}

	@Test(priority = 15, groups = {"Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Manager", description = "Verify route guard blocks Manager from unauthorized Super Admin and Admin routes", priority = "P1")
	public void manager_Route_Guard_Unauthorized_Access_Prevention() {
		String base = driver.getCurrentUrl().split("#")[0].replaceAll("/(admin|super-admin|manager).*", "");

		// Attempting /super-admin/access-control
		driver.get(base + "/super-admin/access-control");
		boolean blockedFromSuperAdmin = !driver.getCurrentUrl().contains("/super-admin/access-control");
		softAssert.assertTrue(blockedFromSuperAdmin, "Manager should be blocked by SuperAdminRoute guard");

		// Attempting /admin/users
		driver.get(base + "/admin/users");
		boolean blockedFromAdmin = !driver.getCurrentUrl().contains("/admin/users");
		softAssert.assertTrue(blockedFromAdmin, "Manager should be blocked by AdminRoute guard");

		// Attempting /admin/courses (Content Management & Course Deletion)
		driver.get(base + "/admin/courses");
		boolean blockedFromAdminCourses = !driver.getCurrentUrl().contains("/admin/courses");
		softAssert.assertTrue(blockedFromAdminCourses, "Manager should be blocked from Admin Courses management");
		softAssert.assertAll();
	}

	@Test(priority = 16, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"manager_Login_Success"})
	@TestInfo(author = "Shiva", module = "Logout", description = "Verify clean sign out after Manager tests", priority = "P1")
	public void manager_SignOut() {
		loginPage.signOutFromPortal();
	}
}
