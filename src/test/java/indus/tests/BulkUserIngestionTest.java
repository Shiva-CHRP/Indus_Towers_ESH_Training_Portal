package indus.tests;

import java.io.File;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P1 High Priority Test Suite: Bulk User CSV Ingestion & Schema Parsing.
 */
@Listeners(Listener.class)
public class BulkUserIngestionTest extends BaseTest {

	private static final String VALID_CSV_PATH = new File("src/test/resources/fixtures/valid_users_10.csv").getAbsolutePath();
	private static final String MISSING_HEADERS_CSV_PATH = new File("src/test/resources/fixtures/missing_headers_users.csv").getAbsolutePath();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "BulkIngestion", "P1"})
	@TestInfo(author = "Shiva", module = "Bulk User Ingestion", description = "Admin login and landing verification for Bulk User Ingestion tests", priority = "P1")
	public void admin_Login_For_Bulk_Ingestion() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "BulkIngestion", "P1"}, dependsOnMethods = {"admin_Login_For_Bulk_Ingestion"})
	@TestInfo(author = "Shiva", module = "Bulk User Ingestion", description = "Verify Bulk Upload modal accepts valid multi-user CSV and enables ingestion", priority = "P1")
	public void bulk_User_Ingestion_Valid_Csv_Processing() {
		usersManagement.verifyBulkUploadValidCsv(VALID_CSV_PATH, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression", "BulkIngestion", "P1"}, dependsOnMethods = {"admin_Login_For_Bulk_Ingestion"})
	@TestInfo(author = "Shiva", module = "Bulk User Ingestion", description = "Verify Bulk Upload pre-flight validation alerts on CSV with missing mandatory header columns", priority = "P1")
	public void bulk_User_Ingestion_Missing_Mandatory_Headers_Rejected() {
		usersManagement.verifyBulkUploadMissingHeadersRejected(MISSING_HEADERS_CSV_PATH, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Bulk_Ingestion"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Bulk User Ingestion tests", priority = "P1")
	public void admin_Bulk_Ingest_SignOut() {
		authManagement.signOut();
	}
}
