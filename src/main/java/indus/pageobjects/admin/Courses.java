package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class Courses extends AbstractComponent {

	public Courses(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-CONTENT MANAGEMENT']//a[.//span[normalize-space()='Courses']]")
	private WebElement course;
	
	@FindBy(xpath = "//h1[normalize-space()='Course Catalog']")
	private WebElement courseCatalogName;
	
	@FindBy(xpath = "//button[normalize-space()='Add Course']")
	private WebElement addCourse;
	
	@FindBy(xpath = "//h2[normalize-space()='Add Course']")
	private WebElement addCourseName;

	@FindBy(xpath = "//label[contains(.,'Title')]/following-sibling::input | //input[@placeholder='e.g. Fire Safety Awareness' or @placeholder='e.g. Working at Height Safety']")
	private WebElement courseTitleInput;

	@FindBy(xpath = "//label[contains(.,'Description')]/following-sibling::textarea")
	private WebElement courseDescInput;
	
	@FindBy(xpath = "//button[@type='submit' and (contains(normalize-space(),'Create Course') or contains(normalize-space(),'Add Course'))]")
	private WebElement createCourseBtn;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	private WebElement cancelCourseBtn;
	
	@FindBy(xpath = "//button[.//text()[normalize-space()='Assign Assessment']]")
	private WebElement assignAssessmentBtn;
	
	@FindBy(xpath = "//button[normalize-space()='Cancel']")
	private WebElement assignAssessmentCancelBtn;
	
	@FindBy(xpath = "//button[normalize-space()='Assign']")
	private WebElement assignAssessmentAssignBtn;
	
	@FindBy(xpath = "//button[.//span[contains(normalize-space(),'Manage Content')] or contains(.,'Manage Content')]")
	private WebElement manageContentBtn;
	
	@FindBy(xpath = "//h1[normalize-space()='Course Content']")
	private WebElement courseContentName;
	
	@FindBy(xpath = "//button[normalize-space()='Add Content']")
	private WebElement addContent;

	@FindBy(xpath = "//input[@type='file']")
	private WebElement contentFileInput;
	
	@FindBy(xpath = "//button[normalize-space()='Cancel']")
	private WebElement addContentCancelBtn;
	
	@FindBy(xpath = "//button[normalize-space()='Upload All' or contains(.,'Upload')]")
	private WebElement addContentUploadAllBtn;
	
	@FindBy(xpath = "//a[@href='/admin/courses' and contains(.,'Back to Course Catalog')]")
	private WebElement backToCourseBtn;
	
	// ── Navigation ───────────────────────────────────────────────────────
	public String courseMenu() {
		waitElementToAppear(course);
		return course.getText().trim();
	}

	public void goToCourses() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(course);
		clickElement(course);
		waitElementToAppear(courseCatalogName);
	}

	public String courseCatalogScreenName() {
		waitElementToAppear(courseCatalogName);
		return courseCatalogName.getText().trim();
	}
	
	// ── Add Course Form ──────────────────────────────────────────────────
	public boolean courseCreateButtonEnable() {
		return addCourse.isEnabled();
	}
	
	public void clickOnAddCourse() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(addCourse);
		clickElement(addCourse);
		waitElementToAppear(addCourseName);
	}
	
	public String addCourseModel() {
		return addCourseName.getText().trim();
	}

	@StepName("Fill Add Course form details")
	public void fillCourseForm(String title, String code, String desc) {
		waitForVisibility(courseTitleInput);
		courseTitleInput.clear();
		courseTitleInput.sendKeys(title);

		try {
			By codeBy = By.xpath("//label[contains(.,'Code')]/following-sibling::input | //input[@placeholder='e.g. ESH-WAH-01']");
			List<WebElement> codeElements = driver.findElements(codeBy);
			if (!codeElements.isEmpty() && codeElements.get(0).isDisplayed()) {
				codeElements.get(0).clear();
				codeElements.get(0).sendKeys(code);
			}
		} catch (Exception ignored) {}

		if (desc != null && !desc.isEmpty()) {
			try {
				courseDescInput.clear();
				courseDescInput.sendKeys(desc);
			} catch (Exception ignored) {}
		}
	}

	@StepName("Submit Create Course form")
	public void submitCourse() {
		waitElementToBeClickable(createCourseBtn);
		clickElement(createCourseBtn);
		try {
			waitUtils.waitForInvisibility(addCourseName);
		} catch (Exception e) {
			try {
				if (cancelCourseBtn.isDisplayed()) {
					waitUtils.clickUsingJS(cancelCourseBtn);
				}
			} catch (Exception ignored) {}
		}
		waitForBackdropToDisappear();
	}
	
	public boolean createCourseButtonDisable() {
		return !createCourseBtn.isEnabled();
	}
	
	public void cancelCreateCourse() {
		try {
			if (cancelCourseBtn.isDisplayed()) {
				clickElement(cancelCourseBtn);
			}
		} catch (Exception e) {
			waitUtils.clickUsingJS(cancelCourseBtn);
		}
		try {
			waitForElementToDisappear(addCourseName);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}
	
	// ── Manage Content & SCORM ───────────────────────────────────────────
	public boolean manageContentButtonEnable() {
		return manageContentBtn.isEnabled();
	}
	
	@StepName("Navigate to Course Content manager")
	public void clickOnManageContent() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(manageContentBtn);
		clickElement(manageContentBtn);
		waitElementToAppear(courseContentName);
	}
	
	public String courseContentName() {
		waitElementToAppear(courseContentName);
		return courseContentName.getText().trim();
	}
	
	public void clickOnAddContent() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(addContent);
		clickElement(addContent);
	}

	@StepName("Upload SCORM or Lesson package file")
	public void uploadPackageFile(String filePath) {
		try {
			contentFileInput.sendKeys(filePath);
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].style.display='block';", contentFileInput);
			contentFileInput.sendKeys(filePath);
		}
	}
	
	public boolean uploadAllButtonDisable() {
		return !addContentUploadAllBtn.isEnabled();
	}
	
	public void cancelAddContent() {
		try {
			waitElementToBeClickable(addContentCancelBtn);
			clickElement(addContentCancelBtn);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}
	
	public void clickOnBackToCourses() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(backToCourseBtn);
		clickElement(backToCourseBtn);
		waitElementToAppear(courseCatalogName);
	}

	@StepName("Check if course card exists in catalog")
	public boolean isCoursePresent(String courseTitle) {
		try {
			By cardBy = By.xpath("//div[contains(@class,'rounded') and (.//h3[contains(.,'" + courseTitle + "')] or .//span[contains(.,'" + courseTitle + "')] or .//div[contains(.,'" + courseTitle + "')])] ");
			WebElement card = waitUtils.waitForVisibility(cardBy);
			return card != null && card.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Open course actions modal for specified course")
	public void openCourseActions(String courseTitle) {
		waitForBackdropToDisappear();
		By actionsBtnBy = By.xpath(
				"//div[contains(@class,'rounded') and (.//h3[contains(.,'" + courseTitle + "')] or .//span[contains(.,'" + courseTitle + "')] or .//div[contains(.,'" + courseTitle + "')])]//button[@aria-label='Course actions']"
				+ " | //button[@aria-label='Course actions']");
		WebElement actionsBtn = waitUtils.waitForVisibility(actionsBtnBy);
		waitElementToBeClickable(actionsBtn);
		try {
			clickElement(actionsBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(actionsBtn);
		}
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(.,'Course') or contains(.,'Restore') or contains(.,'Edit') or contains(.,'Archive') or contains(.,'Delete')]"));
	}

	@StepName("Delete course with audit reason from actions modal")
	public void deleteCourse(String courseTitle, String reason) {
		openCourseActions(courseTitle);

		// Click Delete Course option in the actions modal
		By deleteOptionBy = By.xpath("//div[@role='dialog']//button[contains(.,'Delete Course')]");
		WebElement deleteOption = waitUtils.waitForVisibility(deleteOptionBy);
		waitElementToBeClickable(deleteOption);
		try {
			clickElement(deleteOption);
		} catch (Exception e) {
			waitUtils.clickUsingJS(deleteOption);
		}

		// Fill reason for deletion (requires at least 10 characters)
		By reasonTextareaBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Explain why this course is being deleted') or contains(@class,'resize-none')]");
		WebElement reasonInput = waitUtils.waitForVisibility(reasonTextareaBy);
		reasonInput.clear();
		String effectiveReason = (reason != null && reason.trim().length() >= 10)
				? reason.trim()
				: "Automated regression cleanup - course deletion verification";
		reasonInput.sendKeys(effectiveReason);

		// Click confirm Delete Course button
		By confirmDeleteBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Delete Course') and not(@disabled)]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmDeleteBtnBy);
		waitElementToBeClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Wait for deleted course card to disappear from catalog")
	public boolean waitForCourseToDisappear(String courseTitle) {
		By cardBy = By.xpath("//div[contains(@class,'rounded') and (.//h3[contains(.,'" + courseTitle + "')] or .//span[contains(.,'" + courseTitle + "')] or .//div[contains(.,'" + courseTitle + "')])] ");
		try {
			return waitUtils.waitForInvisibility(cardBy);
		} catch (Exception e) {
			return driver.findElements(cardBy).isEmpty();
		}
	}

	@StepName("Switch to Archived courses tab")
	public void selectArchivedTab() {
		waitForBackdropToDisappear();
		By archivedTabBy = By.xpath("//button[normalize-space()='Archived']");
		WebElement tab = waitUtils.waitForVisibility(archivedTabBy);
		waitElementToBeClickable(tab);
		try {
			clickElement(tab);
		} catch (Exception e) {
			waitUtils.clickUsingJS(tab);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Switch to All courses tab")
	public void selectAllTab() {
		waitForBackdropToDisappear();
		By allTabBy = By.xpath("//button[normalize-space()='All']");
		WebElement tab = waitUtils.waitForVisibility(allTabBy);
		waitElementToBeClickable(tab);
		try {
			clickElement(tab);
		} catch (Exception e) {
			waitUtils.clickUsingJS(tab);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Edit course details from actions modal")
	public void editCourseDetails(String courseTitle, String newTitle, String newLanguage, String newDescription) {
		openCourseActions(courseTitle);

		By editOptionBy = By.xpath("//div[@role='dialog']//button[contains(.,'Edit Course Details')]");
		WebElement editOption = waitUtils.waitForVisibility(editOptionBy);
		waitElementToBeClickable(editOption);
		try {
			clickElement(editOption);
		} catch (Exception e) {
			waitUtils.clickUsingJS(editOption);
		}

		if (newTitle != null && !newTitle.trim().isEmpty()) {
			By titleBy = By.xpath("//div[@role='dialog']//input[@type='text']");
			WebElement titleInput = waitUtils.waitForVisibility(titleBy);
			titleInput.clear();
			titleInput.sendKeys(newTitle.trim());
		}

		if (newDescription != null) {
			By descBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Course description') or contains(@class,'resize-none')]");
			List<WebElement> descs = driver.findElements(descBy);
			if (!descs.isEmpty()) {
				descs.get(0).clear();
				descs.get(0).sendKeys(newDescription);
			}
		}

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[@type='submit' and (contains(.,'Save changes') or contains(.,'Save Changes'))]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitElementToBeClickable(saveBtn);
		try {
			clickElement(saveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(saveBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Archive course from actions modal")
	public void archiveCourse(String courseTitle) {
		openCourseActions(courseTitle);

		By archiveOptionBy = By.xpath("//div[@role='dialog']//button[contains(.,'Archive Course')]");
		WebElement archiveOption = waitUtils.waitForVisibility(archiveOptionBy);
		waitElementToBeClickable(archiveOption);
		try {
			clickElement(archiveOption);
		} catch (Exception e) {
			waitUtils.clickUsingJS(archiveOption);
		}

		By confirmArchiveBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Archive') and not(contains(.,'Cancel'))]");
		WebElement confirmArchiveBtn = waitUtils.waitForVisibility(confirmArchiveBtnBy);
		waitElementToBeClickable(confirmArchiveBtn);
		try {
			clickElement(confirmArchiveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmArchiveBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Unarchive / restore course from archived tab")
	public void unarchiveCourse(String courseTitle) {
		selectArchivedTab();
		openCourseActions(courseTitle);

		By unarchiveOptionBy = By.xpath("//div[@role='dialog']//button[contains(.,'Unarchive Course') or contains(.,'Restore')]");
		WebElement unarchiveOption = waitUtils.waitForVisibility(unarchiveOptionBy);
		waitElementToBeClickable(unarchiveOption);
		try {
			clickElement(unarchiveOption);
		} catch (Exception e) {
			waitUtils.clickUsingJS(unarchiveOption);
		}
		waitForBackdropToDisappear();
	}
}
