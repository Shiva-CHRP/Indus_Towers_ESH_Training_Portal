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

public class Department extends AbstractComponent {

	public Department(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='Department']] | //a[.//span[normalize-space()='Department']] | //a[contains(@href,'/department')]")
	WebElement department;
	
	@FindBy(xpath = "//h1[normalize-space()='Departments']")
	WebElement departmentScreenName;
	
	@FindBy(xpath = "//button[normalize-space()='Add Department']")
	WebElement departmentAdd;
	
	@FindBy(xpath = "//h2[normalize-space()='Add Department']")
	WebElement addDepartmentPopup;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Title')]/following-sibling::input")
	WebElement title;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Description')]/following-sibling::textarea")
	WebElement description;
	
	@FindBy(xpath = "//button[@type='submit' and (normalize-space()='Add Department' or normalize-space()='Save changes')]")
	WebElement submit;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	WebElement cancel;

	@FindBy(xpath = "//input[contains(@placeholder,'Search')]")
	WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr/td[1]")
	List<WebElement> departmentNames;

	// ── Menu & Navigation ────────────────────────────────────────────────
	public String departmentMenu() {
		waitElementToAppear(department);
		return department.getText();
	}
	
	public void goToDepartment() {
		waitForBackdropToDisappear();
		openSidebarSection("Department", "/master/departments");
		try {
			waitUtils.waitForUrlContains("/departments");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(departmentScreenName);
		} catch (Exception e) {
			waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Department')] | //h2[contains(.,'Department')] | //button[contains(.,'Add Department')]"));
		}
	}
	
	public String departmentScreenName() {
		return departmentScreenName.getText();
	}
	
	// ── Modal & Fields ───────────────────────────────────────────────────
	public boolean departmentAddButtonEnable() {
		waitElementToAppear(departmentAdd);
		return departmentAdd.isEnabled();
	}
	
	public void clickAddDepartment() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(departmentAdd);
		clickElement(departmentAdd);
		waitElementToAppear(addDepartmentPopup);
	}
	
	public String addDepartmentModel() {
		return addDepartmentPopup.getText();
	}
	
	public boolean departmentTitle() {
		return title.isEnabled();
	}
	
	public void inputDepartmentTitle(String dtitle) {
		waitForVisibility(title);
		title.clear();
		title.sendKeys(dtitle);
	}

	public void clearDepartmentTitle() {
		waitForVisibility(title);
		try {
			title.clear();
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].value='';", title);
		}
	}

	public String getDepartmentTitleValue() {
		return title.getAttribute("value");
	}
	
	public void inputDepartmentDescription(String desc) {
		waitForVisibility(description);
		description.sendKeys(desc);
	}
	
	public boolean addDepartmentButtonDisable() {
		return !submit.isEnabled();
	}

	public boolean isSubmitEnabled() {
		return submit.isEnabled();
	}
	
	public void createDeaprtment() {
		try {
			waitUtils.waitUntil(d -> submit.isEnabled());
		} catch (Exception ignored) {}
		try {
			waitUtils.waitForClickable(submit);
			clickElement(submit);
		} catch (Exception e) {
			waitUtils.clickUsingJS(submit);
		}
	}
	
	public void cancelAddDepartment() {
		try {
			if (cancel.isDisplayed()) {
				clickElement(cancel);
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(cancel);
			} catch (Exception ignored) {}
		}
		try {
			waitForElementToDisappear(addDepartmentPopup);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	// ── Table & Search ───────────────────────────────────────────────────
	@StepName("Search Department by name")
	public void searchDepartment(String query) {
		try {
			waitForBackdropToDisappear();
			waitUtils.scrollIntoView(searchInput);
			waitUtils.waitForVisibility(searchInput);
			searchInput.click();
			searchInput.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
			if (query != null && !query.isEmpty()) {
				searchInput.sendKeys(query);
			}
			try { Thread.sleep(600); } catch (Exception ignored) {}
		} catch (Exception e) {
			System.out.println("[Department] searchDepartment error: " + e.getMessage());
		}
	}
	
	public int getColumnIndex(String columnName) {
		List<WebElement> headers = driver.findElements(By.xpath("//table//thead//th"));
		for (int i = 0; i < headers.size(); i++) {
			String headerText = headers.get(i).getText().trim();
			if (headerText.equalsIgnoreCase(columnName)) {
				return i + 1;
			}
		}
		return -1;
	}
	
	public boolean isDepartmentPresent(String columnName, String deptName) {
		By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + deptName + "']]");
		try {
			List<WebElement> matching = driver.findElements(rowBy);
			if (!matching.isEmpty() && matching.get(0).isDisplayed()) {
				return true;
			}
		} catch (Exception ignored) {}

		// Fallback: search box
		try {
			searchDepartment(deptName);
			return waitUtils.waitUntil(d -> {
				List<WebElement> rows = d.findElements(rowBy);
				return !rows.isEmpty() && rows.get(0).isDisplayed();
			});
		} catch (Exception e) {
			return false;
		}
	}

	// ── Row Kebab Actions ────────────────────────────────────────────────
	@StepName("Open row action menu for Department")
	public void openRowAction(String deptName, String actionName) {
		waitForBackdropToDisappear();
		if (deptName != null && !deptName.trim().isEmpty()) {
			searchDepartment(deptName);
		}

		By rowKebabBy = By.xpath(
				"//table//tbody//tr[contains(.,'" + deptName + "')]//button[@aria-label='Actions' or @aria-label='Open menu' or contains(@class,'kebab') or (not(normalize-space()) and .//*[local-name()='svg'])]"
				+ " | //table//tbody//tr[1]//button[@aria-label='Actions' or @aria-label='Open menu' or contains(@class,'kebab') or (not(normalize-space()) and .//*[local-name()='svg'])]"
				+ " | //table//tbody//tr[contains(.,'" + deptName + "')]//td[last()]//button"
				+ " | //table//tbody//tr[1]//td[last()]//button");

		for (int i = 0; i < 3; i++) {
			try {
				WebElement kebab = waitUtils.waitForVisibility(rowKebabBy);
				waitUtils.scrollIntoView(kebab);
				waitUtils.waitForClickable(kebab);
				clickElement(kebab);
				break;
			} catch (Exception e) {
				try { Thread.sleep(400); } catch (Exception ignored) {}
				if (i == 2) {
					try {
						WebElement kebabEl = driver.findElement(rowKebabBy);
						waitUtils.clickUsingJS(kebabEl);
					} catch (Exception ignored) {}
				}
			}
		}

		String actionXPath;
		if ("Delete".equalsIgnoreCase(actionName) || "Remove".equalsIgnoreCase(actionName)) {
			actionXPath = "//div[@role='menuitem' and (normalize-space()='Remove' or normalize-space()='Delete' or contains(.,'Remove') or contains(.,'Delete'))] | //div[@role='menu']//button[normalize-space()='Remove' or normalize-space()='Delete' or contains(.,'Remove') or contains(.,'Delete')]";
		} else if ("Deactivate".equalsIgnoreCase(actionName) || "Activate".equalsIgnoreCase(actionName)) {
			actionXPath = "//div[@role='menuitem' and (contains(.,'Deactivate') or contains(.,'Activate'))] | //div[@role='menu']//button[contains(.,'Deactivate') or contains(.,'Activate')]";
		} else {
			actionXPath = "//div[@role='menuitem' and (normalize-space()='" + actionName + "' or contains(.,'" + actionName + "'))] | //div[@role='menu']//button[normalize-space()='" + actionName + "' or contains(.,'" + actionName + "')]";
		}
		By menuActionBy = By.xpath(actionXPath);
		for (int i = 0; i < 3; i++) {
			try {
				WebElement actionItem = waitUtils.waitForVisibility(menuActionBy);
				waitUtils.waitForClickable(actionItem);
				clickElement(actionItem);
				break;
			} catch (Exception e) {
				try { Thread.sleep(400); } catch (Exception ignored) {}
				if (i == 2) {
					try {
						waitUtils.clickUsingJS(driver.findElement(menuActionBy));
					} catch (Exception ignored) {}
				}
			}
		}
		waitForBackdropToDisappear();
	}

	@StepName("Edit Department details")
	public void editDepartment(String currentName, String newName, String newDesc) {
		openRowAction(currentName, "Edit");
		By editTitleBy = By.xpath("//div[@role='dialog']//label[contains(normalize-space(),'Title')]/following-sibling::input | //div[@role='dialog']//input[@type='text' or contains(@placeholder,'Operations') or @maxlength='80']");
		WebElement titleEl = waitUtils.waitForVisibility(editTitleBy);
		titleEl.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		titleEl.sendKeys(newName);

		if (newDesc != null) {
			By editDescBy = By.xpath("//div[@role='dialog']//label[contains(normalize-space(),'Description')]/following-sibling::textarea | //div[@role='dialog']//textarea");
			try {
				WebElement descEl = driver.findElement(editDescBy);
				descEl.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
				descEl.sendKeys(newDesc);
			} catch (Exception ignored) {}
		}

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[@type='submit' and (contains(.,'Save changes') or contains(.,'Save Changes') or contains(.,'Save'))]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitUtils.waitForClickable(saveBtn);
		try {
			clickElement(saveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(saveBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Deactivate Department")
	public void deactivateDepartment(String deptName) {
		openRowAction(deptName, "Deactivate");
		By confirmBtnBy = By.xpath("//div[@role='dialog' or @role='alertdialog']//button[contains(.,'Deactivate') or contains(.,'Activate') or contains(.,'Confirm') or contains(.,'Yes')] | //button[normalize-space()='Deactivate' or normalize-space()='Activate' or contains(.,'Deactivate') or contains(.,'Activate') or contains(.,'Confirm')]");
		try {
			List<WebElement> confirmBtns = driver.findElements(confirmBtnBy);
			if (!confirmBtns.isEmpty() && confirmBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(confirmBtns.get(0));
				clickElement(confirmBtns.get(0));
			}
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Activate Department")
	public void activateDepartment(String deptName) {
		openRowAction(deptName, "Activate");
		By confirmBtnBy = By.xpath("//div[@role='dialog' or @role='alertdialog']//button[contains(.,'Activate') or contains(.,'Deactivate') or contains(.,'Confirm') or contains(.,'Yes')] | //button[normalize-space()='Activate' or normalize-space()='Deactivate' or contains(.,'Activate') or contains(.,'Deactivate') or contains(.,'Confirm')]");
		try {
			List<WebElement> confirmBtns = driver.findElements(confirmBtnBy);
			if (!confirmBtns.isEmpty() && confirmBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(confirmBtns.get(0));
				clickElement(confirmBtns.get(0));
			}
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Delete Department from row kebab menu with audit reason")
	public void deleteDepartment(String deptName, String reason) {
		openRowAction(deptName, "Remove");
		By reasonAreaBy = By.xpath("//div[@role='dialog' or @role='alertdialog']//textarea[contains(@placeholder,'Explain why') or @placeholder='Optional' or contains(@class,'resize-none')] | //textarea[contains(@placeholder,'Explain why') or @placeholder='Optional' or contains(@class,'resize-none')]");
		WebElement reasonEl = waitUtils.waitForVisibility(reasonAreaBy);
		try {
			reasonEl.clear();
		} catch (Exception ignored) {}
		String effectiveReason = (reason != null && reason.trim().length() >= 10)
				? reason.trim()
				: "Automated test cleanup - deleting test entity";
		reasonEl.sendKeys(effectiveReason);

		By confirmBtnBy = By.xpath("//div[@role='dialog' or @role='alertdialog']//button[(contains(.,'Delete') or contains(.,'Remove') or contains(.,'Confirm') or contains(.,'Yes')) and not(@disabled)] | //button[(normalize-space()='Delete' or contains(.,'Delete')) and not(@disabled)]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Wait for Department to disappear from grid")
	public boolean waitForDepartmentToDisappear(String deptName) {
		try {
			searchDepartment(deptName);
			try { Thread.sleep(500); } catch (Exception ignored) {}
			By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + deptName + "']]");
			boolean disappeared = waitUtils.waitUntil(d -> d.findElements(rowBy).isEmpty());
			try {
				if (searchInput.isDisplayed()) {
					searchInput.clear();
				}
			} catch (Exception ignored) {}
			return disappeared;
		} catch (Exception e) {
			return false;
		}
	}
}
