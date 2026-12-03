package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.AssessmentData;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * P1 High Priority Test Suite: Assessment Policy Boundary & Validation Testing.
 */
@Listeners(Listener.class)
public class AssessmentBoundaryTest extends BaseTest {

	private static final AssessmentData ASSESSMENT_SEED = TestDataUtil.getSingleAssessmentData();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "Assessments", "P1"})
	@TestInfo(author = "Shiva", module = "Assessments", description = "Admin login and landing verification for Assessment Boundary tests", priority = "P1")
	public void admin_Login_For_Assessment_Boundary() {
		authManagement.loginAsAdmin();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression", "Assessments", "Boundary", "P1"}, dependsOnMethods = {"admin_Login_For_Assessment_Boundary"})
	@TestInfo(author = "Shiva", module = "Assessments", description = "Verify Assessment creation form enforces passing score boundary rules (0-100%)", priority = "P1")
	public void assessment_Passing_Score_Boundary_Validation() {
		assessmentManagement.verifyPassingScoreBoundariesOnly(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression", "Assessments", "Boundary", "P1"}, dependsOnMethods = {"admin_Login_For_Assessment_Boundary"})
	@TestInfo(author = "Shiva", module = "Assessments", description = "Verify Assessment form disables submission when Question Pool count is below minimum policy threshold", priority = "P1")
	public void assessment_Question_Pool_Minimum_Threshold_Validation() {
		assessmentManagement.verifyMinimumQuestionPoolThresholdOnly(
				ASSESSMENT_SEED.getInvalidQuestionSelectionCount(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Smoke", "Sanity", "Regression"}, dependsOnMethods = {"admin_Login_For_Assessment_Boundary"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out after Assessment Boundary tests", priority = "P1")
	public void admin_Assessment_Boundary_SignOut() {
		authManagement.signOut();
	}
}
