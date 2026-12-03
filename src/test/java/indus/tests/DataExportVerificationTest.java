package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P2 Operational Data Assurance Suite: Data Export Verification.
 */
@Listeners(Listener.class)
public class DataExportVerificationTest extends BaseTest {

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "DataExport", "P2"})
	@TestInfo(author = "Shiva", module = "Reports", description = "Admin login and landing verification for Data Export tests", priority = "P2")
	public void admin_Login_For_Data_Export() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "DataExport", "P2"}, dependsOnMethods = {"admin_Login_For_Data_Export"})
	@TestInfo(author = "Shiva", module = "Reports", description = "Verify Compliance Reports export action button visibility and trigger execution", priority = "P2")
	public void reports_Compliance_Export_Button_Trigger_Validation() {
		adminInsightsManagement.verifyReportsAndClusterExport(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Data_Export"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Data Export tests", priority = "P2")
	public void admin_Data_Export_SignOut() {
		authManagement.signOut();
	}
}
