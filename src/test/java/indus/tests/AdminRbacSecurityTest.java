package indus.tests;

import java.util.Arrays;
import java.util.Collections;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P0 Security & RBAC Suite: Admin Boundary & Role Escalation Prevention.
 */
@Listeners(Listener.class)
public class AdminRbacSecurityTest extends BaseTest {

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "Security", "P0"})
	@TestInfo(author = "Shiva", module = "Security & RBAC", description = "Admin login verification prior to RBAC boundary testing", priority = "P0")
	public void admin_Login_For_Rbac_Validation() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "Security", "P0"}, dependsOnMethods = {"admin_Login_For_Rbac_Validation"})
	@TestInfo(author = "Shiva", module = "Security & RBAC", description = "Verify standard Admin is blocked from accessing SuperAdmin Access Control portal directly via URL", priority = "P0")
	public void admin_Direct_Access_To_SuperAdmin_AccessControl_Blocked() {
		superAdminManagement.verifyRoutesBlockedForAdmin(
				Arrays.asList("/super-admin/access-control", "/super-admin/activity-log"),
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression", "Security", "P0"}, dependsOnMethods = {"admin_Login_For_Rbac_Validation"})
	@TestInfo(author = "Shiva", module = "Security & RBAC", description = "Verify standard Admin is blocked from accessing Role Editor routes via URL manipulation", priority = "P0")
	public void admin_Direct_Access_To_Role_Editor_Blocked() {
		superAdminManagement.verifyRoutesBlockedForAdmin(
				Collections.singletonList("/super-admin/roles/new"),
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Rbac_Validation"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after RBAC validation tests", priority = "P0")
	public void admin_Rbac_SignOut() {
		authManagement.signOut();
	}
}
