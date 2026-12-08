package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.RoleData;
import indus.pojo.SupportTicketData;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * Super Admin Portal Functional, Access Control, Permission Cascade & Operational Suite.
 */
@Listeners(Listener.class)
public class SuperAdminTest extends BaseTest {

	private static final RoleData ROLE_DATA = TestDataUtil.getSingleRoleData();
	private static final SupportTicketData TICKET_DATA = TestDataUtil.getSingleSupportTicketData();
	private String createdCustomRoleName;

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Super Admin Auth", description = "Verify SuperAdmin login with 2FA OTP and landing on Access Control")
	public void superAdmin_Login_With_2FA() {
		authManagement.loginAsSuperAdminWith2FA();
	}

	@Test(priority = 2, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Access Control", description = "Verify Access Control surface tabs (Roles, People, Activity Log)")
	public void superAdmin_AccessControl_Surface_Validation() {
		superAdminManagement.verifyAccessControlOverviewAndTabs(ROLE_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Access Control", description = "Verify built-in Standard Role Templates are locked against deletion")
	public void superAdmin_Standard_Templates_Locked_Validation() {
		superAdminManagement.verifyStandardTemplatesLocked(ROLE_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Role Management", description = "Verify creating a custom role and confirming visibility on Access Control")
	public void superAdmin_Create_Custom_Role_Positive() {
		createdCustomRoleName = superAdminManagement.createCustomRoleAndReturnName(ROLE_DATA, UNIQUE_SUFFIX, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 5, groups = {"Regression"}, dependsOnMethods = {"superAdmin_Create_Custom_Role_Positive"})
	@TestInfo(author = "Shiva", module = "Role Management", description = "Verify duplicate custom role creation is rejected cleanly")
	public void superAdmin_Create_Role_Duplicate_Name_Negative() {
		superAdminManagement.verifyDuplicateRoleNameNegative(createdCustomRoleName, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 6, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"superAdmin_Create_Custom_Role_Positive"})
	@TestInfo(author = "Shiva", module = "Permission Matrix", description = "Verify permission checkbox toggles, cascade confirmation modal handling, and saving changes")
	public void superAdmin_Permission_Grid_Cascade_Dependency_Negative_And_Confirm() {
		superAdminManagement.verifyPermissionGridCascadeAndSave(
				createdCustomRoleName, ROLE_DATA.getPermissions(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Activity Log", description = "Verify Activity Log audit feed, search, and tabs")
	public void superAdmin_Activity_Log_Audit_Feed_Validation() {
		superAdminManagement.verifyActivityLogAuditTrail(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 8, groups = {"Sanity", "Regression", "E2E"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Organogram", description = "Verify SuperAdmin Organogram views and search")
	public void superAdmin_Organogram_Validation() {
		adminInsightsManagement.verifyOrganogramViews("Sharma", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 9, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Skill Matrix", description = "Verify SuperAdmin Skill Matrix landing and competency sections")
	public void superAdmin_SkillMatrix_Validation() {
		adminInsightsManagement.verifySkillMatrix(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 10, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Recovery Center", description = "Verify SuperAdmin Recovery Center Deleted Items & Restored History tabs")
	public void superAdmin_RecoveryCenter_Validation() {
		adminInsightsManagement.verifyRecoveryCenterNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 11, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Device Management", description = "Verify SuperAdmin Device Management tabs, Sign-in rules button, and search")
	public void superAdmin_DeviceManagement_Validation() {
		adminInsightsManagement.verifyDeviceManagement(true, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 12, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Helpdesk", description = "Verify SuperAdmin Helpdesk tabs, ticket modal, and search")
	public void superAdmin_RaiseTicket_Validation() {
		adminInsightsManagement.verifyRaiseTicketValidation(TICKET_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 13, groups = {"Sanity", "Regression"}, dependsOnMethods = {"superAdmin_Login_With_2FA"})
	@TestInfo(author = "Shiva", module = "Profile", description = "Verify SuperAdmin Profile sections and Change Password modal")
	public void superAdmin_Profile_Validation() {
		adminInsightsManagement.verifyProfileAndChangePasswordModal(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 14, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"superAdmin_Create_Custom_Role_Positive"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Role Management", description = "Clean delete of synthetic custom role created during suite")
	public void superAdmin_Delete_Custom_Role_Cleanup() {
		superAdminManagement.deleteCustomRoleAndVerify(createdCustomRoleName, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 15, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"superAdmin_Login_With_2FA"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out from SuperAdmin portal")
	public void superAdmin_SignOut() {
		authManagement.signOut();
	}
}
