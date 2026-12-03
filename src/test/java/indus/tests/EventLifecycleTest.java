package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P2 Operational Scheduling & Attendance Suite: In-Person Training Event Lifecycle.
 */
@Listeners(Listener.class)
public class EventLifecycleTest extends BaseTest {

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "Events", "P2"})
	@TestInfo(author = "Shiva", module = "Events", description = "Admin login and landing verification for Event Lifecycle tests", priority = "P2")
	public void admin_Login_For_Event_Lifecycle() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "Events", "P2"}, dependsOnMethods = {"admin_Login_For_Event_Lifecycle"})
	@TestInfo(author = "Shiva", module = "Events", description = "Verify In-Person Training Event Calendar view, Create Event modal fields, and Search", priority = "P2")
	public void events_Calendar_Navigation_And_Create_Modal_Validation() {
		eventsManagement.verifyEventScreenAndCreateModal("Safety", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Event_Lifecycle"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Event Lifecycle tests", priority = "P2")
	public void admin_Event_Lifecycle_SignOut() {
		authManagement.signOut();
	}
}
