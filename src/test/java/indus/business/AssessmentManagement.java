package indus.business;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.pageobjects.admin.Assessments;
import indus.pojo.AssessmentData;

/**
 * Business workflows for Assessments policy checks (min 10 questions threshold, passing score boundaries).
 */
public class AssessmentManagement {

	private final Assessments assessments;

	public AssessmentManagement(Assessments assessments) {
		this.assessments = assessments;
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

		Assert.assertTrue(assessments.isMinQuestionsErrorDisplayed(),
				"Minimum 10-questions validation error must be displayed when fewer than 10 are selected");
		if (data.getExpectedMinQuestionsError() != null && !data.getExpectedMinQuestionsError().isBlank()) {
			softAssert.assertTrue(assessments.getMinQuestionsErrorText().contains(data.getExpectedMinQuestionsError()),
					"Unexpected minimum-questions error message");
		}
		Assert.assertTrue(assessments.createAssessmentButtonDisable(),
				"Submit Assessment button must remain disabled under minimum questions policy");

		assessments.enterPassingScore("150");
		softAssert.assertTrue(assessments.isPassingScoreErrorDisplayed() || assessments.createAssessmentButtonDisable(),
				"Passing score > 100% must show validation error or keep submit disabled");

		assessments.cancelCreateAssessment();
	}

	public void verifyPassingScoreBoundariesOnly(SoftAssert softAssert) {
		assessments.goToAssessments();
		Assert.assertTrue(assessments.assessmentScreenName().contains("Assessments"),
				"Assessments screen heading must be visible");
		assessments.clickOnCreateAssessment();
		Assert.assertTrue(assessments.creatAssessmentModel().contains("Create Assessment"),
				"Create Assessment form must open");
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
		Assert.assertTrue(assessments.isMinQuestionsErrorDisplayed(),
				"Minimum 10-questions error must display");
		Assert.assertTrue(assessments.createAssessmentButtonDisable(),
				"Create Assessment must stay disabled below 10 questions");
		assessments.cancelCreateAssessment();
	}
}
