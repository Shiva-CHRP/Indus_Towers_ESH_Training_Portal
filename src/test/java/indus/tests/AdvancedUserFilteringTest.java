package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P2 Operational Search & Filtering Suite: Advanced Multi-Predicate User Filtering.
 */
@Listeners(Listener.class)
public class AdvancedUserFilteringTest extends BaseTest {

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "UserFiltering", "P2"})
	@TestInfo(author = "Shiva", module = "User Management", description = "Admin login and landing verification for User Filtering tests", priority = "P2")
	public void admin_Login_For_Advanced_Filtering() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "UserFiltering", "P2"}, dependsOnMethods = {"admin_Login_For_Advanced_Filtering"})
	@TestInfo(author = "Shiva", module = "User Management", description = "Verify User Management role tab navigation and search conjunction", priority = "P2")
	public void user_Management_Multi_Tab_And_Search_Conjunction_Validation() {
		usersManagement.verifyRoleTabsAndSearchConjunction("Sharma", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Advanced_Filtering"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after User Filtering tests", priority = "P2")
	public void admin_Filtering_SignOut() {
		authManagement.signOut();
	}
}
