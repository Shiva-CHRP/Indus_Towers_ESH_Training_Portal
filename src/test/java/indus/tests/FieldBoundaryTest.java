package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;

/**
 * P2 Input Field Boundary Suite: Form Validation & Character Limits.
 */
@Listeners(Listener.class)
public class FieldBoundaryTest extends BaseTest {

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "Boundaries", "P2"})
	@TestInfo(author = "Shiva", module = "Boundaries", description = "Admin login and landing verification for Field Boundary tests", priority = "P2")
	public void admin_Login_For_Field_Boundary() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "Boundaries", "P2"}, dependsOnMethods = {"admin_Login_For_Field_Boundary"})
	@TestInfo(author = "Shiva", module = "Courses", description = "Verify Course Title boundary enforcement at 254, 255, and 256 characters", priority = "P2")
	public void course_Title_255_Character_Boundary_Validation() {
		courseManagement.verifyTitleBoundaryCharacters(softAssert, 254, 255, 256);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression", "Boundaries", "P2"}, dependsOnMethods = {"admin_Login_For_Field_Boundary"})
	@TestInfo(author = "Shiva", module = "Question Bank", description = "Verify Question Bank text area accommodates up to 1000 characters", priority = "P2")
	public void question_Text_1000_Character_Boundary_Validation() {
		questionBankManagement.verifyQuestionTextBoundary(1000, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Field_Boundary"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Field Boundary tests", priority = "P2")
	public void admin_Field_Boundary_SignOut() {
		authManagement.signOut();
	}
}
