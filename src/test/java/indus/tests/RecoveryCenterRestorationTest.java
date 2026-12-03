package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P0 Disaster Recovery Test Suite: Recovery Center End-to-End Restoration.
 */
@Listeners(Listener.class)
public class RecoveryCenterRestorationTest extends BaseTest {

	private static final String TEST_COURSE_TITLE = "PH4_REC_CRS_" + UNIQUE_SUFFIX;
	private static final String TEST_COURSE_CODE = "REC-" + (System.currentTimeMillis() % 10000);

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "Recovery", "P0"})
	@TestInfo(author = "Shiva", module = "Recovery Center", description = "Admin login and landing verification for Recovery Center restoration test", priority = "P0")
	public void admin_Login_For_Recovery_Restoration() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "Recovery", "E2E", "P0"}, dependsOnMethods = {"admin_Login_For_Recovery_Restoration"})
	@TestInfo(author = "Shiva", module = "Recovery Center", description = "Verify complete round-trip: Soft-delete Course, verify in Recovery Center, restore, and verify reappearance in Course Catalog", priority = "P0")
	public void course_Soft_Delete_And_Recovery_Center_Restoration_Lifecycle() {
		courseManagement.runSoftDeleteAndRecoveryRestoreLifecycle(TEST_COURSE_TITLE, TEST_COURSE_CODE, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Recovery_Restoration"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Recovery Center restoration tests", priority = "P1")
	public void admin_SignOut() {
		authManagement.signOut();
	}
}
