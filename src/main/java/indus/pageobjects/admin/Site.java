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

public class Site extends AbstractComponent {

	public Site(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}
	
	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='Site']]")
	WebElement site;
	
	@FindBy(xpath = "//h1[normalize-space()='Sites']")
	WebElement siteScreenName;
	
	@FindBy(xpath = "//button[normalize-space()='Add Site']")
	WebElement siteAdd;
	
	@FindBy(xpath = "//h2[normalize-space()='Add Site']")
	WebElement addSitePopup;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Title')]/following-sibling::input")
	WebElement title;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Description')]/following-sibling::textarea")
	WebElement description;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Cluster')]/following-sibling::div//button")
	WebElement clusterDropdown;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'District')]/following-sibling::div//button")
	WebElement districtDropdown;
	
	@FindBy(xpath = "//button[@type='submit' and (normalize-space()='Add Site' or normalize-space()='Save changes')]")
	WebElement submit;
	
	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	WebElement cancel;

	@FindBy(xpath = "//input[contains(@placeholder,'Search')]")
	WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr/td[1]")
	List<WebElement> siteNames;
	
	public String siteMenu() {
		waitElementToAppear(site);
		return site.getText();
	}

	public void goToSite() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(site);
		clickElement(site);
		waitElementToAppear(siteScreenName);
	}

	public String siteScreenName() {
		return siteScreenName.getText();
	}

	public boolean siteAddButtonEnable() {
		waitElementToAppear(siteAdd);
		boolean isEnabled = siteAdd.isEnabled();
		return isEnabled;
	}

	public void clickAddSite() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(siteAdd);
		clickElement(siteAdd);
		waitElementToAppear(addSitePopup);
	}

	public String addSiteModel() {
		return addSitePopup.getText();
	}

	public boolean siteTitle() {
		boolean isEnabled = title.isEnabled();
		return isEnabled;
	}

	public void inputSiteTitle(String dtitle) {
		waitForVisibility(title);
		title.clear();
		title.sendKeys(dtitle);
	}

	public void clearSiteTitle() {
		waitForVisibility(title);
		try {
			title.clear();
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].value='';", title);
		}
	}

	public String getSiteTitleValue() {
		return title.getAttribute("value");
	}

	public void inputSiteDescription(String desc) {
		waitForVisibility(description);
		description.clear();
		description.sendKeys(desc);
	}

	public boolean addSiteButtonDisable() {
		return !submit.isEnabled();
	}

	public boolean isSubmitEnabled() {
		return submit.isEnabled();
	}

	public void selectCluster(String clusterName) {
		clickElement(clusterDropdown);
		By targetOption = By.xpath("//div[contains(@data-parent-picker,'')]//button[.//span[normalize-space()='" + clusterName + "']]");
		try {
			WebElement element = waitUtils.waitForVisibility(targetOption);
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
			return;
		} catch (Exception e) {
			By options = By.xpath("//div[contains(@data-parent-picker,'')]//button[.//span] | //div[@data-parent-picker]//button[.//span]");
			List<WebElement> optionList = driver.findElements(options);
			for (WebElement el : optionList) {
				if (el.getText().trim().equalsIgnoreCase(clusterName)) {
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
					return;
				}
			}
		}
		throw new RuntimeException("Cluster not found: " + clusterName);
	}
	
	public void selectDistrict(String districtName) {
		clickElement(districtDropdown);
		By targetOption = By.xpath("//div[contains(@data-parent-picker,'')]//button[.//span[normalize-space()='" + districtName + "']]");
		try {
			WebElement element = waitUtils.waitForVisibility(targetOption);
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
			return;
		} catch (Exception e) {
			By options = By.xpath("//div[contains(@data-parent-picker,'')]//button[.//span] | //div[@data-parent-picker]//button[.//span]");
			List<WebElement> optionList = driver.findElements(options);
			for (WebElement el : optionList) {
				if (el.getText().trim().equalsIgnoreCase(districtName)) {
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
					return;
				}
			}
		}
		throw new RuntimeException("District not found: " + districtName);
	}
	
	public void createSite() {
		if (submit.isEnabled()) {
			clickElement(submit);
		}
	}

	public void cancelAddSite() {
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
			waitUtils.waitForInvisibility(addSitePopup);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Search Site by name")
	public void searchSite(String query) {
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

	public boolean isSitePresent(String columnName, String siteName) {
		int columnIndex = getColumnIndex("Title");
		if (columnIndex == -1) {
			columnIndex = 1;
		}

		List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
		boolean match = rows.stream().map(WebElement::getText).map(String::trim)
				.anyMatch(value -> value.equalsIgnoreCase(siteName));
		if (match) {
			return true;
		}

		// Fallback: check search box if entity is on another page
		try {
			List<WebElement> searchInputs = driver.findElements(By.xpath("//input[contains(@placeholder,'Search')]"));
			if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
				WebElement search = searchInputs.get(0);
				search.clear();
				search.sendKeys(siteName);
				try { Thread.sleep(500); } catch (Exception ignored) {}
				rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
				match = rows.stream().map(WebElement::getText).map(String::trim)
						.anyMatch(value -> value.equalsIgnoreCase(siteName));
				search.clear();
			}
		} catch (Exception ignored) {}

		return match;
	}

	// ── Row Kebab Actions ────────────────────────────────────────────────
	@StepName("Open row action menu for Site")
	public void openRowAction(String siteName, String actionName) {
		waitForBackdropToDisappear();
		By rowKebabBy = By.xpath("//tr[.//td[normalize-space()='" + siteName + "']]//button[@data-row-kebab-trigger='true' or contains(@aria-label,'Row actions') or contains(@class,'cursor-pointer')]");
		List<WebElement> kebabs = driver.findElements(rowKebabBy);
		if (kebabs.isEmpty()) {
			searchSite(siteName);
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

	@StepName("Edit Site details")
	public void editSite(String currentName, String newName, String newDesc) {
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

	@StepName("Deactivate Site")
	public void deactivateSite(String siteName) {
		openRowAction(siteName, "Deactivate");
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

	@StepName("Activate Site")
	public void activateSite(String siteName) {
		openRowAction(siteName, "Activate");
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

	@StepName("Delete Site from row kebab menu with audit reason")
	public void deleteSite(String siteName, String reason) {
		openRowAction(siteName, "Remove");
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

	@StepName("Wait for Site to disappear from grid")
	public boolean waitForSiteToDisappear(String siteName) {
		try {
			searchSite(siteName);
			try { Thread.sleep(500); } catch (Exception ignored) {}
			By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + siteName + "']]");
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
