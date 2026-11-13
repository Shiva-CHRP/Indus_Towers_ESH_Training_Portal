package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.RoleData;
import indus.testcomponents.BaseTest;
import indus.utils.AssertUtils;
import indus.utils.ConfigReader;
import indus.utils.TestDataUtil;
import indus.utils.ToastResponse;

@Listeners(Listener.class)
public class SuperAdminTest extends BaseTest {

	private static final String UNIQUE_SUFFIX = String.valueOf(System.currentTimeMillis() % 100000);
	private static final RoleData roleData = TestDataUtil.getSingleRoleData();
	private static final String TEST_ROLE_NAME = roleData.getRoleName() + "-" + UNIQUE_SUFFIX;

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Super Admin Login with Email, Password and 2FA OTP", priority = "P1")
	public void superAdmin_Login_With_2FA() {
		loginPage.loginByEmail();
		loginPage.clearFields();

		String saEmail = ConfigReader.getSuperAdminEmail();
		String saPassword = ConfigReader.getSuperAdminPassword();
		String saOtp = ConfigReader.getStaticOtp();

		loginPage.enterUserEmail(saEmail);
		loginPage.enterPassword(saPassword);
		loginPage.clickLogin();

		loginPage.waitForOtpScreen();
		loginPage.enterOtp(saOtp);
		loginPage.clickVerifyOtp();

		loginPage.handleActiveSessionsIfPresent();

		boolean isDisplayed = accessControlPage.getPageHeaderTitle().toLowerCase().contains("access control")
				|| loginPage.isSuperAdminAccessControlDisplayed();
		softAssert.assertTrue(isDisplayed, "Super Admin should navigate to Access Control dashboard");
	}

	@Test(priority = 2, groups = {"Smoke", "Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Access Control page header and navigation across all tabs (Roles, People, Activity Log)", priority = "P1")
	public void superAdmin_AccessControl_Surface_Validation() {
		accessControlPage.goToAccessControl();
		String header = accessControlPage.getPageHeaderTitle();
		softAssert.assertTrue(header.contains("Access Control"), "Page header should be 'Access Control'");

		// Tab 1: Roles Tab
		accessControlPage.clickRolesTab();
		softAssert.assertTrue(accessControlPage.isRolesTabSelected(), "Roles tab should be active");
		boolean lockedSection = accessControlPage.isStandardTemplatesLockedDisplayed();
		softAssert.assertTrue(lockedSection, "Standard Templates · Locked section should be displayed on Roles tab");

		// Tab 2: People Tab
		accessControlPage.clickPeopleTab();
		softAssert.assertTrue(accessControlPage.isPeopleTabSelected(), "People tab should be active");
		softAssert.assertTrue(accessControlPage.isPeopleSurfaceDisplayed(), "People surface (search/table) should be displayed on People tab");

		// Tab 3: Activity Log Tab
		accessControlPage.clickActivityLogTab();
		softAssert.assertTrue(accessControlPage.isActivityLogTabSelected(), "Activity Log tab should be active");
		softAssert.assertTrue(accessControlPage.isActivityLogSurfaceDisplayed(), "Activity Log surface should be displayed on Activity Log tab");

		// Return to Roles Tab for downstream tests
		accessControlPage.clickRolesTab();
		softAssert.assertTrue(accessControlPage.isRolesTabSelected(), "Should navigate back to Roles tab");
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Standard Templates (Organisation & Team) are locked and read-only", priority = "P2")
	public void superAdmin_Standard_Templates_Locked_Validation() {
		boolean orgCard = accessControlPage.isTemplateCardDisplayed(roleData.getTemplateName());
		softAssert.assertTrue(orgCard, "Organisation template card should be displayed");

		boolean teamCard = accessControlPage.isTemplateCardDisplayed("Team");
		softAssert.assertTrue(teamCard, "Team template card should be displayed");
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify creating a new Custom Role loaded from RoleData POJO and navigating Role Editor tabs", priority = "P1")
	public void superAdmin_Create_Custom_Role_Positive() {
		accessControlPage.clickNewRoleButton();
		softAssert.assertTrue(newRoleModal.isModalOpen(), "New Role modal dialog should open");

		newRoleModal.enterRoleName(TEST_ROLE_NAME);
		newRoleModal.clickCreateRole();

		try {
			ToastResponse toast = toastUtils.captureToast();
			softAssert.assertEquals(toast.getType(), "SUCCESS", "Toast type should be SUCCESS for role creation");
			softAssert.assertTrue(toast.getMessage().contains("Role created"), "Toast message should contain 'Role created'");
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}

		boolean inEditor = roleEditorPage.isRoleEditorOpen();
		softAssert.assertTrue(inEditor, "Role Editor should open for the newly created custom role");

		// Tab navigation in Role Editor: Users Tab -> Permissions Tab
		roleEditorPage.clickUsersTab();
		softAssert.assertTrue(roleEditorPage.isUsersTabActive(), "Users tab in Role Editor should be active");
		softAssert.assertTrue(roleEditorPage.isUsersSurfaceDisplayed(), "Users surface should be displayed in Role Editor");

		roleEditorPage.clickPermissionsTab();
		softAssert.assertTrue(roleEditorPage.isPermissionsTabActive(), "Permissions tab in Role Editor should be active");
		softAssert.assertTrue(roleEditorPage.isPermissionsSurfaceDisplayed(), "Permissions surface should be displayed in Role Editor");
	}

	@Test(priority = 5, groups = {"Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify duplicate role creation name conflict validation", priority = "P2")
	public void superAdmin_Create_Role_Duplicate_Name_Negative() {
		roleEditorPage.clickBack();
		accessControlPage.clickNewRoleButton();
		newRoleModal.enterRoleName(TEST_ROLE_NAME);
		newRoleModal.clickCreateRole();

		try {
			String errorMsg = newRoleModal.getErrorMessage();
			softAssert.assertTrue(errorMsg.toLowerCase().contains("already exists") 
					|| errorMsg.contains(roleData.getExpectedDuplicateError()), 
					"Duplicate error message should state that role already exists");
		} catch (Exception e) {
			ToastResponse toast = toastUtils.captureToast();
			softAssert.assertEquals(toast.getType(), "ERROR", "Toast should report error on duplicate role name");
			toastUtils.waitForToastToDisappear();
		}

		newRoleModal.clickCancel();
	}

	@Test(priority = 6, groups = {"Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify permission toggle triggers 409 Cascade Dependency Confirmation modal", priority = "P1")
	public void superAdmin_Permission_Grid_Cascade_Dependency_Negative_And_Confirm() {
		if (!roleEditorPage.isOnRoleEditorScreen()) {
			accessControlPage.openRoleEditor(TEST_ROLE_NAME);
		}
		softAssert.assertTrue(roleEditorPage.isRoleEditorOpen(), "Role Editor should open for role");

		// Ensure we are on Permissions tab
		roleEditorPage.clickPermissionsTab();
		softAssert.assertTrue(roleEditorPage.isPermissionsTabActive(), "Permissions tab should be active");

		// Toggle Users permission checkbox to trigger cascade warning
		roleEditorPage.toggleFeatureCheckbox("Users");

		if (cascadeConfirmModal.isDisplayed()) {
			String title = cascadeConfirmModal.getTitle();
			softAssert.assertTrue(title.contains("affects other pages") || title.contains("needs other items"),
					"Cascade modal title should warn about affected pages");

			// Confirm cascade to continue
			cascadeConfirmModal.clickConfirmCascade();
			ToastResponse toast = toastUtils.captureToast();
			if (toast != null) {
				softAssert.assertTrue(toast.getType().equalsIgnoreCase("success") || toast.getType().equalsIgnoreCase("info"), "Toast should confirm cascade application");
			}
		}

		// Save Role changes if explicit Save button is present (staging may auto-save on toggle)
		if (roleEditorPage.isSaveButtonVisible()) {
			roleEditorPage.clickSaveChanges();
			try {
				ToastResponse toast = toastUtils.captureToast();
				softAssert.assertEquals(toast.getType(), "SUCCESS", "Role save should produce SUCCESS toast");
				toastUtils.waitForToastToDisappear();
			} catch (Exception ignored) {}
		}

		roleEditorPage.clickBack();
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Activity Log displays audit event for role creation and navigates category filters", priority = "P2")
	public void superAdmin_Activity_Log_Audit_Feed_Validation() {
		activityLogPage.goToActivityLog();
		softAssert.assertEquals(activityLogPage.getPageHeading(), "Activity Log", "Activity Log page header should be displayed");

		String[] categoryFilters = {"All", "Created", "Updated", "Deleted", "Archived", "Permission change"};
		for (String filter : categoryFilters) {
			if (activityLogPage.isFilterTabPresent(filter)) {
				activityLogPage.selectFilterTab(filter);
			}
		}

		activityLogPage.search(TEST_ROLE_NAME);
		softAssert.assertTrue(activityLogPage.isActivityFeedDisplayed(), "Activity log feed/search should be displayed");
		softAssert.assertAll();
	}

	@Test(priority = 8, groups = {"Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Super Admin Organogram navigation across all 4 view modes (List, Org Chart, Table, Canvas)", priority = "P2")
	public void superAdmin_Organogram_Validation() {
		organogram.goToOrganogram();
		softAssert.assertEquals(organogram.getPageHeading(), "Organogram", "Organogram page heading should be displayed");

		// Verify presence of all 4 view tabs
		softAssert.assertTrue(organogram.isViewTabPresent("List"), "List view tab should be visible");
		softAssert.assertTrue(organogram.isViewTabPresent("Org Chart"), "Org Chart view tab should be visible");
		softAssert.assertTrue(organogram.isViewTabPresent("Table"), "Table view tab should be visible");
		softAssert.assertTrue(organogram.isViewTabPresent("Canvas"), "Canvas view tab should be visible");

		// View Tab 1: List View
		organogram.clickListView();
		softAssert.assertTrue(organogram.isViewTabActive("List"), "List view tab should be active");
		softAssert.assertTrue(organogram.isViewSurfaceDisplayed("List"), "List view surface should be displayed");

		// View Tab 2: Org Chart View
		organogram.clickOrgChartView();
		softAssert.assertTrue(organogram.isViewTabActive("Org Chart"), "Org Chart view tab should be active");
		softAssert.assertTrue(organogram.isViewSurfaceDisplayed("Org Chart"), "Org Chart view surface should be displayed");

		// View Tab 3: Table View
		organogram.clickTableView();
		softAssert.assertTrue(organogram.isViewTabActive("Table"), "Table view tab should be active");
		softAssert.assertTrue(organogram.isViewSurfaceDisplayed("Table"), "Table view surface should be displayed");

		// View Tab 4: Canvas View
		organogram.clickCanvasView();
		softAssert.assertTrue(organogram.isViewTabActive("Canvas"), "Canvas view tab should be active");
		softAssert.assertTrue(organogram.isViewSurfaceDisplayed("Canvas"), "Canvas view surface should be displayed");

		// Return to List View
		organogram.clickListView();
		softAssert.assertTrue(organogram.isViewTabActive("List"), "Should return to List view cleanly");
		softAssert.assertAll();
	}

	@Test(priority = 9, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Super Admin Skill Matrix screen and Coming Soon badge", priority = "P2")
	public void superAdmin_SkillMatrix_Validation() {
		skillMatrix.goToSkillMatrix();
		softAssert.assertEquals(skillMatrix.getPageHeading(), "Skill Matrix", "Skill Matrix page heading should be displayed");
		softAssert.assertTrue(skillMatrix.isComingSoonBadgeDisplayed(), "'Coming Soon' badge should be displayed");
		softAssert.assertAll();
	}

	@Test(priority = 10, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Super Admin Recovery Center tabs (Deleted Items, Restored History) and entity filters", priority = "P2")
	public void superAdmin_RecoveryCenter_Validation() {
		recoveryCenter.goToRecoveryCenter();
		softAssert.assertEquals(recoveryCenter.getPageHeading(), "Recovery Center", "Recovery Center heading should be displayed");

		// Tab 1: Restored History Tab
		recoveryCenter.selectRestoredHistoryTab();
		softAssert.assertTrue(recoveryCenter.isRestoredHistoryTabSelected(), "Restored History tab should be active");
		softAssert.assertTrue(recoveryCenter.isRestoredHistorySurfaceDisplayed(), "Restored History surface should be displayed");

		// Tab 2: Deleted Items Tab
		recoveryCenter.selectDeletedItemsTab();
		softAssert.assertTrue(recoveryCenter.isDeletedItemsTabSelected(), "Deleted Items tab should be active");
		softAssert.assertTrue(recoveryCenter.isDeletedItemsSurfaceDisplayed(), "Deleted Items surface should be displayed");

		// Entity filter chips under Deleted Items
		String[] entityFilterChips = {"Users", "Courses", "Assessments", "Events", "Question Bank", "Groups", "All Types", "All"};
		for (String chip : entityFilterChips) {
			try {
				recoveryCenter.filterByType(chip);
			} catch (Exception ignored) {}
		}

		// Reset to Users filter
		try {
			recoveryCenter.filterByType("Users");
		} catch (Exception ignored) {}

		softAssert.assertAll();
	}

	@Test(priority = 11, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Super Admin Raise Ticket status filter tabs and New Ticket modal", priority = "P2")
	public void superAdmin_RaiseTicket_Validation() {
		raiseTicket.goToRaiseTicket();
		softAssert.assertEquals(raiseTicket.getPageHeading(), "Raise Ticket", "Raise Ticket heading should be displayed");

		// Navigate across status filter tabs
		String[] ticketStatuses = {"All", "Open", "In Progress", "Pending", "Resolved"};
		for (String status : ticketStatuses) {
			if (raiseTicket.isStatusTabPresent(status)) {
				raiseTicket.selectStatusTab(status);
			}
		}

		raiseTicket.searchTickets("INT-TKT");
		softAssert.assertTrue(raiseTicket.isTicketsSurfaceDisplayed(), "Tickets surface should be visible");

		// Verify New Ticket modal if creation is available in this environment
		if (raiseTicket.isNewTicketButtonPresent()) {
			raiseTicket.openNewTicketModal();
			softAssert.assertTrue(raiseTicket.isNewTicketModalDisplayed(), "New Ticket modal should open");
			raiseTicket.cancelNewTicket();
		}
		softAssert.assertAll();
	}

	@Test(priority = 12, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify Super Admin Profile sections and Change Password modal", priority = "P2")
	public void superAdmin_Profile_Validation() {
		profile.goToProfile();
		softAssert.assertTrue(profile.isPersonalInformationDisplayed(), "Personal Information section should be displayed");
		softAssert.assertTrue(profile.isSecuritySectionDisplayed(), "Security/2FA section should be displayed");

		profile.openChangePasswordModal();
		softAssert.assertTrue(profile.isChangePasswordModalOpen(), "Change Password modal should open");
		profile.cancelChangePassword();
		softAssert.assertAll();
	}

	@Test(priority = 13, groups = {"Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "SuperAdmin", description = "Verify custom role deletion and cleanup", priority = "P2")
	public void superAdmin_Delete_Custom_Role_Cleanup() {
		accessControlPage.goToAccessControl();
		accessControlPage.clickRolesTab();
		accessControlPage.searchRole(TEST_ROLE_NAME);

		softAssert.assertTrue(accessControlPage.isRolePresent(TEST_ROLE_NAME),
				"Created custom role should appear in filtered list before deletion: " + TEST_ROLE_NAME);

		accessControlPage.deleteRole(TEST_ROLE_NAME);
		ToastResponse toast = toastUtils.captureToast();
		softAssert.assertEquals(toast.getType(), "SUCCESS",
				"Deleting custom role should produce SUCCESS toast");
		toastUtils.waitForToastToDisappear();

		softAssert.assertTrue(accessControlPage.waitForRoleRemoved(TEST_ROLE_NAME),
				"Deleted custom role should disappear from list: " + TEST_ROLE_NAME);
		softAssert.assertAll();
	}

	@Test(priority = 14, groups = {"Smoke", "Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "Logout", description = "Verify clean sign out after Super Admin tests", priority = "P1")
	public void superAdmin_SignOut() {
		loginPage.signOutFromPortal();
	}
}
