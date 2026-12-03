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

public class TowerTypes extends AbstractComponent {

	public TowerTypes(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='Tower Type']] | //a[.//span[normalize-space()='Tower Type']] | //a[contains(@href,'/tower-types')]")
	WebElement towerType;
	
	@FindBy(xpath = "//h1[normalize-space()='Tower Types']")
	WebElement towerTypeScreenName;
	
	@FindBy(xpath = "//button[normalize-space()='Add Tower Type']")
	WebElement towerTypeAdd;
	
	@FindBy(xpath = "//h2[normalize-space()='Add Tower Type']")
	WebElement addTowerTypePopup;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Title')]/following-sibling::input")
	WebElement title;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Description')]/following-sibling::textarea")
	WebElement description;
	
	@FindBy(xpath = "//button[@type='submit' and (normalize-space()='Add Tower Type' or normalize-space()='Save changes')]")
	WebElement submit;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	WebElement cancel;

	@FindBy(xpath = "//input[contains(@placeholder,'Search')]")
	WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr/td[1]")
	List<WebElement> towerTypeNames;
	
	public String towerTypeMenu() {
		waitElementToAppear(towerType);
		return towerType.getText();
	}
	
	public void goToTowerType() {
		waitForBackdropToDisappear();
		openSidebarSection("Tower Type", "/master/tower-types");
		try {
			waitUtils.waitForUrlContains("/tower-types");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(towerTypeScreenName);
		} catch (Exception e) {
			waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Tower')] | //h2[contains(.,'Tower')] | //button[contains(.,'Add Tower Type')]"));
		}
	}
	
	public String towerTypeScreenName() {
		return towerTypeScreenName.getText();
	}
	
	public boolean towerTypeAddButtonEnable() {
		waitElementToAppear(towerTypeAdd);
		return towerTypeAdd.isEnabled();
	}
	
	public void clickAddTowerType() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(towerTypeAdd);
		clickElement(towerTypeAdd);
		waitElementToAppear(addTowerTypePopup);
	}
	
	public String addTowerTypeModel() {
		return addTowerTypePopup.getText();
	}
	
	public boolean towerTypeTitle() {
		return title.isEnabled();
	}
	
	public void inputTowerTypeTitle(String dtitle) {
		waitForVisibility(title);
		title.clear();
		title.sendKeys(dtitle);
	}

	public void clearTowerTypeTitle() {
		waitForVisibility(title);
		try {
			title.clear();
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].value='';", title);
		}
	}

	public String getTowerTypeTitleValue() {
		return title.getAttribute("value");
	}
	
	public void inputTowerTypeDescription(String desc) {
		waitForVisibility(description);
		description.clear();
		description.sendKeys(desc);
	}
	
	public boolean addTowerTypeButtonDisable() {
		return !submit.isEnabled();
	}

	public boolean isSubmitEnabled() {
		return submit.isEnabled();
	}
	
	public void createTowerType() {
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
	
	public void cancelAddTowerType() {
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
			waitUtils.waitForInvisibility(addTowerTypePopup);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Search Tower Type by name")
	public void searchTowerType(String query) {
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
	
	public boolean isTowerTypePresent(String columnName, String towerTypeName) {
		By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + towerTypeName + "']]");
		try {
			List<WebElement> matching = driver.findElements(rowBy);
			if (!matching.isEmpty() && matching.get(0).isDisplayed()) {
				return true;
			}
		} catch (Exception ignored) {}

		// Fallback: search box
		try {
			searchTowerType(towerTypeName);
			return waitUtils.waitUntil(d -> {
				List<WebElement> rows = d.findElements(rowBy);
				return !rows.isEmpty() && rows.get(0).isDisplayed();
			});
		} catch (Exception e) {
			return false;
		}
	}

	// ── Row Kebab Actions ────────────────────────────────────────────────
	@StepName("Open row action menu for Tower Type")
	public void openRowAction(String towerTypeName, String actionName) {
		waitForBackdropToDisappear();
		if (towerTypeName != null && !towerTypeName.trim().isEmpty()) {
			searchTowerType(towerTypeName);
		}

		By rowKebabBy = By.xpath(
				"//table//tbody//tr[contains(.,'" + towerTypeName + "')]//button[@aria-label='Actions' or @aria-label='Open menu' or contains(@class,'kebab') or (not(normalize-space()) and .//*[local-name()='svg'])]"
				+ " | //table//tbody//tr[1]//button[@aria-label='Actions' or @aria-label='Open menu' or contains(@class,'kebab') or (not(normalize-space()) and .//*[local-name()='svg'])]"
				+ " | //table//tbody//tr[contains(.,'" + towerTypeName + "')]//td[last()]//button"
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

	@StepName("Edit Tower Type details")
	public void editTowerType(String currentName, String newName, String newDesc) {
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

	@StepName("Deactivate Tower Type")
	public void deactivateTowerType(String towerTypeName) {
		openRowAction(towerTypeName, "Deactivate");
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

	@StepName("Activate Tower Type")
	public void activateTowerType(String towerTypeName) {
		openRowAction(towerTypeName, "Activate");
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

	@StepName("Delete Tower Type from row kebab menu with audit reason")
	public void deleteTowerType(String towerTypeName, String reason) {
		openRowAction(towerTypeName, "Remove");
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

	@StepName("Wait for Tower Type to disappear from grid")
	public boolean waitForTowerTypeToDisappear(String towerTypeName) {
		try {
			searchTowerType(towerTypeName);
			try { Thread.sleep(500); } catch (Exception ignored) {}
			By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + towerTypeName + "']]");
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
