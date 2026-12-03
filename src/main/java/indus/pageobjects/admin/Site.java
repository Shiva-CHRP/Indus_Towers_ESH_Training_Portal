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
	
	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='Site']] | //a[.//span[normalize-space()='Site']] | //a[contains(@href,'/site')]")
	WebElement site;
	
	@FindBy(xpath = "//h1[normalize-space()='Sites']")
	WebElement siteScreenName;
	
	@FindBy(xpath = "//button[normalize-space()='Add Site']")
	WebElement siteAdd;
	
	@FindBy(xpath = "//h2[normalize-space()='Add Site']")
	WebElement addSitePopup;
	
	@FindBy(xpath = "//input[@id='master-title'] | //label[contains(normalize-space(),'Title')]/following-sibling::input")
	WebElement title;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Description')]/following-sibling::textarea")
	WebElement description;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'Cluster')]/following-sibling::*//button[@role='combobox'] | //label[contains(normalize-space(),'Cluster')]/..//button[@role='combobox'] | //button[contains(.,'Select a cluster')] | //div[@data-parent-picker]//button")
	WebElement clusterDropdown;
	
	@FindBy(xpath = "//label[contains(normalize-space(),'District')]/following-sibling::*//button[@role='combobox'] | //label[contains(normalize-space(),'District')]/..//button[@role='combobox'] | //button[contains(.,'Select a district')] | //div[@data-parent-picker]//button")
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
		openSidebarSection("Site", "/master/sites");
		try {
			waitUtils.waitForUrlContains("/sites");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(siteScreenName);
		} catch (Exception e) {
			waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Site')] | //h2[contains(.,'Site')] | //button[contains(.,'Add Site')]"));
		}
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
		safeTypeInput(title, dtitle);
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
		if (desc == null) return;
		try {
			waitForVisibility(description);
			waitUtils.waitForClickable(description);
			try {
				description.clear();
			} catch (Exception e) {
				try {
					((JavascriptExecutor) driver).executeScript("arguments[0].value='';", description);
				} catch (Exception ignored) {}
			}
			description.sendKeys(desc);
		} catch (Exception e) {
			try {
				((JavascriptExecutor) driver).executeScript("arguments[0].value=arguments[1]; arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", description, desc);
			} catch (Exception ignored) {}
		}
	}

	public boolean addSiteButtonDisable() {
		return !submit.isEnabled();
	}

	public boolean isSubmitEnabled() {
		return submit.isEnabled();
	}

	public void selectCluster(String clusterName) {
		try {
			waitUtils.waitForClickable(clusterDropdown);
			clusterDropdown.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(clusterDropdown);
		}

		By targetOption = By.xpath(
				"//div[@role='listbox']//div[@role='option' and (contains(.,'" + clusterName + "') or .//span[normalize-space()='" + clusterName + "'])]"
				+ " | //div[@role='option' and (contains(.,'" + clusterName + "') or .//span[normalize-space()='" + clusterName + "'])]"
				+ " | //div[contains(@data-radix-popper-content-wrapper,'') or contains(@class,'popover')]//div[@role='option' and (contains(.,'" + clusterName + "') or .//span[normalize-space()='" + clusterName + "'])]");

		try {
			WebElement element = waitUtils.waitForVisibility(targetOption);
			waitUtils.scrollIntoView(element);
			try {
				new org.openqa.selenium.interactions.Actions(driver).moveToElement(element).click().perform();
			} catch (Exception ex) {
				try {
					element.click();
				} catch (Exception ex2) {
					((JavascriptExecutor) driver).executeScript(
							"var el = arguments[0];"
							+ "['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click'].forEach(function(t) {"
							+ "  el.dispatchEvent(new MouseEvent(t, {bubbles: true, cancelable: true, view: window}));"
							+ "});", element);
				}
			}
		} catch (Exception e) {
			By options = By.xpath("//div[@role='option']");
			List<WebElement> optionList = driver.findElements(options);
			for (WebElement el : optionList) {
				if (el.getText().trim().equalsIgnoreCase(clusterName) || el.getText().contains(clusterName)) {
					waitUtils.scrollIntoView(el);
					try {
						new org.openqa.selenium.interactions.Actions(driver).moveToElement(el).click().perform();
					} catch (Exception ex) {
						el.click();
					}
					break;
				}
			}
		}

		try {
			waitUtils.waitUntil(d -> clusterDropdown.getText().contains(clusterName));
		} catch (Exception ignored) {}
		waitForListboxToClose();
	}
	
	public void selectDistrict(String districtName) {
		try {
			waitUtils.waitForClickable(districtDropdown);
			districtDropdown.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(districtDropdown);
		}

		By targetOption = By.xpath(
				"//div[@role='listbox']//div[@role='option' and (contains(.,'" + districtName + "') or .//span[normalize-space()='" + districtName + "'])]"
				+ " | //div[@role='option' and (contains(.,'" + districtName + "') or .//span[normalize-space()='" + districtName + "'])]"
				+ " | //div[contains(@data-radix-popper-content-wrapper,'') or contains(@class,'popover')]//div[@role='option' and (contains(.,'" + districtName + "') or .//span[normalize-space()='" + districtName + "'])]");

		try {
			WebElement element = waitUtils.waitForVisibility(targetOption);
			waitUtils.scrollIntoView(element);
			try {
				new org.openqa.selenium.interactions.Actions(driver).moveToElement(element).click().perform();
			} catch (Exception ex) {
				try {
					element.click();
				} catch (Exception ex2) {
					((JavascriptExecutor) driver).executeScript(
							"var el = arguments[0];"
							+ "['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click'].forEach(function(t) {"
							+ "  el.dispatchEvent(new MouseEvent(t, {bubbles: true, cancelable: true, view: window}));"
							+ "});", element);
				}
			}
		} catch (Exception e) {
			By options = By.xpath("//div[@role='option']");
			List<WebElement> optionList = driver.findElements(options);
			for (WebElement el : optionList) {
				if (el.getText().trim().equalsIgnoreCase(districtName) || el.getText().contains(districtName)) {
					waitUtils.scrollIntoView(el);
					try {
						new org.openqa.selenium.interactions.Actions(driver).moveToElement(el).click().perform();
					} catch (Exception ex) {
						el.click();
					}
					break;
				}
			}
		}

		try {
			waitUtils.waitUntil(d -> districtDropdown.getText().contains(districtName) || (submit != null && submit.isEnabled()));
		} catch (Exception ignored) {}
		waitForListboxToClose();
	}
	
	public void createSite() {
		try {
			waitUtils.waitUntil(d -> submit.isEnabled());
		} catch (Exception ignored) {}
		try {
			waitUtils.waitForClickable(submit);
			submit.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(submit);
		}
		try {
			waitUtils.waitForInvisibility(submit);
		} catch (Exception ignored) {}
	}

	public void cancelAddSite() {
		try {
			if (addSitePopup.isDisplayed() && cancel.isDisplayed()) {
				clickElement(cancel);
			}
		} catch (Exception e) {
			try {
				if (cancel.isDisplayed()) {
					waitUtils.clickUsingJS(cancel);
				}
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

	public boolean isSitePresent(String columnName, String siteName) {
		By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + siteName + "']]");
		try {
			List<WebElement> matching = driver.findElements(rowBy);
			if (!matching.isEmpty() && matching.get(0).isDisplayed()) {
				return true;
			}
		} catch (Exception ignored) {}

		// Fallback: search box
		try {
			searchSite(siteName);
			return waitUtils.waitUntil(d -> {
				List<WebElement> rows = d.findElements(rowBy);
				return !rows.isEmpty() && rows.get(0).isDisplayed();
			});
		} catch (Exception e) {
			return false;
		}
	}

	// ── Row Kebab Actions ────────────────────────────────────────────────
	@StepName("Open row action menu for Site")
	public void openRowAction(String siteName, String actionName) {
		waitForBackdropToDisappear();
		if (siteName != null && !siteName.trim().isEmpty()) {
			searchSite(siteName);
		}

		By rowKebabBy = By.xpath(
				"//table//tbody//tr[contains(.,'" + siteName + "')]//button[@aria-label='Actions' or @aria-label='Open menu' or contains(@class,'kebab') or (not(normalize-space()) and .//*[local-name()='svg'])]"
				+ " | //table//tbody//tr[1]//button[@aria-label='Actions' or @aria-label='Open menu' or contains(@class,'kebab') or (not(normalize-space()) and .//*[local-name()='svg'])]"
				+ " | //table//tbody//tr[contains(.,'" + siteName + "')]//td[last()]//button"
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
	}

	@StepName("Edit Site details")
	public void editSite(String currentName, String newName, String newDesc) {
		openRowAction(currentName, "Edit");
		try {
			waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		} catch (Exception ignored) {}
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
			saveBtn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(saveBtn);
		}
		try {
			waitUtils.waitForInvisibility(saveBtn);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Deactivate Site")
	public void deactivateSite(String siteName) {
		openRowAction(siteName, "Deactivate");
		By confirmBtnBy = By.xpath("//div[@role='dialog' or @role='alertdialog']//button[contains(.,'Deactivate') or contains(.,'Activate') or contains(.,'Confirm') or contains(.,'Yes')] | //button[normalize-space()='Deactivate' or normalize-space()='Activate' or contains(.,'Deactivate') or contains(.,'Activate') or contains(.,'Confirm')]");
		try {
			List<WebElement> confirmBtns = driver.findElements(confirmBtnBy);
			if (!confirmBtns.isEmpty() && confirmBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(confirmBtns.get(0));
				try {
					confirmBtns.get(0).click();
				} catch (Exception e) {
					waitUtils.clickUsingJS(confirmBtns.get(0));
				}
			}
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Activate Site")
	public void activateSite(String siteName) {
		openRowAction(siteName, "Activate");
		By confirmBtnBy = By.xpath("//div[@role='dialog' or @role='alertdialog']//button[contains(.,'Activate') or contains(.,'Deactivate') or contains(.,'Confirm') or contains(.,'Yes')] | //button[normalize-space()='Activate' or normalize-space()='Deactivate' or contains(.,'Activate') or contains(.,'Deactivate') or contains(.,'Confirm')]");
		try {
			List<WebElement> confirmBtns = driver.findElements(confirmBtnBy);
			if (!confirmBtns.isEmpty() && confirmBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(confirmBtns.get(0));
				try {
					confirmBtns.get(0).click();
				} catch (Exception e) {
					waitUtils.clickUsingJS(confirmBtns.get(0));
				}
			}
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Delete Site from row kebab menu with audit reason")
	public void deleteSite(String siteName, String reason) {
		openRowAction(siteName, "Remove");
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
			confirmBtn.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Wait for Site to disappear from grid")
	public boolean waitForSiteToDisappear(String siteName) {
		return waitForEntityRowToDisappear(siteName, this::searchSite, searchInput);
	}
}
