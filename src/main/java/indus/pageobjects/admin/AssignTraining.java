package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class AssignTraining extends AbstractComponent {

	public AssignTraining(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}
	
	@FindBy(xpath = "//div[@id='sidebar-group-CONTENT MANAGEMENT']//a[.//span[normalize-space()='Assign Training']]")
	private WebElement assignTraining;
	
	@FindBy(xpath = "//h1[normalize-space()='Assign Training']")
	private WebElement assignTrainingName;
	
	@FindBy(xpath = "//button[contains(.,'Assign Training') or contains(.,'Assign Course')]")
	private WebElement addAssignTraining;
	
	@FindBy(xpath = "//input[@type='checkbox' and not(@disabled)]")
	private WebElement selectCheckbox;

	@FindBy(xpath = "//table//input[@type='checkbox']")
	private List<WebElement> allCheckboxes;
	
	@FindBy(xpath = "//button[normalize-space()='Next' or contains(.,'Next')]")
	private WebElement nextBtn;
	
	@FindBy(xpath = "//button[contains(normalize-space(),'Assign training') or contains(normalize-space(),'Assign Training') or contains(normalize-space(),'Confirm')]")
	private WebElement assignTrainingBtn;
	
	@FindBy(xpath = "//button[contains(normalize-space(),'Back to Members')]")
	private WebElement backToMembersBtn;
	
	@FindBy(xpath = "//button[contains(normalize-space(),'Back to Courses')]")
	private WebElement backToCoursesBtn;
	
	@FindBy(xpath = "//a[@href='/admin/assign' and contains(.,'Back to Courses')]")
	private WebElement backToAssignTraining;
	
	@FindBy(xpath = "//button[@type='button' and contains(normalize-space(),'View Detail')]")
	private WebElement viewDetailBtn;
	
	@FindBy(xpath = "//button[.//span[normalize-space()='Add Individuals'] or contains(.,'Add Individuals')]")
	private WebElement addIndividuals;
	
	@FindBy(xpath = "//button[.//span[normalize-space()='Add Group'] or contains(.,'Add Group')]")
	private WebElement addGroups;

	@FindBy(xpath = "//input[@type='date' or contains(@placeholder,'deadline') or contains(@class,'date')]")
	private WebElement deadlineInput;

	// ── Navigation ───────────────────────────────────────────────────────
	public String assignTrainingMenu() {
		waitElementToAppear(assignTraining);
		return assignTraining.getText().trim();
	}

	public void goToAssignTraining() {
		waitForBackdropToDisappear();
		if (!driver.findElements(By.xpath("//a[.//span[normalize-space()='Assign Training']]")).isEmpty()) {
			openSidebarSection("Assign Training", "/assign");
		} else {
			openSidebarSection("Assign", "/assign");
		}
		waitElementToAppear(assignTrainingName);
	}

	public String assignTrainingName() {
		waitElementToAppear(assignTrainingName);
		return assignTrainingName.getText().trim();
	}
	
	public boolean addAssignTrainingButtonEnable() {
		return addAssignTraining.isEnabled();
	}
	
	public void clickOnAssignTraining() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(addAssignTraining);
		clickElement(addAssignTraining);
		waitElementToAppear(nextBtn);
	}
	
	// ── Wizard Step 1: Courses Selection ─────────────────────────────────
	@StepName("Select first course in Assign Wizard Step 1")
	public void selectFirstCourse() {
		try {
			By courseRowBy = By.xpath("//div[contains(@class,'max-h-[480px]')]//button[not(@disabled) and .//input[@type='checkbox']]");
			WebElement courseRow = waitUtils.waitForVisibility(courseRowBy);
			scrollToElement(courseRow);
			clickElement(courseRow);
		} catch (Exception e) {
			By cb = By.xpath("//input[@type='checkbox' and not(@disabled)]");
			WebElement checkbox = waitUtils.waitForVisibility(cb);
			waitUtils.clickUsingJS(checkbox);
		}
	}

	@StepName("Click Next button in wizard")
	public void clickNextButton() {
		By nextBy = By.xpath("//button[normalize-space()='Next' or contains(.,'Next')]");
		waitUtils.waitForClickable(nextBy);
		WebElement btn = driver.findElement(nextBy);
		clickElement(btn);
	}

	// ── Wizard Step 2: Audience Selection ────────────────────────────────
	@StepName("Select first audience member / group in Step 2")
	public void selectAudienceMember() {
		try {
			By memberRowBy = By.xpath("//div[contains(@class,'max-h-[480px]')]//button[not(@disabled) and .//input[@type='checkbox']]");
			WebElement memberRow = waitUtils.waitForVisibility(memberRowBy);
			scrollToElement(memberRow);
			clickElement(memberRow);
		} catch (Exception e) {
			By cb = By.xpath("//input[@type='checkbox' and not(@disabled)]");
			List<WebElement> cbs = driver.findElements(cb);
			if (!cbs.isEmpty()) {
				waitUtils.clickUsingJS(cbs.get(0));
			}
		}
	}

	// ── Wizard Step 3: Deadline & Confirmation ───────────────────────────
	@StepName("Confirm and submit training assignment in Step 3")
	public void confirmAssignment() {
		waitElementToBeClickable(assignTrainingBtn);
		clickElement(assignTrainingBtn);
		waitForBackdropToDisappear();
	}
	
	public boolean assignTrainingButtonEnable() {
		return assignTrainingBtn.isEnabled();
	}
	
	public void clickOnBackToMembers() {
		waitElementToBeClickable(backToMembersBtn);
		clickElement(backToMembersBtn);
	}

	public void clickOnBackToCourses() {
		waitElementToBeClickable(backToCoursesBtn);
		clickElement(backToCoursesBtn);
	}

	public void backToCoursesPage() {
		waitElementToBeClickable(backToAssignTraining);
		clickElement(backToAssignTraining);
	}
	
	public void clickOnViewDetailOnCard() {
		waitElementToBeClickable(viewDetailBtn);
		clickElement(viewDetailBtn);
	}
	
	@StepName("Open assignment detail for specified course")
	public void openCourseAssignmentDetail(String courseTitle) {
		waitForBackdropToDisappear();
		By detailBtnBy = By.xpath(
				"//div[contains(@class,'rounded') and .//div[contains(.,'" + courseTitle + "')]]//button[contains(.,'View Detail')]"
				+ " | //button[contains(normalize-space(),'View Detail')]");
		WebElement btn = waitUtils.waitForVisibility(detailBtnBy);
		waitElementToBeClickable(btn);
		try {
			clickElement(btn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(btn);
		}
		waitUtils.waitForVisibility(By.xpath("//button[contains(.,'Individuals')] | //button[contains(.,'Add Individuals')] | //h1"));
	}

	@StepName("Unassign first assigned member from course detail")
	public void unassignFirstAssignedMember() {
		waitForBackdropToDisappear();
		By memberCheckboxBy = By.xpath(
				"//input[@type='checkbox' and not(@disabled) and contains(@class,'accent-indus-green')]"
				+ " | //table//tbody//tr//input[@type='checkbox' and not(@disabled)]"
				+ " | //input[@type='checkbox' and not(@disabled)]");
		List<WebElement> checkboxes = driver.findElements(memberCheckboxBy);
		if (checkboxes.isEmpty()) {
			throw new IllegalStateException("No enrolled learners available to unassign");
		}

		// Select the target member checkbox
		WebElement targetCb = checkboxes.get(checkboxes.size() > 1 ? checkboxes.size() - 1 : 0);
		scrollToElement(targetCb);
		if (!targetCb.isSelected()) {
			waitUtils.clickUsingJS(targetCb);
		}

		// Click the red 'Delete <count>' toolbar button
		By deleteActionBtnBy = By.xpath("//button[contains(.,'Delete') and .//*[local-name()='svg']]");
		WebElement deleteActionBtn = waitUtils.waitForVisibility(deleteActionBtnBy);
		waitElementToBeClickable(deleteActionBtn);
		try {
			clickElement(deleteActionBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(deleteActionBtn);
		}

		// Confirm in dialog: 'Remove <count>'
		By confirmModalRemoveBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Remove') and not(@disabled)]");
		WebElement confirmRemoveBtn = waitUtils.waitForVisibility(confirmModalRemoveBtnBy);
		waitElementToBeClickable(confirmRemoveBtn);
		try {
			clickElement(confirmRemoveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmRemoveBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Unassign specific learner by Employee ID or Name")
	public void unassignLearnerByEmployeeId(String empIdOrName) {
		waitForBackdropToDisappear();
		By rowCheckboxBy = By.xpath(
				"//tr[contains(.,'" + empIdOrName + "')]//input[@type='checkbox' and not(@disabled)]"
				+ " | //div[contains(@class,'divide-y')]//div[contains(.,'" + empIdOrName + "')]//input[@type='checkbox' and not(@disabled)]");
		WebElement targetCb = waitUtils.waitForVisibility(rowCheckboxBy);
		scrollToElement(targetCb);
		if (!targetCb.isSelected()) {
			waitUtils.clickUsingJS(targetCb);
		}

		By deleteActionBtnBy = By.xpath("//button[contains(.,'Delete') and .//*[local-name()='svg']]");
		WebElement deleteActionBtn = waitUtils.waitForVisibility(deleteActionBtnBy);
		waitElementToBeClickable(deleteActionBtn);
		try {
			clickElement(deleteActionBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(deleteActionBtn);
		}

		By confirmModalRemoveBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Remove') and not(@disabled)]");
		WebElement confirmRemoveBtn = waitUtils.waitForVisibility(confirmModalRemoveBtnBy);
		waitElementToBeClickable(confirmRemoveBtn);
		try {
			clickElement(confirmRemoveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmRemoveBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Get count of enrolled individual learners in detail view")
	public int getEnrolledLearnersCount() {
		try {
			By indTabBy = By.xpath("//button[contains(.,'Individuals (')]");
			WebElement tab = waitUtils.waitForVisibility(indTabBy);
			String text = tab.getText();
			String countStr = text.replaceAll("[^0-9]", "");
			return countStr.isEmpty() ? 0 : Integer.parseInt(countStr);
		} catch (Exception e) {
			return 0;
		}
	}
	
	public boolean addIndividualsButton() {
		return addIndividuals.isEnabled();
	}
	
	public boolean addGroupsButton() {
		return addGroups.isEnabled();
	}
}
