package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.UserData;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * End-to-End Test Suite: Users -> Mass Edit Functionality.
 * Executes Select All, Clear, Add Role, Groups (Add), Deactivate,
 * Inactive tab Reactivate, and Bulk Delete (DELETE 2) as the final E2E scenario.
 */
@Listeners(Listener.class)
public class UsersMassEditTest extends BaseTest {

	private static final UserData USER_SEED = TestDataUtil.getSingleUserData();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E", "Users", "MassEdit", "P1"})
	@TestInfo(author = "Shiva", module = "Users - Mass Edit", description = "Admin login and landing verification for Users Mass Edit E2E flow", priority = "P1")
	public void admin_Login_For_Mass_Edit() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Smoke", "Sanity", "Regression", "E2E", "Users", "MassEdit", "P1"}, dependsOnMethods = {"admin_Login_For_Mass_Edit"})
	@TestInfo(author = "Shiva", module = "Users - Mass Edit", description = "Complete End-to-End Flow: Provision 2 synthetic users, Enter Mass Edit, Select All, Clear, Add Role, Groups Add/Remove, Deactivate, Inactive Tab Reactivate, Bulk Delete, and verify removal", priority = "P1")
	public void users_Mass_Edit_Complete_End_To_End_Flow() {
		usersManagement.executeCompleteMassEditE2E(USER_SEED, UNIQUE_SUFFIX, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Smoke", "Sanity", "Regression", "E2E", "Users", "MassEdit"}, dependsOnMethods = {"admin_Login_For_Mass_Edit"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Users Mass Edit End-to-End tests", priority = "P1")
	public void admin_Mass_Edit_SignOut() {
		authManagement.signOut();
	}
}
