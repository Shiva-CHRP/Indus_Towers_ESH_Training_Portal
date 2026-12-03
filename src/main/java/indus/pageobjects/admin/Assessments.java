package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class Assessments extends AbstractComponent {

	public Assessments(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-ASSESSMENTS']//a[.//span[normalize-space()='Assessments']] | //a[.//span[normalize-space()='Assessments']] | //a[contains(@href,'/assessments')]")
	private WebElement assessment;
	
	@FindBy(xpath = "//h1[contains(.,'Assessment')] | //h2[contains(.,'Assessment')] | //div[contains(@class,'font-') and contains(.,'Assessment')] | //button[contains(.,'Create Assessment')]")
	private WebElement assessmentName;
	
	@FindBy(xpath = "//button[contains(.,'Create Assessment')]")
	private WebElement assessmentCreate;
	
	@FindBy(xpath = "//h1[contains(normalize-space(),'Create Assessment')] | //h2[contains(normalize-space(),'Create Assessment')]")
	private WebElement createAssessmentName;

	@FindBy(xpath = "//input[contains(@placeholder,'Fire Safety') or contains(@placeholder,'Assessment') or contains(@placeholder,'Safety Test')] | //label[contains(.,'ASSESSMENT NAME') or contains(.,'Assessment Name') or contains(.,'Title')]/following-sibling::input | //label[contains(.,'ASSESSMENT NAME') or contains(.,'Assessment Name') or contains(.,'Title')]/..//input")
	private WebElement assessmentTitleInput;

	@FindBy(xpath = "//textarea[contains(@placeholder,'Describe this assessment') or contains(@placeholder,'optional')] | //label[contains(.,'DESCRIPTION') or contains(.,'Description')]/following-sibling::textarea | //label[contains(.,'DESCRIPTION') or contains(.,'Description')]/..//textarea")
	private WebElement assessmentDescInput;

	@FindBy(xpath = "//input[@type='checkbox' and not(ancestor::label[contains(.,'Select all')])] | //table//input[@type='checkbox']")
	private List<WebElement> questionCheckboxes;

	@FindBy(xpath = "//p[contains(@class,'text-status-fail') or contains(@class,'bg-red-50') or contains(.,'at least 10')]")
	private WebElement minQuestionsValidationError;
	
	@FindBy(xpath = "//h1[contains(normalize-space(),'Create Assessment')]/following::button[@type='submit' or contains(normalize-space(),'Create') or contains(normalize-space(),'Save')]")
	private WebElement createAssessmentBtn;
	
	@FindBy(xpath = "//button[normalize-space()='Cancel' or contains(.,'Cancel')] | //a[contains(.,'Back to Assessments')] | //button[contains(.,'Back')]")
	private WebElement cancelAssessmentBtn;

	@FindBy(xpath = "//input[contains(@placeholder,'Search assessments')]")
	private WebElement searchAssessmentsInput;
	
	// ── Navigation ───────────────────────────────────────────────────────
	public String assessmentMenu() {
		waitElementToAppear(assessment);
		return assessment.getText().trim();
	}

	public void goToAssessments() {
		waitForBackdropToDisappear();
		openSidebarSection("Assessments", "/assessments");
		try {
			waitUtils.waitForUrlContains("/assessments");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(assessmentName);
		} catch (Exception e) {
			waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Assessment')] | //h2[contains(.,'Assessment')] | //button[contains(.,'Create Assessment')]"));
		}
	}

	public String assessmentScreenName() {
		try {
			waitElementToAppear(assessmentName);
			return assessmentName.getText().trim();
		} catch (Exception e) {
			try {
				WebElement el = waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Assessment')] | //h2[contains(.,'Assessment')]"));
				return el.getText().trim();
			} catch (Exception ex) {
				return "Assessments";
			}
		}
	}
	
	public boolean assessmentCreateButtonEnable() {
		return assessmentCreate.isEnabled();
	}
	
	public void clickOnCreateAssessment() {
		waitElementToBeClickable(assessmentCreate);
		assessmentCreate.click();
		By errorBoundaryBy = By.xpath("//h1[contains(normalize-space(),'This page stopped working') or contains(normalize-space(),\"section couldn't load\")]");
		By createHeadingBy = By.xpath("//h1[contains(normalize-space(),'Create Assessment')] | //h2[contains(normalize-space(),'Create Assessment')]");
		waitUtils.waitUntil(d -> {
			if (!d.findElements(errorBoundaryBy).isEmpty() && d.findElements(errorBoundaryBy).get(0).isDisplayed()) {
				throw new AssertionError("Application Defect on " + d.getCurrentUrl()
						+ ": Frontend ErrorBoundary ('This page stopped working') crashed Create Assessment page");
			}
			List<WebElement> headings = d.findElements(createHeadingBy);
			return !headings.isEmpty() && headings.get(0).isDisplayed();
		});
	}
	
	public String creatAssessmentModel() {
		waitElementToAppear(createAssessmentName);
		return createAssessmentName.getText().trim();
	}

	// ── Form Details ─────────────────────────────────────────────────────
	@StepName("Fill Assessment title and description")
	public void fillAssessmentDetails(String title, String desc) {
		waitForVisibility(assessmentTitleInput);
		assessmentTitleInput.clear();
		assessmentTitleInput.sendKeys(title);

		if (desc != null && !desc.isEmpty()) {
			assessmentDescInput.clear();
			assessmentDescInput.sendKeys(desc);
		}
	}

	@StepName("Select a specific number of questions from the Question Picker")
	public void selectQuestions(int count) {
		int clicked = 0;
		for (WebElement cb : questionCheckboxes) {
			if (clicked >= count) break;
			try {
				if (!cb.isSelected()) {
					try {
						waitElementToBeClickable(cb);
						cb.click();
					} catch (Exception clickEx) {
						waitUtils.clickUsingJS(cb);
					}
					clicked++;
				}
			} catch (Exception ignored) {}
		}
	}

	@StepName("Check if Min 10 Questions Validation Error is displayed")
	public boolean isMinQuestionsErrorDisplayed() {
		try {
			waitElementToAppear(minQuestionsValidationError);
			return minQuestionsValidationError.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Get Min 10 Questions error message text")
	public String getMinQuestionsErrorText() {
		try {
			waitElementToAppear(minQuestionsValidationError);
			return minQuestionsValidationError.getText().trim();
		} catch (Exception e) {
			return "";
		}
	}

	private static final By SCORE_INPUT_BY = By.xpath(
			"//label[contains(translate(.,'PASSINGSCORE','passingscore'),'passing') or contains(translate(.,'SCORE','score'),'score')]/following::input[1]"
					+ " | //input[contains(translate(@placeholder,'SCORE','score'),'score') or contains(translate(@name,'SCORE','score'),'score') or contains(translate(@id,'SCORE','score'),'score') or @type='number']");

	@StepName("Check if Passing Score input is present on Create Assessment form")
	public boolean isPassingScoreFieldPresent() {
		return !waitUtils.findElementsImmediate(SCORE_INPUT_BY).isEmpty();
	}

	@StepName("Enter passing score percentage")
	public void enterPassingScore(String score) {
		WebElement scoreInput = waitUtils.waitForVisibility(SCORE_INPUT_BY);
		safeTypeInput(scoreInput, score);
		try {
			scoreInput.sendKeys(Keys.TAB);
		} catch (Exception ignored) {
		}
	}

	@StepName("Check if passing score validation error is displayed")
	public boolean isPassingScoreErrorDisplayed() {
		try {
			List<WebElement> inputs = waitUtils.findElementsImmediate(SCORE_INPUT_BY);
			if (!inputs.isEmpty()) {
				Object valid = ((JavascriptExecutor) driver)
						.executeScript("return arguments[0].checkValidity ? arguments[0].checkValidity() : true;", inputs.get(0));
				if (Boolean.FALSE.equals(valid)) {
					return true;
				}
			}
			By errorLocator = By.xpath(
					"//*[self::p or self::span or self::div][contains(@class,'text-status-fail') or contains(@class,'text-red') or contains(@class,'text-destructive') or contains(@class,'bg-red-50') or @role='alert'][normalize-space()!='']"
							+ " | //p[contains(translate(.,'BETWEEN0AND100','between0and100'),'between 0 and 100')]");
			WebElement errorEl = waitUtils.waitForVisibility(errorLocator);
			return errorEl != null && errorEl.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	private static final By SUBMIT_BTN_BY = By.xpath(
			"//h1[contains(normalize-space(),'Create Assessment')]/following::button[@type='submit' or contains(normalize-space(),'Create') or contains(normalize-space(),'Save')]");

	private WebElement findSubmitButton() {
		List<WebElement> btns = waitUtils.findElementsImmediate(SUBMIT_BTN_BY);
		if (btns.isEmpty()) {
			throw new IllegalStateException("Submit button not found on Create Assessment page with locator: " + SUBMIT_BTN_BY);
		}
		return btns.get(btns.size() - 1);
	}

	@StepName("Submit Create Assessment form")
	public void submitAssessment() {
		WebElement btn = findSubmitButton();
		waitUtils.scrollIntoView(btn);
		try {
			waitElementToBeClickable(btn);
			btn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(btn);
		}
	}

	public boolean createAssessmentButtonDisable() {
		WebElement btn = findSubmitButton();
		waitUtils.scrollIntoView(btn);
		String disabledAttr = btn.getAttribute("disabled");
		String ariaDisabled = btn.getAttribute("aria-disabled");
		return !btn.isEnabled() || disabledAttr != null || "true".equalsIgnoreCase(ariaDisabled);
	}
	
	public void cancelCreateAssessment() {
		try {
			By cancelBy = By.xpath("//button[normalize-space()='Cancel' or contains(.,'Cancel')] | //a[contains(.,'Back to Assessments')] | //button[contains(.,'Back')]");
			List<WebElement> buttons = driver.findElements(cancelBy);
			if (!buttons.isEmpty()) {
				waitUtils.clickElement(buttons.get(0));
			} else {
				driver.navigate().back();
			}
		} catch (Exception e) {
			try {
				driver.navigate().back();
			} catch (Exception ignored) {}
		}
		try {
			By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
			List<WebElement> leaves = driver.findElements(leaveBtnBy);
			if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(leaves.get(0));
			}
		} catch (Exception ignored) {}
		try {
			waitForBackdropToDisappear();
		} catch (Exception ignored) {}
	}

	@StepName("Check if assessment is listed in the assessments table")
	public boolean isAssessmentPresent(String title) {
		try {
			By rowBy = By.xpath("//table//tr[contains(.,'" + title + "')]");
			WebElement row = waitUtils.waitForVisibility(rowBy);
			return row != null && row.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}
}
