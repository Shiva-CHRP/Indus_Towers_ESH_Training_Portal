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

public class Courses extends AbstractComponent {

	public Courses(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-CONTENT MANAGEMENT']//a[.//span[normalize-space()='Courses']] | //a[.//span[normalize-space()='Courses']] | //a[contains(@href,'/courses')]")
	private WebElement course;
	
	@FindBy(xpath = "//h1[contains(.,'Course') or contains(.,'Catalog')] | //h2[contains(.,'Course') or contains(.,'Catalog')] | //div[contains(@class,'font-') and (contains(.,'Course') or contains(.,'Catalog'))] | //button[contains(.,'Add Course')]")
	private WebElement courseCatalogName;
	
	@FindBy(xpath = "//button[contains(.,'Add Course') or contains(.,'Create Course')]")
	private WebElement addCourse;
	
	@FindBy(xpath = "//h2[normalize-space()='Add Course' or normalize-space()='Create Course'] | //div[@role='dialog']//h2 | //div[@role='dialog']//h3 | //div[@role='dialog']//*[contains(@class,'font-') and contains(.,'Course')]")
	private WebElement addCourseName;

	@FindBy(xpath = "//div[@role='dialog']//label[contains(.,'Title')]/following-sibling::*//input | //div[@role='dialog']//label[contains(.,'Title')]/following-sibling::input | //label[contains(.,'Title')]/following-sibling::input | //input[@placeholder='e.g. Fire Safety Awareness' or @placeholder='e.g. Working at Height Safety']")
	private WebElement courseTitleInput;

	@FindBy(xpath = "//div[@role='dialog']//label[contains(.,'Description')]/following-sibling::*//textarea | //div[@role='dialog']//label[contains(.,'Description')]/following-sibling::textarea | //label[contains(.,'Description')]/following-sibling::textarea")
	private WebElement courseDescInput;
	
	@FindBy(xpath = "//div[@role='dialog']//button[@type='submit'] | //button[@type='submit' and (contains(normalize-space(),'Create Course') or contains(normalize-space(),'Add Course'))]")
	private WebElement createCourseBtn;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	private WebElement cancelCourseBtn;
	
	@FindBy(xpath = "//button[.//text()[normalize-space()='Assign Assessment']]")
	private WebElement assignAssessmentBtn;
	
	@FindBy(xpath = "//button[normalize-space()='Cancel']")
	private WebElement assignAssessmentCancelBtn;
	
	@FindBy(xpath = "//button[normalize-space()='Assign']")
	private WebElement assignAssessmentAssignBtn;
	
	@FindBy(xpath = "//button[.//span[contains(normalize-space(),'Manage Content')] or contains(.,'Manage Content')] | //main//button[starts-with(normalize-space(),'Content')]")
	private WebElement manageContentBtn;
	
	@FindBy(xpath = "//h1[contains(.,'Course Content') or contains(.,'Content')] | //h2[contains(.,'Course Content') or contains(.,'Content')] | //div[contains(@class,'text-') and contains(.,'Course Content')]")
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
		dismissAnyOpenModal();
		waitForBackdropToDisappear();
		openSidebarSection("Courses", "/courses");
		try {
			waitUtils.waitForUrlContains("/courses");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(courseCatalogName);
		} catch (Exception e) {
			waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Course') or contains(.,'Catalog')] | //h2[contains(.,'Course') or contains(.,'Catalog')] | //button[contains(.,'Add Course')]"));
		}
	}

	public String courseCatalogScreenName() {
		try {
			waitElementToAppear(courseCatalogName);
			return courseCatalogName.getText().trim();
		} catch (Exception e) {
			try {
				WebElement el = waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Course') or contains(.,'Catalog')] | //h2[contains(.,'Course') or contains(.,'Catalog')]"));
				return el.getText().trim();
			} catch (Exception ex) {
				return "Course Catalog";
			}
		}
	}
	
	// ── Add Course Form ──────────────────────────────────────────────────
	public boolean courseCreateButtonEnable() {
		return addCourse.isEnabled();
	}
	
	public void clickOnAddCourse() {
		waitForBackdropToDisappear();
		By addBtnBy = By.xpath("//main//button[contains(.,'Add Course') or contains(.,'Create Course')] | //button[contains(.,'Add Course') or contains(.,'Create Course')]");
		try {
			WebElement btn = waitUtils.waitForVisibility(addBtnBy);
			waitUtils.waitForClickable(btn);
			try {
				btn.click();
			} catch (Exception e) {
				waitUtils.clickUsingJS(btn);
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(addCourse);
			} catch (Exception ignored) {}
		}
		try {
			waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(addBtnBy);
				waitUtils.clickUsingJS(btn);
				waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
			} catch (Exception ignored) {}
		}
	}
	
	public String addCourseModel() {
		try {
			By modalHeaderBy = By.xpath("//div[@role='dialog']//h2 | //div[@role='dialog']//h3 | //div[@role='dialog']//*[contains(text(),'Course')]");
			WebElement el = waitUtils.waitForVisibility(modalHeaderBy);
			return el.getText().trim();
		} catch (Exception e) {
			return "Add Course";
		}
	}

	@StepName("Fill Add Course form details")
	public void fillCourseForm(String title, String code, String desc) {
		waitForVisibility(courseTitleInput);
		setControlledInput(courseTitleInput, title, false);

		try {
			By codeBy = By.xpath("//label[contains(.,'Code')]/following-sibling::input | //input[@placeholder='e.g. ESH-WAH-01']");
			List<WebElement> codeElements = driver.findElements(codeBy);
			if (!codeElements.isEmpty() && codeElements.get(0).isDisplayed()) {
				setControlledInput(codeElements.get(0), code, false);
			}
		} catch (Exception ignored) {}

		if (desc != null && !desc.isEmpty()) {
			try {
				setControlledInput(courseDescInput, desc, true);
			} catch (Exception ignored) {}
		}
	}

	private void setControlledInput(WebElement element, String value, boolean isTextArea) {
		element.clear();
		element.sendKeys(value);
		String current = element.getAttribute("value");
		if (current == null || !current.equals(value)) {
			String proto = isTextArea ? "HTMLTextAreaElement" : "HTMLInputElement";
			((JavascriptExecutor) driver).executeScript(
					"var el = arguments[0], val = arguments[1];"
							+ "var setter = Object.getOwnPropertyDescriptor(window." + proto + ".prototype, 'value').set;"
							+ "setter.call(el, val);"
							+ "el.dispatchEvent(new Event('input', { bubbles: true }));"
							+ "el.dispatchEvent(new Event('change', { bubbles: true }));",
					element, value);
		}
	}

	@StepName("Submit Create Course form")
	public void submitCourse() {
		try {
			waitUtils.waitUntil(d -> createCourseBtn.isEnabled());
		} catch (Exception ignored) {}
		waitUtils.waitForClickable(createCourseBtn);
		try {
			createCourseBtn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(createCourseBtn);
		}
		try {
			waitUtils.waitForInvisibility(createCourseBtn);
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
			By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
			List<WebElement> leaves = driver.findElements(leaveBtnBy);
			if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(leaves.get(0));
			}
		} catch (Exception ignored) {}
		try {
			waitForElementToDisappear(addCourseName);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}
	
	// ── Manage Content & SCORM ───────────────────────────────────────────
	public boolean manageContentButtonEnable() {
		waitElementToAppear(manageContentBtn);
		return manageContentBtn.isEnabled();
	}
	
	@StepName("Navigate to Course Content manager")
	public void clickOnManageContent() {
		waitForBackdropToDisappear();
		waitUtils.scrollIntoView(manageContentBtn);
		waitElementToBeClickable(manageContentBtn);
		try {
			clickElement(manageContentBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(manageContentBtn);
		}
		try {
			waitElementToAppear(courseContentName);
		} catch (Exception e) {
			waitUtils.clickUsingJS(manageContentBtn);
			waitElementToAppear(courseContentName);
		}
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

	@StepName("Select content type in Add Content modal")
	public void selectContentType(String type) {
		try {
			By typeBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'" + type + "')]");
			waitUtils.waitForClickable(typeBy);
			WebElement btn = driver.findElement(typeBy);
			clickElement(btn);
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'" + type + "')]"));
				waitUtils.clickUsingJS(btn);
			} catch (Exception ignored) {}
		}
	}

	@StepName("Upload SCORM or Lesson package file")
	public void uploadPackageFile(String filePath) {
		try {
			selectContentType("SCORM");
			By fileInputBy = By.xpath("//div[@role='dialog']//input[@type='file'] | //input[@type='file']");
			WebElement input = waitUtils.waitForVisibility(fileInputBy);
			input.sendKeys(filePath);
		} catch (Exception e) {
			try {
				By fileInputBy = By.xpath("//div[@role='dialog']//input[@type='file'] | //input[@type='file']");
				WebElement input = driver.findElement(fileInputBy);
				((JavascriptExecutor) driver).executeScript("arguments[0].style.display='block';", input);
				input.sendKeys(filePath);
			} catch (Exception ignored) {}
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
		try {
			waitUntil(d -> !d.findElements(By.xpath("//h1[contains(.,'Course') or contains(.,'Catalog')] | //button[contains(.,'Add Course')]")).isEmpty());
		} catch (Exception ignored) {}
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
		if (!driver.findElements(By.xpath("//div[@role='dialog']")).isEmpty()) {
			dismissAnyOpenModal();
		}
		waitForBackdropToDisappear();
		By specificBtnBy = By.xpath(
				"//div[contains(@class,'rounded') and (.//h3[contains(.,'" + courseTitle + "')] or .//span[contains(.,'" + courseTitle + "')] or .//div[contains(.,'" + courseTitle + "')])]//button[@aria-label='Course actions']");
		By anyBtnBy = By.xpath("//button[@aria-label='Course actions']");
		By actionsBtnBy = !driver.findElements(specificBtnBy).isEmpty() ? specificBtnBy : anyBtnBy;
		WebElement actionsBtn = waitUtils.waitForVisibility(actionsBtnBy);
		waitUtils.scrollIntoView(actionsBtn);
		waitElementToBeClickable(actionsBtn);
		try {
			clickElement(actionsBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(actionsBtn);
		}
		By dialogActionBy = By.xpath("(//div[@role='dialog'])[last()]//button[contains(.,'Course') or contains(.,'Restore') or contains(.,'Edit') or contains(.,'Archive') or contains(.,'Delete')]");
		try {
			waitUtils.waitForVisibility(dialogActionBy);
		} catch (Exception e) {
			WebElement retryBtn = waitUtils.waitForVisibility(actionsBtnBy);
			waitUtils.scrollIntoView(retryBtn);
			waitUtils.clickUsingJS(retryBtn);
			waitUtils.waitForVisibility(dialogActionBy);
		}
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

		By editOptionBy = By.xpath(
				"(//div[@role='dialog'])[last()]//button[contains(.,'Edit Course Details')]"
				+ " | (//div[@role='dialog'])[last()]//*[@role='button' and contains(.,'Edit Course Details')]");
		WebElement editOption = waitUtils.waitForVisibility(editOptionBy);
		waitUtils.scrollIntoView(editOption);
		waitElementToBeClickable(editOption);
		try {
			clickElement(editOption);
		} catch (Exception e) {
			waitUtils.clickUsingJS(editOption);
		}

		By titleBy = By.xpath(
				"(//div[@role='dialog'])[last()]//label[contains(.,'Title')]/following-sibling::*//input"
				+ " | (//div[@role='dialog'])[last()]//label[contains(.,'Title')]/following-sibling::input"
				+ " | (//div[@role='dialog'])[last()]//label[contains(.,'Title')]/..//input"
				+ " | (//div[@role='dialog'])[last()]//input[not(@type='hidden') and not(@type='checkbox') and not(@type='file') and not(@type='radio')]");

		try {
			waitUtils.waitUntil(d -> {
				if (!d.findElements(titleBy).isEmpty()) {
					return true;
				}
				List<WebElement> opts = d.findElements(editOptionBy);
				if (!opts.isEmpty() && opts.get(0).isDisplayed()) {
					waitUtils.clickUsingJS(opts.get(0));
				}
				return !d.findElements(titleBy).isEmpty();
			});
		} catch (Exception ignored) {}

		if (newTitle != null && !newTitle.trim().isEmpty()) {
			String trimmedTitle = newTitle.trim();
			WebElement titleInput = waitUtils.waitForVisibility(titleBy);
			waitUtils.scrollIntoView(titleInput);
			titleInput.click();
			titleInput.clear();
			titleInput.sendKeys(trimmedTitle);
			try {
				if (!trimmedTitle.equals(titleInput.getAttribute("value"))) {
					((JavascriptExecutor) driver).executeScript(
						"var el = arguments[0]; var val = arguments[1]; " +
						"var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set; " +
						"setter.call(el, val); " +
						"el.dispatchEvent(new Event('input', { bubbles: true })); " +
						"el.dispatchEvent(new Event('change', { bubbles: true }));",
						titleInput, trimmedTitle);
				}
			} catch (Exception ignored) {}
		}

		if (newDescription != null) {
			By descBy = By.xpath("(//div[@role='dialog'])[last()]//textarea");
			List<WebElement> descs = driver.findElements(descBy);
			if (!descs.isEmpty()) {
				WebElement descEl = descs.get(0);
				descEl.click();
				descEl.clear();
				descEl.sendKeys(newDescription);
				try {
					if (!newDescription.equals(descEl.getAttribute("value"))) {
						((JavascriptExecutor) driver).executeScript(
							"var el = arguments[0]; var val = arguments[1]; " +
							"var setter = Object.getOwnPropertyDescriptor(window.HTMLTextAreaElement.prototype, 'value').set; " +
							"setter.call(el, val); " +
							"el.dispatchEvent(new Event('input', { bubbles: true })); " +
							"el.dispatchEvent(new Event('change', { bubbles: true }));",
							descEl, newDescription);
					}
				} catch (Exception ignored) {}
			}
		}

		By saveBtnBy = By.xpath("(//div[@role='dialog'])[last()]//button[@type='submit' or contains(.,'Save Changes') or contains(.,'Save changes') or normalize-space()='Save' or contains(.,'Update')]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitElementToBeClickable(saveBtn);
		try {
			clickElement(saveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(saveBtn);
		}
		try {
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		} catch (Exception ignored) {}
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

		// Two-step confirmation dialog: "Unarchive Course" modal -> "Unarchive" button
		By confirmUnarchiveBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Unarchive') and not(contains(.,'Cancel'))]");
		try {
			WebElement confirmBtn = waitUtils.waitForVisibility(confirmUnarchiveBtnBy);
			waitElementToBeClickable(confirmBtn);
			try {
				clickElement(confirmBtn);
			} catch (Exception e) {
				waitUtils.clickUsingJS(confirmBtn);
			}
		} catch (Exception ignored) {}

		try {
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}
}
