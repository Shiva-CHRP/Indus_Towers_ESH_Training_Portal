package indus.tests;

import java.io.File;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P1 High Priority Test Suite: Course Content Asset Processing & Upload Validation.
 */
@Listeners(Listener.class)
public class CourseAssetUploadTest extends BaseTest {

	private static final String SCORM_ZIP_PATH = new File("src/test/resources/fixtures/sample_scorm_12.zip").getAbsolutePath();
	private static final String DISALLOWED_SCRIPT_PATH = new File("src/test/resources/fixtures/disallowed_script.sh").getAbsolutePath();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "CourseAssets", "P1"})
	@TestInfo(author = "Shiva", module = "Course Assets", description = "Admin login and landing verification for Course Asset Upload tests", priority = "P1")
	public void admin_Login_For_Course_Asset_Upload() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "CourseAssets", "P1"}, dependsOnMethods = {"admin_Login_For_Course_Asset_Upload"})
	@TestInfo(author = "Shiva", module = "Course Assets", description = "Verify SCORM 1.2 ZIP package can be uploaded in Course Content Manager", priority = "P1")
	public void course_Scorm_Asset_Upload_Validation() {
		courseManagement.verifyScormAssetUpload(SCORM_ZIP_PATH, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression", "CourseAssets", "Security", "P1"}, dependsOnMethods = {"admin_Login_For_Course_Asset_Upload"})
	@TestInfo(author = "Shiva", module = "Course Assets", description = "Verify Course Content Manager prevents submission of disallowed executable script extensions (.sh)", priority = "P1")
	public void course_Disallowed_Script_Upload_Rejection() {
		courseManagement.verifyDisallowedScriptRejected(DISALLOWED_SCRIPT_PATH, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Course_Asset_Upload"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Course Asset Upload tests", priority = "P1")
	public void admin_Asset_Upload_SignOut() {
		authManagement.signOut();
	}
}
