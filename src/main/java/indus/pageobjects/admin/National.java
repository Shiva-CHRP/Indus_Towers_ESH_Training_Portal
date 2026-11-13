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

public class National extends AbstractComponent {

	public National(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}
	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='National']]")
	WebElement national;
	
	@FindBy(xpath = "//h1[normalize-space()='Nationals']")
	WebElement nationalScreenName;
	
	@FindBy(xpath = "//button[normalize-space()='Add National']")
	WebElement nationalAdd;
	
	@FindBy(xpath = "//h2[normalize-space()='Add National']")
	WebElement addNationalPopup;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Title')]/following-sibling::input")
	WebElement title;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Description')]/following-sibling::textarea")
	WebElement description;
	
	@FindBy(xpath = "//button[@type='submit' and (normalize-space()='Add National' or normalize-space()='Save changes')]")
	WebElement submit;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	WebElement cancel;

	@FindBy(xpath = "//input[contains(@placeholder,'Search')]")
	WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr/td[1]")
	List<WebElement> nationalNames;
	
	public String nationalMenu() {
		waitElementToAppear(national);
		return national.getText();
	}
	
	public void goToNational() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(national);
		clickElement(national);
		waitElementToAppear(nationalScreenName);
	}
	
	public String nationalScreenName() {
		return nationalScreenName.getText();
	}
	
	public boolean nationalAddButtonEnable() {
		waitElementToAppear(nationalAdd);
		return nationalAdd.isEnabled();
	}
	
	public void clickAddNational() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(nationalAdd);
		clickElement(nationalAdd);
		waitElementToAppear(addNationalPopup);
	}
	
	public String addNationalModel() {
		return addNationalPopup.getText();
	}
	
	public boolean nationalTitle() {
		return title.isEnabled();
	}
	
	public void inputNationalTitle(String dtitle) {
		waitForVisibility(title);
		title.clear();
		title.sendKeys(dtitle);
	}

	public void clearNationalTitle() {
		waitForVisibility(title);
		try {
			title.clear();
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].value='';", title);
		}
	}

	public String getNationalTitleValue() {
		return title.getAttribute("value");
	}
	
	public void inputNationalDescription(String desc) {
		waitForVisibility(description);
		description.clear();
		description.sendKeys(desc);
	}
	
	public boolean addNationalButtonDisable() {
		return !submit.isEnabled();
	}

	public boolean isSubmitEnabled() {
		return submit.isEnabled();
	}
	
	public void createNational() {
		if (submit.isEnabled()) {
			clickElement(submit);
		}
	}

	public void cancelAddNational() {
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
			waitUtils.waitForInvisibility(addNationalPopup);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Search National by name")
	public void searchNational(String query) {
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

	public boolean isNationalPresent(String columnName, String nationalName) {
		int columnIndex = getColumnIndex("Title");
		if (columnIndex == -1) {
			columnIndex = 1;
		}

		List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
		boolean match = rows.stream().map(WebElement::getText).map(String::trim)
				.anyMatch(value -> value.equalsIgnoreCase(nationalName));
		if (match) {
			return true;
		}

		// Fallback: check search box if entity is on another page
		try {
			List<WebElement> searchInputs = driver.findElements(By.xpath("//input[contains(@placeholder,'Search')]"));
			if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
				WebElement search = searchInputs.get(0);
				search.clear();
				search.sendKeys(nationalName);
				try { Thread.sleep(500); } catch (Exception ignored) {}
				rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
				match = rows.stream().map(WebElement::getText).map(String::trim)
						.anyMatch(value -> value.equalsIgnoreCase(nationalName));
				search.clear();
			}
		} catch (Exception ignored) {}

		return match;
	}

	// ── Row Kebab Actions ────────────────────────────────────────────────
	@StepName("Open row action menu for National")
	public void openRowAction(String nationalName, String actionName) {
		waitForBackdropToDisappear();
		By rowKebabBy = By.xpath("//tr[.//td[normalize-space()='" + nationalName + "']]//button[@data-row-kebab-trigger='true' or contains(@aria-label,'Row actions') or contains(@class,'cursor-pointer')]");
		List<WebElement> kebabs = driver.findElements(rowKebabBy);
		if (kebabs.isEmpty()) {
			searchNational(nationalName);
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

	@StepName("Edit National details")
	public void editNational(String currentName, String newName, String newDesc) {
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

	@StepName("Deactivate National")
	public void deactivateNational(String nationalName) {
		openRowAction(nationalName, "Deactivate");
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

	@StepName("Activate National")
	public void activateNational(String nationalName) {
		openRowAction(nationalName, "Activate");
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

	@StepName("Delete National from row kebab menu with audit reason")
	public void deleteNational(String nationalName, String reason) {
		openRowAction(nationalName, "Remove");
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

	@StepName("Wait for National to disappear from grid")
	public boolean waitForNationalToDisappear(String nationalName) {
		try {
			searchNational(nationalName);
			try { Thread.sleep(500); } catch (Exception ignored) {}
			By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + nationalName + "']]");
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
