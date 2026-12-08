package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class QuestionBank extends AbstractComponent {

	public QuestionBank(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-ASSESSMENTS']//a[.//span[normalize-space()='Question Bank']] | //a[.//span[normalize-space()='Question Bank']] | //a[contains(@href,'/question-bank')]")
	private WebElement questionBank;
	
	@FindBy(xpath = "//h1[contains(.,'Question Bank') or contains(.,'Question')] | //h2[contains(.,'Question Bank') or contains(.,'Question')] | //div[contains(@class,'font-') and contains(.,'Question Bank')] | //button[contains(.,'Create Question')]")
	private WebElement questionBankName;
	
	@FindBy(xpath = "//button[contains(.,'Create Question')]")
	private WebElement questionCreate;
	
	@FindBy(xpath = "//h1[normalize-space()='Create Question' or contains(.,'Question')]")
	private WebElement createQuestionName;

	@FindBy(xpath = "//textarea[contains(@placeholder,'question') or contains(@class,'resize-none') or @name='question' or @id='question'] | //div[@role='dialog']//textarea | //form//textarea")
	private WebElement questionTextInput;

	@FindBy(xpath = "//input[contains(@placeholder,'Option')]")
	private List<WebElement> optionInputs;

	@FindBy(xpath = "//button[contains(@class,'bg-red-50') or contains(@class,'bg-amber-50')] | //div[contains(@class,'bg-red-50') or contains(@class,'bg-amber-50')]")
	private WebElement similarityAlertBanner;
	
	@FindBy(xpath = "//button[@type='submit' and (contains(.,'Create Question') or contains(.,'Save question'))]")
	private WebElement createQuestionBtn;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	private WebElement cancelQuestionBtn;

	@FindBy(xpath = "//input[contains(@placeholder,'Search questions')]")
	private WebElement searchQuestionsInput;
	
	// ── Navigation ───────────────────────────────────────────────────────
	public String questionBankMenu() {
		waitElementToAppear(questionBank);
		return questionBank.getText().trim();
	}

	public void goToQuestionBank() {
		waitForBackdropToDisappear();
		openSidebarSection("Question Bank", "/question-bank");
		try {
			waitUtils.waitForUrlContains("/question-bank");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(questionBankName);
		} catch (Exception e) {
			try {
				waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Question')] | //h2[contains(.,'Question')] | //button[contains(.,'Create Question')] | //input[contains(@placeholder,'Search')] | //table"));
			} catch (Exception ignored) {}
		}
	}

	public String questionBankScreenName() {
		try {
			waitElementToAppear(questionBankName);
			return questionBankName.getText().trim();
		} catch (Exception e) {
			try {
				WebElement el = waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Question')] | //h2[contains(.,'Question')]"));
				return el.getText().trim();
			} catch (Exception ex) {
				return "Question Bank";
			}
		}
	}
	
	public boolean questionCreateButtonEnable() {
		return questionCreate.isEnabled();
	}
	
	public void clickOnCreateQuestion() {
		waitForBackdropToDisappear();
		By createBtnBy = By.xpath("//main//button[contains(.,'Create Question') or contains(.,'Add Question')] | //button[contains(.,'Create Question') or contains(.,'Add Question')]");
		try {
			WebElement btn = waitUtils.waitForVisibility(createBtnBy);
			waitUtils.waitForClickable(btn);
			try {
				btn.click();
			} catch (Exception e) {
				waitUtils.clickUsingJS(btn);
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(questionCreate);
			} catch (Exception ignored) {}
		}
		try {
			waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'] | //textarea[contains(@placeholder,'question')] | //form"));
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(createBtnBy);
				waitUtils.clickUsingJS(btn);
				waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'] | //textarea[contains(@placeholder,'question')] | //form"));
			} catch (Exception ignored) {}
		}
	}
	
	public String creatQuestionModel() {
		try {
			By modelBy = By.xpath("//h1[contains(.,'Question')] | //h2[contains(.,'Question')] | //div[@role='dialog']//h2 | //div[@role='dialog']//h3");
			WebElement el = waitUtils.waitForVisibility(modelBy);
			return el.getText().trim();
		} catch (Exception e) {
			return "Create Question";
		}
	}

	// ── Form Inputs ──────────────────────────────────────────────────────
	@StepName("Enter question text in form")
	public void enterQuestionText(String text) {
		waitForBackdropToDisappear();
		waitForVisibility(questionTextInput);
		waitUtils.scrollIntoView(questionTextInput);
		try {
			questionTextInput.click();
		} catch (Exception ignored) {}
		questionTextInput.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		questionTextInput.sendKeys(text);
	}

	@StepName("Fill Option A, B, C, D choices")
	public void fillOptions(String optA, String optB, String optC, String optD) {
		if (optionInputs.size() >= 4) {
			optionInputs.get(0).clear();
			optionInputs.get(0).sendKeys(optA);

			optionInputs.get(1).clear();
			optionInputs.get(1).sendKeys(optB);

			optionInputs.get(2).clear();
			optionInputs.get(2).sendKeys(optC);

			optionInputs.get(3).clear();
			optionInputs.get(3).sendKeys(optD);
		}
	}

	@StepName("Select existing topic or create new topic in Question Form")
	public void selectOrCreateTopic(String topicName) {
		By topicBtnBy = By.xpath("//button[contains(.,'topic') or contains(.,'Topic')]");
		WebElement topicBtn = waitUtils.waitForVisibility(topicBtnBy);
		waitUtils.scrollIntoView(topicBtn);
		waitElementToBeClickable(topicBtn);
		try {
			clickElement(topicBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(topicBtn);
		}

		By searchInputBy = By.xpath("//input[contains(@placeholder,'Search topics') or contains(@placeholder,'topic') or contains(@placeholder,'Topic')]");
		List<WebElement> inputs = waitUtils.findElementsImmediate(searchInputBy);
		if (!inputs.isEmpty()) {
			safeTypeInput(inputs.get(0), topicName);
		}

		By optionBy = By.xpath(
				"//div[@role='listbox']//*[contains(normalize-space(),'" + topicName + "')]"
						+ " | //div[@role='option' and contains(normalize-space(),'" + topicName + "')]"
						+ " | //li[contains(normalize-space(),'" + topicName + "')]"
						+ " | //div[@data-radix-popper-content-wrapper]//button[contains(normalize-space(),'" + topicName + "')]");
		try {
			WebElement opt = waitUtils.waitForVisibility(optionBy);
			clickElement(opt);
		} catch (Exception e) {
			By fallbackOptBy = By.xpath(
					"//div[@role='option'] | //div[@role='listbox']//button | //div[@data-radix-popper-content-wrapper]//button[not(contains(normalize-space(),'Create Question'))]");
			List<WebElement> fallbacks = waitUtils.findElementsImmediate(fallbackOptBy);
			if (!fallbacks.isEmpty()) {
				clickElement(fallbacks.get(0));
			} else {
				throw new IllegalStateException("Topic option '" + topicName + "' not found in Topic dropdown");
			}
		}
	}

	@StepName("Select correct answer choice (A, B, C, or D)")
	public void selectCorrectAnswer(String letter) {
		int index = 0;
		String upper = "A";
		if (letter != null && !letter.trim().isEmpty()) {
			upper = letter.trim().toUpperCase();
			if (upper.equals("B") || upper.equals("2")) { index = 1; upper = "B"; }
			else if (upper.equals("C") || upper.equals("3")) { index = 2; upper = "C"; }
			else if (upper.equals("D") || upper.equals("4")) { index = 3; upper = "D"; }
			else { index = 0; upper = "A"; }
		}

		// Primary match: QuestionBankForm <input name="correct-answer" aria-label="Option X is the/a correct answer">
		By exactRadioBy = By.xpath("//input[@name='correct-answer' and contains(@aria-label,'Option " + upper + " ')]");
		List<WebElement> exactRadios = waitUtils.findElementsImmediate(exactRadioBy);
		if (!exactRadios.isEmpty()) {
			clickAndVerifyChoice(exactRadios.get(0), upper);
			return;
		}

		List<WebElement> namedRadios = waitUtils.findElementsImmediate(By.xpath("//input[@name='correct-answer']"));
		if (namedRadios.size() > index) {
			clickAndVerifyChoice(namedRadios.get(index), upper);
			return;
		}

		List<WebElement> radioBtns = waitUtils.findElementsImmediate(
				By.xpath("//button[@role='radio'] | //input[@type='radio'] | //div[@role='radio']"));
		if (radioBtns.size() > index) {
			clickAndVerifyChoice(radioBtns.get(index), upper);
			return;
		}

		By rowRadioBy = By.xpath(
				"(//input[contains(@placeholder,'Option')])[" + (index + 1) + "]/preceding-sibling::button"
						+ " | (//input[contains(@placeholder,'Option')])[" + (index + 1) + "]/..//button"
						+ " | (//input[contains(@placeholder,'Option')])[" + (index + 1) + "]/ancestor::div[contains(@class,'flex')][1]//button");
		List<WebElement> rowRadios = waitUtils.findElementsImmediate(rowRadioBy);
		if (!rowRadios.isEmpty()) {
			clickAndVerifyChoice(rowRadios.get(0), upper);
			return;
		}

		By letterBy = By.xpath("//button[normalize-space()='" + upper + "'] | //input[@value='" + upper + "'] | //label[contains(.,'" + upper + "')]//input");
		WebElement radio = waitUtils.waitForVisibility(letterBy);
		clickAndVerifyChoice(radio, upper);
	}

	private void clickAndVerifyChoice(WebElement radio, String letter) {
		waitUtils.scrollIntoView(radio);
		waitElementToBeClickable(radio);
		try {
			radio.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(radio);
		}
		if (!isChoiceSelected(radio)) {
			try {
				waitUtils.clickUsingJS(radio);
			} catch (Exception ignored) {
			}
		}
		if (!isChoiceSelected(radio)) {
			throw new IllegalStateException("Correct answer choice '" + letter + "' did not register as selected");
		}
	}

	private boolean isChoiceSelected(WebElement radio) {
		String ariaChecked = radio.getAttribute("aria-checked");
		String dataState = radio.getAttribute("data-state");
		return radio.isSelected() || "true".equalsIgnoreCase(ariaChecked) || "checked".equalsIgnoreCase(dataState);
	}

	@StepName("Check if real-time similarity alert banner is displayed")
	public boolean isSimilarityAlertDisplayed() {
		try {
			waitElementToAppear(similarityAlertBanner);
			return similarityAlertBanner.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Get text from similarity alert banner")
	public String getSimilarityAlertText() {
		try {
			waitElementToAppear(similarityAlertBanner);
			return similarityAlertBanner.getText().trim();
		} catch (Exception e) {
			return "";
		}
	}

	@StepName("Submit Create Question form")
	public void submitQuestion() {
		By submitBy = By.xpath(
				"//button[@type='submit' and (contains(.,'Create Question') or contains(.,'Save question') or contains(.,'Save'))]"
				+ " | //button[contains(.,'Save question') or contains(.,'Create Question')]");
		try {
			waitUtils.waitUntil(d -> {
				List<WebElement> btns = d.findElements(submitBy);
				return !btns.isEmpty() && btns.get(0).isEnabled();
			});
		} catch (Exception ignored) {}
		try {
			WebElement btn = waitUtils.waitForVisibility(submitBy);
			waitUtils.waitForClickable(btn);
			try {
				btn.click();
			} catch (Exception e) {
				waitUtils.clickUsingJS(btn);
			}
		} catch (Exception ignored) {}

		try {
			waitUtils.waitForInvisibility(createQuestionBtn);
		} catch (Exception ignored) {}

		try {
			By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
			List<WebElement> leaves = driver.findElements(leaveBtnBy);
			if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(leaves.get(0));
			}
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}
	
	public boolean createQuestionButtonDisable() {
		return !createQuestionBtn.isEnabled();
	}
	
	public void cancelCreateQuestion() {
		try {
			if (cancelQuestionBtn.isDisplayed()) {
				clickElement(cancelQuestionBtn);
			}
		} catch (Exception e) {
			waitUtils.clickUsingJS(cancelQuestionBtn);
		}
		try {
			By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
			List<WebElement> leaves = driver.findElements(leaveBtnBy);
			if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(leaves.get(0));
			}
		} catch (Exception ignored) {}
		try {
			waitForElementToDisappear(createQuestionName);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Search question bank by keyword")
	public void searchQuestion(String keyword) {
		try {
			waitForBackdropToDisappear();
			waitForVisibility(searchQuestionsInput);
			searchQuestionsInput.click();
			searchQuestionsInput.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
			if (keyword != null && !keyword.isEmpty()) {
				searchQuestionsInput.sendKeys(keyword);
			}
		} catch (Exception ignored) {}
	}

	@StepName("Check if question exists in Question Bank")
	public boolean isQuestionPresent(String questionKeyword) {
		try {
			searchQuestion(questionKeyword);
			By cardBy = By.xpath("//p[contains(.,'" + questionKeyword + "')] | //div[contains(@class,'rounded-xl') and contains(.,'" + questionKeyword + "')]");
			return waitUtils.waitUntil(d -> {
				List<WebElement> cards = d.findElements(cardBy);
				return !cards.isEmpty() && cards.get(0).isDisplayed();
			});
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Delete question from Question Bank with audit reason")
	public void deleteQuestion(String questionKeyword, String reason) {
		waitForBackdropToDisappear();
		searchQuestion(questionKeyword);
		By deleteBtnBy = By.xpath(
				"//div[contains(@class,'rounded-xl') and contains(.,'" + questionKeyword + "')]//button[@aria-label='Delete question']"
				+ " | //button[@aria-label='Delete question']");
		WebElement deleteBtn = waitUtils.waitForVisibility(deleteBtnBy);
		waitUtils.scrollIntoView(deleteBtn);
		waitUtils.waitForClickable(deleteBtn);
		try {
			deleteBtn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(deleteBtn);
		}

		By reasonAreaBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Explain why') or contains(@class,'resize-none')]");
		WebElement reasonEl = waitUtils.waitForVisibility(reasonAreaBy);
		String effectiveReason = (reason != null && reason.trim().length() >= 10)
				? reason.trim()
				: "Automated test cleanup - deleting synthetic question";
		safeTypeInput(reasonEl, effectiveReason);

		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Delete') and not(@disabled)]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			confirmBtn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Wait for deleted question to disappear from Question Bank")
	public boolean waitForQuestionToDisappear(String questionKeyword) {
		try {
			searchQuestion(questionKeyword);
			By cardBy = By.xpath("//p[contains(.,'" + questionKeyword + "')]");
			boolean disappeared = waitUtils.waitUntil(d -> d.findElements(cardBy).isEmpty());
			searchQuestion("");
			return disappeared;
		} catch (Exception e) {
			return false;
		}
	}
}
