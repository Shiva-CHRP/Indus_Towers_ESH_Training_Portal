package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P0 Data Integrity Test Suite: Geography Cascade Hierarchy Protection & Cleanup.
 */
@Listeners(Listener.class)
public class GeographyCascadeTest extends BaseTest {

	private static final String NAT_NAME = "PH4_CAS_NAT_" + UNIQUE_SUFFIX;
	private static final String CIR_NAME = "PH4_CAS_CIR_" + UNIQUE_SUFFIX;
	private static final String CLUS_NAME = "PH4_CAS_CLU_" + UNIQUE_SUFFIX;
	private static final String DIST_NAME = "PH4_CAS_DST_" + UNIQUE_SUFFIX;
	private static final String SITE_NAME = "PH4_CAS_SIT_" + UNIQUE_SUFFIX;

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "DataIntegrity", "P0"})
	@TestInfo(author = "Shiva", module = "Geography Cascade", description = "Admin login and landing verification for Geography Cascade tests", priority = "P0")
	public void admin_Login_For_Geography_Cascade() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "DataIntegrity", "P0"}, dependsOnMethods = {"admin_Login_For_Geography_Cascade"})
	@TestInfo(author = "Shiva", module = "Geography Cascade", description = "Verify Geography hierarchy creation top-down (National -> Circle -> Cluster -> District -> Site) and cascade cleanup integrity", priority = "P0")
	public void national_Deletion_Blocked_When_Active_Circles_Exist() {
		geographyHierarchyManager.verifyFullCascadeLifecycle(NAT_NAME, CIR_NAME, CLUS_NAME, DIST_NAME, SITE_NAME);
	}

	@Test(priority = 3, groups = {"Sanity", "Regression", "DataIntegrity", "P0"}, dependsOnMethods = {"national_Deletion_Blocked_When_Active_Circles_Exist"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Geography Cascade", description = "Ensure clean bottom-up teardown of any residual Geography cascade test records", priority = "P0")
	public void geography_Cascade_Bottom_Up_Cleanup() {
		geographyHierarchyManager.cleanupChainBottomUp(SITE_NAME, DIST_NAME, CLUS_NAME, CIR_NAME, NAT_NAME,
				"Safety bottom-up teardown");
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Geography_Cascade"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Geography Cascade tests", priority = "P1")
	public void admin_SignOut() {
		authManagement.signOut();
	}
}
