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

	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='Department']]")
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
		waitElementToBeClickable(department);
		clickElement(department);
		waitElementToAppear(departmentScreenName);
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
		if (submit.isEnabled()) {
			clickElement(submit);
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
			waitForVisibility(searchInput);
			searchInput.clear();
			searchInput.sendKeys(query);
		} catch (Exception ignored) {}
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
		int columnIndex = getColumnIndex("Title");
		if (columnIndex == -1) columnIndex = 1;
		List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
		boolean match = rows.stream().map(WebElement::getText).map(String::trim)
				.anyMatch(value -> value.equalsIgnoreCase(deptName));
		if (match) return true;

		// Fallback: search box
		try {
			List<WebElement> searchInputs = driver.findElements(By.xpath("//input[contains(@placeholder,'Search')]"));
			if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
				WebElement search = searchInputs.get(0);
				search.clear();
				search.sendKeys(deptName);
				try { Thread.sleep(500); } catch (Exception ignored) {}
				rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
				match = rows.stream().map(WebElement::getText).map(String::trim)
						.anyMatch(value -> value.equalsIgnoreCase(deptName));
				search.clear();
			}
		} catch (Exception ignored) {}

		return match;
	}

	// ── Row Kebab Actions ────────────────────────────────────────────────
	@StepName("Open row action menu for Department")
	public void openRowAction(String deptName, String actionName) {
		waitForBackdropToDisappear();
		By rowKebabBy = By.xpath("//tr[.//td[normalize-space()='" + deptName + "']]//button[@data-row-kebab-trigger='true' or contains(@aria-label,'Row actions') or contains(@class,'cursor-pointer')]");
		List<WebElement> kebabs = driver.findElements(rowKebabBy);
		if (kebabs.isEmpty()) {
			searchDepartment(deptName);
			try { Thread.sleep(500); } catch (Exception ignored) {}
		}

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
						waitUtils.clickUsingJS(driver.findElement(rowKebabBy));
					} catch (Exception ignored) {}
				}
			}
		}

		String actionXPath;
		if ("Delete".equalsIgnoreCase(actionName) || "Remove".equalsIgnoreCase(actionName)) {
			actionXPath = "//div[@role='menu']//button[normalize-space()='Remove' or normalize-space()='Delete' or contains(.,'Remove') or contains(.,'Delete')]";
		} else {
			actionXPath = "//div[@role='menu']//button[normalize-space()='" + actionName + "' or contains(.,'" + actionName + "')]";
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
		titleEl.clear();
		titleEl.sendKeys(newName);

		if (newDesc != null) {
			By editDescBy = By.xpath("//div[@role='dialog']//label[contains(normalize-space(),'Description')]/following-sibling::textarea | //div[@role='dialog']//textarea");
			try {
				WebElement descEl = driver.findElement(editDescBy);
				descEl.clear();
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
		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Deactivate']");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Activate Department")
	public void activateDepartment(String deptName) {
		openRowAction(deptName, "Activate");
		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Activate']");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Delete Department from row kebab menu with audit reason")
	public void deleteDepartment(String deptName, String reason) {
		openRowAction(deptName, "Remove");
		By reasonAreaBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Explain why') or @placeholder='Optional' or contains(@class,'resize-none')]");
		WebElement reasonEl = waitUtils.waitForVisibility(reasonAreaBy);
		reasonEl.clear();
		String effectiveReason = (reason != null && reason.trim().length() >= 10)
				? reason.trim()
				: "Automated test cleanup - deleting test entity";
		reasonEl.sendKeys(effectiveReason);

		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[(normalize-space()='Delete' or contains(.,'Delete')) and not(@disabled)]");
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
