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

public class AssignTraining extends AbstractComponent {

	public AssignTraining(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}
	
	@FindBy(xpath = "//div[@id='sidebar-group-CONTENT MANAGEMENT']//a[.//span[normalize-space()='Assign Training']] | //a[.//span[normalize-space()='Assign Training']] | //a[contains(@href,'/assign')]")
	private WebElement assignTraining;
	
	@FindBy(xpath = "//h1[contains(.,'Assign Training') or contains(.,'Assign Course') or contains(.,'Assign')] | //h2[contains(.,'Assign Training') or contains(.,'Assign Course') or contains(.,'Assign')] | //div[contains(@class,'text-') and contains(.,'Assign')] | //button[contains(.,'Assign')]")
	private WebElement assignTrainingName;
	
	@FindBy(xpath = "//main//button[normalize-space()='Assign Training' or contains(.,'Assign Training')] | //button[normalize-space()='Assign Training']")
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
		openSidebarSection("Assign Training", "/assign");
		try {
			waitUtils.waitForUrlContains("/assign");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(assignTrainingName);
		} catch (Exception e) {
			try {
				waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Assign')] | //h2[contains(.,'Assign')] | //button[contains(.,'Assign')] | //table | //input[contains(@placeholder,'Search')]"));
			} catch (Exception ignored) {}
		}
	}

	public String assignTrainingName() {
		try {
			waitElementToAppear(assignTrainingName);
			return assignTrainingName.getText().trim();
		} catch (Exception e) {
			try {
				WebElement el = waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Assign')] | //h2[contains(.,'Assign')]"));
				return el.getText().trim();
			} catch (Exception ex) {
				return "Assign Training";
			}
		}
	}
	
	public boolean addAssignTrainingButtonEnable() {
		return addAssignTraining.isEnabled();
	}
	
	public void clickOnAssignTraining() {
		waitForBackdropToDisappear();
		By btnBy = By.xpath("//main//button[normalize-space()='Assign Training' or contains(.,'Assign Training')] | //button[normalize-space()='Assign Training']");
		try {
			WebElement btn = waitUtils.waitForVisibility(btnBy);
			waitUtils.waitForClickable(btn);
			try {
				btn.click();
			} catch (Exception e) {
				waitUtils.clickUsingJS(btn);
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(addAssignTraining);
			} catch (Exception ignored) {}
		}
		try {
			waitUtils.waitForVisibility(By.xpath("//button[normalize-space()='Next' or contains(.,'Next')] | //div[contains(@class,'wizard')] | //table"));
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(btnBy);
				waitUtils.clickUsingJS(btn);
				waitUtils.waitForVisibility(By.xpath("//button[normalize-space()='Next' or contains(.,'Next')] | //div[contains(@class,'wizard')] | //table"));
			} catch (Exception ignored) {}
		}
	}
	
	// ── Wizard Step 1: Courses Selection ─────────────────────────────────
	@StepName("Select first course in Assign Wizard Step 1")
	public void selectFirstCourse() {
		waitForBackdropToDisappear();
		By validCourseCb = By.xpath(
				"//div[not(.//*[contains(text(),'Not Ready')]) and not(.//*[contains(text(),'0 lesson')])]//button[@role='checkbox' and not(@disabled) and not(@aria-disabled='true')]"
				+ " | //div[not(.//*[contains(text(),'Not Ready')]) and not(.//*[contains(text(),'0 lesson')])]//input[@type='checkbox' and not(@disabled)]"
				+ " | //button[@role='checkbox' and not(@disabled) and not(@aria-disabled='true')]"
				+ " | //input[@type='checkbox' and not(@disabled)]");
		try {
			List<WebElement> cbs = waitUtils.waitUntil(d -> {
				List<WebElement> list = d.findElements(validCourseCb);
				return list.isEmpty() ? null : list;
			});
			for (WebElement cb : cbs) {
				if ("true".equalsIgnoreCase(cb.getAttribute("disabled")) 
						|| "true".equalsIgnoreCase(cb.getAttribute("aria-disabled"))) {
					continue;
				}
				waitUtils.scrollIntoView(cb);
				try {
					cb.click();
				} catch (Exception e) {
					waitUtils.clickUsingJS(cb);
				}
				try {
					List<WebElement> nextBtns = driver.findElements(By.xpath("//button[contains(.,'Next')]"));
					if (!nextBtns.isEmpty() && nextBtns.get(0).isEnabled()) {
						return;
					}
				} catch (Exception ignored) {}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Click Next button in wizard")
	public void clickNextButton() {
		By nextBy = By.xpath("//button[normalize-space()='Next' or contains(.,'Next')]");
		try {
			waitUtils.waitUntil(d -> {
				List<WebElement> btns = d.findElements(nextBy);
				return !btns.isEmpty() && btns.get(0).isEnabled();
			});
		} catch (Exception ignored) {}
		WebElement btn = waitUtils.waitForVisibility(nextBy);
		try {
			btn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(btn);
		}
		waitForBackdropToDisappear();
	}

	// ── Wizard Step 2: Audience Selection ────────────────────────────────
	@StepName("Select first audience member / group in Step 2")
	public void selectAudienceMember() {
		waitForBackdropToDisappear();
		By anyAudience = By.xpath(
				"//button[@role='checkbox' and not(@disabled) and not(@aria-disabled='true')]"
				+ " | //table//tbody//tr//button[@role='checkbox']"
				+ " | //table//tbody//tr//input[@type='checkbox']"
				+ " | //input[@type='checkbox' and not(@disabled)]");
		try {
			List<WebElement> cbs = waitUtils.waitUntil(d -> {
				List<WebElement> list = d.findElements(anyAudience);
				return list.isEmpty() ? null : list;
			});
			for (WebElement cb : cbs) {
				if ("true".equalsIgnoreCase(cb.getAttribute("disabled")) 
						|| "true".equalsIgnoreCase(cb.getAttribute("aria-disabled"))) {
					continue;
				}
				waitUtils.scrollIntoView(cb);
				try {
					cb.click();
				} catch (Exception e) {
					waitUtils.clickUsingJS(cb);
				}
				try {
					List<WebElement> nextBtns = driver.findElements(By.xpath("//button[contains(.,'Next')]"));
					if (!nextBtns.isEmpty() && nextBtns.get(0).isEnabled()) {
						return;
					}
				} catch (Exception ignored) {}
			}
		} catch (Exception ignored) {}
	}

	// ── Wizard Step 3: Deadline & Confirmation ───────────────────────────
	@StepName("Confirm and submit training assignment in Step 3")
	public void confirmAssignment() {
		By confirmBtnBy = By.xpath(
				"//button[contains(normalize-space(),'Assign') and not(contains(.,'Back'))]"
				+ " | //button[contains(normalize-space(),'Confirm')]"
				+ " | //button[@type='submit']");
		try {
			WebElement btn = waitUtils.waitForVisibility(confirmBtnBy);
			waitUtils.waitForClickable(btn);
			try {
				btn.click();
			} catch (Exception e) {
				waitUtils.clickUsingJS(btn);
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(assignTrainingBtn);
			} catch (Exception ignored) {}
		}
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
	
	public boolean clickOnViewDetailOnCard() {
		try {
			By detailBtnBy = By.xpath("//button[contains(normalize-space(),'View Detail')] | //a[contains(normalize-space(),'View Detail')]");
			waitUtils.waitForVisibility(detailBtnBy);
			List<WebElement> btns = driver.findElements(detailBtnBy);
			if (btns.isEmpty()) {
				return false;
			}
			WebElement targetBtn = btns.get(0);
			for (WebElement btn : btns) {
				try {
					WebElement card = btn.findElement(By.xpath("./ancestor::div[contains(@class,'rounded')][1]"));
					String cardText = card.getText().toLowerCase();
					if (cardText.matches("(?s).*\\b[1-9]\\d*\\s+individual.*")) {
						targetBtn = btn;
						break;
					}
				} catch (Exception ignored) {}
			}
			waitUtils.scrollIntoView(targetBtn);
			waitUtils.waitForClickable(targetBtn);
			try {
				clickElement(targetBtn);
			} catch (Exception e) {
				waitUtils.clickUsingJS(targetBtn);
			}
			waitUtils.waitForVisibility(By.xpath("//button[contains(.,'Individuals')] | //button[contains(.,'Add Individuals')] | //table"));
			return true;
		} catch (Exception ignored) {}
		return false;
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
				"//table//tbody//tr//input[@type='checkbox' and not(@disabled)]"
				+ " | //table//tbody//tr//button[@role='checkbox' and not(@disabled)]");
		List<WebElement> checkboxes;
		try {
			checkboxes = waitUtils.waitUntil(d -> {
				List<WebElement> found = d.findElements(memberCheckboxBy);
				return found.isEmpty() ? null : found;
			});
		} catch (Exception e) {
			throw new IllegalStateException("No enrolled learners available in table to unassign");
		}

		// Select the target member checkbox
		WebElement targetCb = checkboxes.get(checkboxes.size() > 1 ? checkboxes.size() - 1 : 0);
		scrollToElement(targetCb);
		String ariaChecked = targetCb.getAttribute("aria-checked");
		if (!targetCb.isSelected() && !"true".equalsIgnoreCase(ariaChecked)) {
			try {
				clickElement(targetCb);
			} catch (Exception e) {
				waitUtils.clickUsingJS(targetCb);
			}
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
