package indus.business;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Assessments;
import indus.pojo.AssessmentData;
import indus.utils.ToastUtils;

/**
 * Business workflows for Assessments policy checks (min 10 questions threshold, passing score boundaries).
 */
public class AssessmentManagement {

	private final WebDriver driver;
	private final Assessments assessments;
	private final ToastUtils toastUtils;

	public AssessmentManagement(WebDriver driver, Assessments assessments, ToastUtils toastUtils) {
		this.driver = driver;
		this.assessments = assessments;
		this.toastUtils = toastUtils;
	}

	public void verifyMinQuestionsPolicyAndPassingScoreBoundary(AssessmentData data, String uniqueSuffix,
			SoftAssert softAssert) {
		assessments.goToAssessments();
		Assert.assertTrue(assessments.assessmentScreenName().contains("Assessments"),
				"Assessments screen heading must be visible");

		assessments.clickOnCreateAssessment();
		Assert.assertTrue(assessments.creatAssessmentModel().contains("Create Assessment"),
				"Create Assessment form must open");

		String title = data.getAssessmentTitle() + " " + uniqueSuffix;
		assessments.fillAssessmentDetails(title, data.getDescription());
		assessments.selectQuestions(data.getInvalidQuestionSelectionCount());

		assertMinQuestionsPolicyEnforced(softAssert);

		if (assessments.isPassingScoreFieldPresent()) {
			assessments.enterPassingScore("150");
			softAssert.assertTrue(assessments.isPassingScoreErrorDisplayed() || assessments.createAssessmentButtonDisable(),
					"Passing score > 100% must show validation error or keep submit disabled");
		}

		assessments.cancelCreateAssessment();
	}

	public void verifyPassingScoreBoundariesOnly(SoftAssert softAssert) {
		assessments.goToAssessments();
		Assert.assertTrue(assessments.assessmentScreenName().contains("Assessments"),
				"Assessments screen heading must be visible");
		assessments.clickOnCreateAssessment();
		Assert.assertTrue(assessments.creatAssessmentModel().contains("Create Assessment"),
				"Create Assessment form must open");
		if (!assessments.isPassingScoreFieldPresent()) {
			assessments.cancelCreateAssessment();
			Assert.fail("Create Assessment form (/admin/assessments/new) does not render a Passing Score input in the current UI build");
		}
		assessments.enterPassingScore("101");
		softAssert.assertTrue(assessments.isPassingScoreErrorDisplayed() || assessments.createAssessmentButtonDisable(),
				"Passing score 101% must fail boundary validation");
		assessments.enterPassingScore("-1");
		softAssert.assertTrue(assessments.isPassingScoreErrorDisplayed() || assessments.createAssessmentButtonDisable(),
				"Negative passing score must fail boundary validation");
		assessments.cancelCreateAssessment();
	}

	public void verifyMinimumQuestionPoolThresholdOnly(int invalidCount, SoftAssert softAssert) {
		assessments.goToAssessments();
		assessments.clickOnCreateAssessment();
		Assert.assertTrue(assessments.creatAssessmentModel().contains("Create Assessment"),
				"Create Assessment form must open");
		assessments.fillAssessmentDetails("Pool Threshold Check", "Boundary verification");
		assessments.selectQuestions(invalidCount);
		assertMinQuestionsPolicyEnforced(softAssert);
		assessments.cancelCreateAssessment();
	}

	private void assertMinQuestionsPolicyEnforced(SoftAssert softAssert) {
		Assert.assertTrue(assessments.isMinQuestionsErrorDisplayed(),
				"Minimum 10-questions error must display when fewer than 10 questions are selected");
		if (!assessments.createAssessmentButtonDisable()) {
			assessments.submitAssessment();
			ToastAssertions.assertErrorOrKeyword(toastUtils, softAssert, "Minimum 10 questions policy",
					"10", "minimum", "at least", "question", "error", "required");
			softAssert.assertTrue(driver.getCurrentUrl().contains("/assessments/new"),
					"Submission with fewer than 10 questions must stay on /assessments/new");
		}
	}
}
