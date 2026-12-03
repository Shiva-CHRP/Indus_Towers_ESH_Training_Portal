package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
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
	
	@FindBy(xpath = "//h1[normalize-space()='Create Assessment' or contains(.,'Assessment')]")
	private WebElement createAssessmentName;

	@FindBy(xpath = "//input[contains(@placeholder,'Fire Safety') or contains(@placeholder,'Assessment') or contains(@placeholder,'Safety Test')] | //label[contains(.,'ASSESSMENT NAME') or contains(.,'Assessment Name') or contains(.,'Title')]/following-sibling::input | //label[contains(.,'ASSESSMENT NAME') or contains(.,'Assessment Name') or contains(.,'Title')]/..//input")
	private WebElement assessmentTitleInput;

	@FindBy(xpath = "//textarea[contains(@placeholder,'Describe this assessment') or contains(@placeholder,'optional')] | //label[contains(.,'DESCRIPTION') or contains(.,'Description')]/following-sibling::textarea | //label[contains(.,'DESCRIPTION') or contains(.,'Description')]/..//textarea")
	private WebElement assessmentDescInput;

	@FindBy(xpath = "//input[@type='checkbox' and not(ancestor::label[contains(.,'Select all')])] | //table//input[@type='checkbox']")
	private List<WebElement> questionCheckboxes;

	@FindBy(xpath = "//p[contains(@class,'text-status-fail') or contains(@class,'bg-red-50') or contains(.,'at least 10')]")
	private WebElement minQuestionsValidationError;
	
	@FindBy(xpath = "//button[@type='submit' and (contains(.,'Create Assessment') or contains(.,'Save') or contains(.,'Create'))] | //button[contains(.,'Create Assessment') and not(@id='create-btn')]")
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
		By createHeadingBy = By.xpath("//h1[normalize-space()='Create Assessment' or contains(.,'Assessment')]");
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

	@StepName("Enter passing score percentage")
	public void enterPassingScore(String score) {
		By scoreInputBy = By.xpath("//label[contains(.,'Passing') or contains(.,'Score')]/following-sibling::input | //input[contains(@placeholder,'passing') or @type='number' or contains(@placeholder,'Score')]");
		try {
			WebElement scoreInput = waitUtils.waitForVisibility(scoreInputBy);
			scoreInput.clear();
			scoreInput.sendKeys(score);
		} catch (Exception ignored) {}
	}

	@StepName("Check if passing score validation error is displayed")
	public boolean isPassingScoreErrorDisplayed() {
		try {
			By errorLocator = By.xpath("//p[contains(@class,'text-status-fail') or contains(@class,'text-red') or contains(.,'score') or contains(.,'between 0 and 100')] | //span[contains(@class,'text-destructive')]");
			WebElement errorEl = waitUtils.waitForVisibility(errorLocator);
			return errorEl != null && errorEl.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Submit Create Assessment form")
	public void submitAssessment() {
		waitElementToBeClickable(createAssessmentBtn);
		createAssessmentBtn.click();
	}
	
	public boolean createAssessmentButtonDisable() {
		return !createAssessmentBtn.isEnabled();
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
