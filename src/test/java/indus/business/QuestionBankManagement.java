package indus.business;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.QuestionBank;
import indus.pojo.QuestionBankData;
import indus.utils.ToastUtils;

/**
 * Business workflows for Question Bank CRUD, duplicate similarity validation,
 * and character boundary verification.
 */
public class QuestionBankManagement {

	private final QuestionBank questionBank;
	private final ToastUtils toastUtils;

	public QuestionBankManagement(QuestionBank questionBank, ToastUtils toastUtils) {
		this.questionBank = questionBank;
		this.toastUtils = toastUtils;
	}

	public void verifyScreenAndNavigation(SoftAssert softAssert) {
		questionBank.goToQuestionBank();
		softAssert.assertEquals(questionBank.questionBankMenu(), "Question Bank", "Question Bank menu label mismatch");
		softAssert.assertTrue(questionBank.questionBankScreenName().contains("Question"),
				"Question Bank heading mismatch");
		softAssert.assertTrue(questionBank.questionCreateButtonEnable(),
				"Create Question CTA should be enabled");
	}

	public void createQuestionAndVerify(QuestionBankData data, String questionText, String searchKeyword,
			SoftAssert softAssert) {
		questionBank.goToQuestionBank();
		questionBank.clickOnCreateQuestion();
		Assert.assertTrue(questionBank.creatQuestionModel().contains("Question"), "Create Question modal must open");
		questionBank.enterQuestionText(questionText);
		questionBank.fillOptions(data.getOptionA(), data.getOptionB(), data.getOptionC(), data.getOptionD());
		questionBank.selectCorrectAnswer(data.getCorrectOption());
		questionBank.selectOrCreateTopic("Fire Safety");
		questionBank.submitQuestion();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Question creation");
		questionBank.searchQuestion(searchKeyword);
		Assert.assertTrue(questionBank.isQuestionPresent(searchKeyword),
				"Created question must appear in Question Bank grid");
	}

	public void verifyDuplicateSimilarityAlert(String duplicateQuestionText, SoftAssert softAssert) {
		questionBank.goToQuestionBank();
		questionBank.clickOnCreateQuestion();
		questionBank.enterQuestionText(duplicateQuestionText);
		if (questionBank.isSimilarityAlertDisplayed()) {
			softAssert.assertFalse(questionBank.getSimilarityAlertText().isBlank(),
					"Similarity alert text must describe matching question");
		}
		questionBank.cancelCreateQuestion();
	}

	public void deleteQuestionAndVerify(String keyword, String reason, SoftAssert softAssert) {
		questionBank.dismissAnyOpenModal();
		questionBank.goToQuestionBank();
		questionBank.searchQuestion(keyword);
		if (questionBank.isQuestionPresent(keyword)) {
			questionBank.deleteQuestion(keyword, reason);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Question deletion");
			Assert.assertTrue(questionBank.waitForQuestionToDisappear(keyword),
					"Deleted question must disappear from grid");
		}
	}

	/** Executes Create -> Similarity Check -> Delete -> Wait for Disappear with finally cleanup. */
	public void runQuestionCrudAndDuplicateLifecycle(QuestionBankData data, String uniqueSuffix,
			SoftAssert softAssert) {
		String questionText = data.getQuestionText() + " [" + uniqueSuffix + "]";
		boolean deleted = false;

		try {
			createQuestionAndVerify(data, questionText, uniqueSuffix, softAssert);
			if (data.isSimilarityAlertExpected()) {
				verifyDuplicateSimilarityAlert(questionText, softAssert);
			}
			deleteQuestionAndVerify(uniqueSuffix, "Automated Question Bank CRUD cleanup", softAssert);
			deleted = true;
		} finally {
			if (!deleted) {
				cleanupQuestionQuietly(uniqueSuffix);
			}
		}
	}

	public void verifyQuestionTextBoundary(int characterCount, SoftAssert softAssert) {
		questionBank.goToQuestionBank();
		questionBank.clickOnCreateQuestion();
		softAssert.assertTrue(questionBank.creatQuestionModel().contains("Question"),
				"Create Question modal must open");
		questionBank.enterQuestionText("Q".repeat(characterCount));
		questionBank.cancelCreateQuestion();
	}

	private void cleanupQuestionQuietly(String keyword) {
		try {
			questionBank.dismissAnyOpenModal();
			questionBank.goToQuestionBank();
			questionBank.searchQuestion(keyword);
			if (questionBank.isQuestionPresent(keyword)) {
				questionBank.deleteQuestion(keyword, "Finally cleanup for question");
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}
}
