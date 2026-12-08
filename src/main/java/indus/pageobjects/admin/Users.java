package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class Users extends AbstractComponent {

	public Users(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	// ── Sidebar Link ─────────────────────────────────────────────────────
	@FindBy(xpath = "//a[.//span[normalize-space()='Users']] | //a[contains(@href,'/users')]")
	private WebElement usersMenu;

	// ── Page Header & Statistics ─────────────────────────────────────────
	@FindBy(xpath = "//h1[contains(.,'User')]")
	private WebElement userManagementHeader;

	// ── Filter Tabs ──────────────────────────────────────────────────────
	@FindBy(xpath = "//button[normalize-space()='Learners']")
	private WebElement learnersTab;

	@FindBy(xpath = "//button[normalize-space()='Managers']")
	private WebElement managersTab;

	@FindBy(xpath = "//button[normalize-space()='Admins']")
	private WebElement adminsTab;

	@FindBy(xpath = "//button[normalize-space()='Inactive']")
	private WebElement inactiveTab;

	// ── Search & Actions ─────────────────────────────────────────────────
	@FindBy(xpath = "//input[@placeholder='Search by name, employee ID, or email...']")
	private WebElement searchInput;

	@FindBy(xpath = "//button[normalize-space()='Add User']")
	private WebElement addUserButton;

	@FindBy(xpath = "//button[normalize-space()='Bulk Upload']")
	private WebElement bulkUploadButton;

	// ── Single User Modal Form ───────────────────────────────────────────
	@FindBy(xpath = "//h2[contains(.,'Add User') or contains(.,'User')]")
	private WebElement addUserModalHeader;

	@FindBy(xpath = "//label[contains(.,'Full Name')]/following-sibling::input")
	private WebElement fullNameInput;

	@FindBy(xpath = "//label[contains(.,'Employee ID')]/following-sibling::input")
	private WebElement employeeIdInput;

	@FindBy(xpath = "//label[contains(.,'Email')]/following-sibling::input")
	private WebElement emailInput;

	@FindBy(xpath = "//label[contains(.,'Phone')]/following-sibling::input")
	private WebElement phoneInput;

	@FindBy(xpath = "//label[contains(.,'Password')]/following-sibling::div//input | //input[@type='password' or @placeholder='Enter password']")
	private WebElement passwordInput;

	@FindBy(xpath = "//div[@role='dialog']//button[@type='submit' and normalize-space()='Create Account']")
	private WebElement createAccountButton;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Cancel'] | //div[@role='dialog']//button[@aria-label='Close' or contains(@class,'close')] | //button[normalize-space()='Cancel']")
	private WebElement cancelAccountButton;

	// ── Bulk Upload Modal Form ───────────────────────────────────────────
	@FindBy(xpath = "//h2[contains(.,'Bulk Upload')] | //div[@role='dialog']//h2 | //div[contains(@class,'font-') and contains(.,'Bulk Upload')]")
	private WebElement bulkUploadModalHeader;

	@FindBy(xpath = "//button[contains(.,'Download template')]")
	private WebElement downloadTemplateButton;

	@FindBy(xpath = "//input[@type='file']")
	private WebElement fileUploadInput;

	@FindBy(xpath = "//div[@role='dialog']//button[contains(.,'Upload') and contains(.,'user')]")
	private WebElement confirmUploadButton;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Cancel']")
	private WebElement cancelBulkUploadButton;

	// ─────────────────────────────────────────────────────────────────────
	// Navigation & Tabs
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Verify Users menu label in sidebar")
	public String usersMenu() {
		waitElementToAppear(usersMenu);
		return usersMenu.getText().trim();
	}

	@StepName("Navigate to Users Management page")
	public void goToUsers() {
		waitForBackdropToDisappear();
		openSidebarSection("Users", "/users");
		try {
			waitUtils.waitForUrlContains("/users");
		} catch (Exception ignored) {}
		waitElementToAppear(userManagementHeader);
		resetFiltersToAll();
	}

	private void resetStatusDropdownToAll() {
		try {
			By nonDefaultStatusBy = By.xpath("//button[@role='combobox' and not(contains(.,'All status')) and (@aria-label='Status' or contains(.,'Inactive') or contains(.,'Active'))]");
			List<WebElement> dropdowns = driver.findElements(nonDefaultStatusBy);
			if (!dropdowns.isEmpty() && dropdowns.get(0).isDisplayed()) {
				WebElement dd = dropdowns.get(0);
				waitUtils.waitForClickable(dd);
				clickElement(dd);
				By allStatusOptBy = By.xpath("//div[@role='listbox']//*[@role='option' and contains(.,'All status')] | //*[@role='option' and contains(.,'All status')]");
				WebElement opt = waitUtils.waitForVisibility(allStatusOptBy);
				waitUtils.waitForClickable(opt);
				try {
					new Actions(driver).moveToElement(opt).click().perform();
				} catch (Exception e) {
					clickElement(opt);
				}
				waitForListboxToClose();
			}
		} catch (Exception ignored) {
			try {
				new Actions(driver).sendKeys(Keys.ESCAPE).perform();
				waitForListboxToClose();
			} catch (Exception ignored2) {}
		}
	}

	@StepName("Reset user role and status filters to All")
	public void resetFiltersToAll() {
		try {
			By resetBtnBy = By.xpath("//button[normalize-space()='Reset view' or normalize-space()='Clear filters' or contains(.,'Reset view') or contains(.,'Clear filters')]");
			List<WebElement> resetBtns = driver.findElements(resetBtnBy);
			if (!resetBtns.isEmpty() && resetBtns.get(0).isDisplayed()) {
				try {
					clickElement(resetBtns.get(0));
				} catch (Exception e) {
					waitUtils.clickUsingJS(resetBtns.get(0));
				}
				waitForBackdropToDisappear();
				waitUtils.waitUntil(d -> d.findElements(resetBtnBy).isEmpty());
				return;
			}
		} catch (Exception ignored) {}

		try {
			By allTabBy = By.xpath("//button[normalize-space()='All']");
			List<WebElement> allBtns = driver.findElements(allTabBy);
			if (!allBtns.isEmpty() && allBtns.get(0).isDisplayed()) {
				clickElement(allBtns.get(0));
			}
		} catch (Exception ignored) {}

		resetStatusDropdownToAll();
	}

	@StepName("Get User Management screen header title")
	public String userManagementScreenName() {
		waitElementToAppear(userManagementHeader);
		return userManagementHeader.getText().trim();
	}

	@StepName("Filter users by Learners tab")
	public void navigateToLearnersTab() {
		resetStatusDropdownToAll();
		waitElementToBeClickable(learnersTab);
		clickElement(learnersTab);
	}

	@StepName("Filter users by Managers tab")
	public void navigateToManagersTab() {
		resetStatusDropdownToAll();
		waitElementToBeClickable(managersTab);
		clickElement(managersTab);
	}

	@StepName("Filter users by Admins tab")
	public void navigateToAdminTab() {
		resetStatusDropdownToAll();
		waitElementToBeClickable(adminsTab);
		clickElement(adminsTab);
	}

	@StepName("Filter users by Inactive tab")
	public void navigateToInActiveTab() {
		try {
			By inactiveTabBy = By.xpath("//button[normalize-space()='Inactive']");
			List<WebElement> buttons = driver.findElements(inactiveTabBy);
			if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
				clickElement(buttons.get(0));
				return;
			}
		} catch (Exception ignored) {}

		// Fallback: Open status dropdown (e.g. "All status" filter) and select "Inactive"
		try {
			By statusDropdownBy = By.xpath("//button[@role='combobox' and (@aria-label='Status' or contains(.,'All status') or contains(.,'Active') or contains(.,'Inactive'))]");
			List<WebElement> dropdowns = driver.findElements(statusDropdownBy);
			if (!dropdowns.isEmpty()) {
				WebElement dd = dropdowns.get(0);
				waitUtils.waitForClickable(dd);
				clickElement(dd);
				By inactiveOptionBy = By.xpath("//div[@role='listbox']//*[@role='option' and contains(.,'Inactive')] | //*[@role='option' and (normalize-space()='Inactive' or contains(.,'Inactive'))]");
				WebElement opt = waitUtils.waitForVisibility(inactiveOptionBy);
				waitUtils.waitForClickable(opt);
				try {
					new Actions(driver).moveToElement(opt).click().perform();
				} catch (Exception e) {
					clickElement(opt);
				}
				waitForListboxToClose();
				return;
			}
		} catch (Exception ignored) {}

		try {
			waitElementToBeClickable(inactiveTab);
			clickElement(inactiveTab);
		} catch (Exception ignored) {}
	}

	@StepName("Search user by name, employee ID, or email")
	public void searchUser(String query) {
		try {
			safeTypeInput(searchInput, query);
		} catch (Exception ignored) {}
	}

	// ─────────────────────────────────────────────────────────────────────
	// Add User Modal Actions
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Click Add User button")
	public void clickAddUser() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(addUserButton);
		clickElement(addUserButton);
		waitElementToAppear(addUserModalHeader);
	}

	@StepName("Verify if Add User modal is opened")
	public String addUserModel() {
		waitElementToAppear(addUserModalHeader);
		return addUserModalHeader.getText().trim();
	}

	@StepName("Fill Add User form")
	public void fillUserForm(String fullName, String empId, String email, String phone, String password) {
		fillUserForm(fullName, empId, email, phone, password, null, null);
	}

	@StepName("Fill Add User form with Department and Designation")
	public void fillUserForm(String fullName, String empId, String email, String phone, String password,
			String department, String designation) {
		waitForVisibility(fullNameInput);
		setInputValue(fullNameInput, fullName);
		setInputValue(employeeIdInput, empId);
		setInputValue(emailInput, email);

		if (phone != null && !phone.isEmpty()) {
			setInputValue(phoneInput, phone);
		}

		if (password != null && !password.isEmpty()) {
			waitForVisibility(passwordInput);
			setInputValue(passwordInput, password);
		}

		fillRequiredUserDropdowns("Circle", department, designation);
	}

	private void setInputValue(WebElement input, String value) {
		input.clear();
		input.sendKeys(value);
		String actual = input.getAttribute("value");
		if (actual == null || !actual.equals(value)) {
			((JavascriptExecutor) driver).executeScript(
					"var el = arguments[0], val = arguments[1];"
							+ "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;"
							+ "setter.call(el, val);"
							+ "el.dispatchEvent(new Event('input', { bubbles: true }));"
							+ "el.dispatchEvent(new Event('change', { bubbles: true }));",
					input, value);
		}
	}

	private void fillRequiredUserDropdowns(String reportingRole, String department, String designation) {
		selectDialogDropdownOption("Reporting Role", reportingRole, false);
		By reportingToBy = By.xpath("//div[@role='dialog']//label[contains(.,'Reporting To')]/..//button");
		if (!driver.findElements(reportingToBy).isEmpty()) {
			selectDialogDropdownOption("Reporting To", null, false);
		}
		selectDialogDropdownOption("Department", department, false);
		selectDialogDropdownOption("Designation", designation, false);
		selectDialogDropdownOption("Tower Type", null, true);
		selectDialogDropdownOption("National", "India", false);
		selectDialogDropdownOption("Circle", null, false);
		selectDialogDropdownOption("Cluster", null, false);
		selectDialogDropdownOption("District", null, false);
		selectDialogDropdownOption("Site", null, false);
	}

	private void selectDialogDropdownOption(String labelText, String preferredText, boolean multiSelect) {
		By triggerBy = By.xpath("//div[@role='dialog']//label[contains(.,'" + labelText + "')]/..//button");
		List<WebElement> triggers = driver.findElements(triggerBy);
		if (triggers.isEmpty()) {
			return;
		}
		WebElement trigger = triggers.get(0);
		waitUtils.scrollIntoView(trigger);
		waitUntil(d -> {
			List<WebElement> current = d.findElements(triggerBy);
			return !current.isEmpty() && current.get(0).isEnabled() ? current.get(0) : null;
		});
		trigger = driver.findElements(triggerBy).get(0);
		waitUtils.waitForClickable(trigger);
		try {
			trigger.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(trigger);
		}

		By optionBy = By.xpath("//div[@role='listbox']//div[@role='option' and not(contains(.,'Select'))]");
		List<WebElement> options = waitUntil(d -> {
			List<WebElement> found = d.findElements(optionBy);
			return found.isEmpty() ? null : found;
		});
		if (options != null && !options.isEmpty()) {
			WebElement targetOption = options.get(0);
			if (preferredText != null && !preferredText.trim().isEmpty()) {
				for (WebElement opt : options) {
					if (opt.getText().toLowerCase().contains(preferredText.trim().toLowerCase())) {
						targetOption = opt;
						break;
					}
				}
			}
			waitUtils.scrollIntoView(targetOption);
			try {
				targetOption.click();
			} catch (Exception e) {
				waitUtils.clickUsingJS(targetOption);
			}
		}

		if (multiSelect) {
			new Actions(driver).sendKeys(Keys.ESCAPE).perform();
		}
		waitUntil(d -> d.findElements(By.xpath("//div[@role='listbox']")).isEmpty());
	}

	@StepName("Submit Add User form")
	public void submitUserForm() {
		waitUtils.scrollIntoView(createAccountButton);
		waitElementToBeClickable(createAccountButton);
		clickElement(createAccountButton);

		By modalHeaderBy = By.xpath("//div[@role='dialog']//h2[contains(.,'Add User')]");
		By toastBy = By.xpath("//li[@data-sonner-toast] | //div[@role='alert']");
		try {
			waitUntil(d -> {
				List<WebElement> headers = d.findElements(modalHeaderBy);
				if (headers.isEmpty() || !headers.get(0).isDisplayed()) {
					return true;
				}
				List<WebElement> toasts = d.findElements(toastBy);
				for (WebElement t : toasts) {
					String msg = t.getText().toLowerCase();
					if (msg.contains("error") || msg.contains("failed") || msg.contains("required")
							|| msg.contains("already") || msg.contains("invalid") || msg.contains("could not")) {
						return true;
					}
				}
				return false;
			});
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Cancel Add User form")
	public void cancelAddUser() {
		By modalHeaderBy = By.xpath("//div[@role='dialog']//h2[contains(.,'Add User')]");
		if (driver.findElements(modalHeaderBy).isEmpty()) {
			waitForBackdropToDisappear();
			return;
		}
		try {
			By cancelBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel'] | //div[@role='dialog']//button[@aria-label='Close'] | //button[normalize-space()='Cancel']");
			List<WebElement> cancelBtns = driver.findElements(cancelBy);
			if (!cancelBtns.isEmpty() && cancelBtns.get(0).isDisplayed()) {
				WebElement btn = cancelBtns.get(0);
				waitUtils.scrollIntoView(btn);
				try {
					btn.click();
				} catch (Exception e) {
					waitUtils.clickUsingJS(btn);
				}
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(cancelAccountButton);
			} catch (Exception ignored) {}
		}
		try {
			waitUntil(d -> d.findElements(modalHeaderBy).isEmpty());
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	@StepName("Check if Create Account submit button is enabled")
	public boolean isCreateAccountEnabled() {
		return createAccountButton.isEnabled();
	}

	// ─────────────────────────────────────────────────────────────────────
	// Bulk Upload Modal Actions
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Click Bulk Upload button")
	public void clickBulkUpload() {
		waitForBackdropToDisappear();
		waitElementToBeClickable(bulkUploadButton);
		clickElement(bulkUploadButton);
		waitElementToAppear(bulkUploadModalHeader);
	}

	@StepName("Verify if Bulk Upload modal is opened")
	public boolean isBulkUploadModalOpen() {
		try {
			waitElementToAppear(bulkUploadModalHeader);
			return bulkUploadModalHeader.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Upload XLSX user file")
	public void uploadUserFile(String filePath) {
		try {
			By fileInputBy = By.xpath("//div[@role='dialog']//input[@type='file'] | //input[@type='file']");
			WebElement input = driver.findElement(fileInputBy);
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

	@StepName("Confirm Bulk Upload submission")
	public void confirmBulkUpload() {
		try {
			By uploadBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Upload') and not(contains(.,'template')) and not(contains(.,'Bulk'))] | //div[@role='dialog']//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'upload') and not(contains(.,'template'))]");
			List<WebElement> btns = driver.findElements(uploadBtnBy);
			if (!btns.isEmpty()) {
				waitUtils.clickElement(btns.get(0));
			}
		} catch (Exception ignored) {}
	}

	@StepName("Check if bulk upload error or validation alert is displayed")
	public boolean isBulkUploadErrorDisplayed() {
		try {
			By errorLocator = By.xpath("//div[@role='dialog']//p[contains(@class,'text-destructive') or contains(@class,'text-red') or contains(.,'error') or contains(.,'missing') or contains(.,'Invalid')] | //div[@role='alert']");
			WebElement errorEl = waitUtils.waitForVisibility(errorLocator);
			return errorEl != null && errorEl.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Cancel Bulk Upload modal")
	public void cancelBulkUpload() {
		try {
			if (cancelBulkUploadButton.isDisplayed()) {
				clickElement(cancelBulkUploadButton);
			}
		} catch (Exception e) {
			waitUtils.clickUsingJS(cancelBulkUploadButton);
		}
		try {
			waitForElementToDisappear(bulkUploadModalHeader);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	// ─────────────────────────────────────────────────────────────────────
	// User Table Row Actions
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Check if user appears in the table")
	public boolean isUserPresent(String emailOrName) {
		try {
			By rowBy = By.xpath("//table//tbody//tr[not(contains(.,'No results')) and not(contains(.,'No matches')) and contains(.,'" + emailOrName + "')]");
			WebElement row = waitUtils.waitForVisibility(rowBy);
			return row != null && row.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Open user row action from kebab menu")
	public void openUserAction(String emailOrName, String actionName) {
		waitForBackdropToDisappear();
		By actionBtnBy = By.xpath("//tr[contains(.,'" + emailOrName + "')]//td[last()]//button[not(contains(.,'Active')) and not(contains(.,'Inactive'))] | //tr[contains(.,'" + emailOrName + "')]//button[@aria-label='User actions' or contains(@class,'kebab') or @data-row-kebab-trigger='true']");
		for (int i = 0; i < 3; i++) {
			try {
				WebElement actionBtn = waitUtils.waitForVisibility(actionBtnBy);
				waitUtils.scrollIntoView(actionBtn);
				waitUtils.waitForClickable(actionBtn);
				clickElement(actionBtn);
				break;
			} catch (Exception e) {
				try { Thread.sleep(400); } catch (Exception ignored) {}
				if (i == 2) {
					try {
						waitUtils.clickUsingJS(driver.findElement(actionBtnBy));
					} catch (Exception ignored) {}
				}
			}
		}

		By menuActionBy = By.xpath("//div[@role='menuitem' and contains(.,'" + actionName + "')] | //div[@role='menu']//button[contains(.,'" + actionName + "')]");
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

	@StepName("Deactivate user from actions menu")
	public void deactivateUser(String emailOrName) {
		openUserAction(emailOrName, "Deactivate");
		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Deactivate') or contains(.,'Activate') or contains(.,'Confirm') or contains(.,'Yes')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Activate/Reactivate user from actions menu")
	public void activateUser(String emailOrName) {
		openUserAction(emailOrName, "Reactivate");
		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Reactivate') or contains(.,'Activate')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Toggle user status (Deactivate / Reactivate)")
	public void toggleUserStatus(String emailOrName) {
		try {
			By actionBtnBy = By.xpath("//tr[contains(.,'" + emailOrName + "')]//button[@aria-label='User actions' or contains(@class,'kebab')]");
			WebElement actionBtn = waitUtils.waitForVisibility(actionBtnBy);
			waitElementToBeClickable(actionBtn);
			clickElement(actionBtn);

			By toggleMenuBy = By.xpath("//div[@role='menuitem' and (contains(.,'Deactivate') or contains(.,'Reactivate'))]");
			WebElement toggleItem = waitUtils.waitForVisibility(toggleMenuBy);
			waitElementToBeClickable(toggleItem);
			clickElement(toggleItem);

			// Confirm modal button
			By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Deactivate') or contains(.,'Reactivate')]");
			WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
			waitElementToBeClickable(confirmBtn);
			clickElement(confirmBtn);
			waitForBackdropToDisappear();
		} catch (Exception ignored) {}
	}

	@StepName("Edit user full name from row actions menu")
	public void editUserName(String emailOrName, String updatedFullName) {
		searchUser(emailOrName);
		openUserAction(emailOrName, "Edit User");

		By dialogBy = By.xpath("//div[@role='dialog'][.//h2[contains(.,'Edit User')]]");
		waitUtils.waitForVisibility(dialogBy);

		By nameInputBy = By.xpath("//div[@role='dialog']//label[contains(.,'Full Name')]/following-sibling::input | //div[@role='dialog']//label[contains(.,'Full Name')]/..//input");
		WebElement nameEl = waitUtils.waitForVisibility(nameInputBy);
		safeTypeInput(nameEl, updatedFullName);

		// If EditUserModal requires a Reporting To selection before saving, pick the first available user
		By pickUserTriggerBy = By.xpath("//div[@role='dialog']//button[(@role='combobox' or @aria-haspopup='listbox') and contains(.,'Pick a user')]");
		List<WebElement> pickUserBtns = waitUtils.findElementsImmediate(pickUserTriggerBy);
		if (!pickUserBtns.isEmpty() && pickUserBtns.get(0).isDisplayed()) {
			waitUtils.scrollIntoView(pickUserBtns.get(0));
			clickElement(pickUserBtns.get(0));
			By firstUserOptBy = By.xpath("//div[@role='listbox']//*[@role='option' and not(contains(.,'Pick a user'))][1]");
			waitUtils.clickUsingJS(waitUtils.waitForVisibility(firstUserOptBy));
			waitForListboxToClose();
		}

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'Save Changes')]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitUtils.scrollIntoView(saveBtn);
		waitUtils.waitForClickable(saveBtn);
		try {
			clickElement(saveBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(saveBtn);
		}
		waitUtils.waitForInvisibility(dialogBy);
		waitForBackdropToDisappear();
	}

	@StepName("Delete user from actions menu with audit reason")
	public void deleteUser(String emailOrName, String reason) {
		resetFiltersToAll();
		searchUser(emailOrName);
		openUserAction(emailOrName, "Delete");

		By reasonAreaBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Explain why') or contains(@class,'resize-none')]");
		WebElement reasonEl = waitUtils.waitForVisibility(reasonAreaBy);
		String effectiveReason = (reason != null && reason.trim().length() >= 10)
				? reason.trim()
				: "Automated test cleanup - deleting synthetic test user";
		safeTypeInput(reasonEl, effectiveReason);

		By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Delete') and not(@disabled)]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			clickElement(confirmBtn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(confirmBtn);
		}
		waitForBackdropToDisappear();
	}

	@StepName("Wait for deleted user to disappear from table")
	public boolean waitForUserToDisappear(String emailOrName) {
		try {
			searchUser(emailOrName);
			By rowBy = By.xpath("//table//tbody//tr[not(contains(.,'No results')) and not(contains(.,'No matches')) and contains(.,'" + emailOrName + "')]");
			boolean disappeared = waitUtils.waitUntil(d -> d.findElements(rowBy).isEmpty());
			searchUser("");
			return disappeared;
		} catch (Exception e) {
			return false;
		}
	}

	// ─────────────────────────────────────────────────────────────────────
	// Users → Mass Edit Mode & Floating Action Bar Flows
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Enter Mass Edit mode on Users screen")
	public void enterMassEditMode() {
		waitForBackdropToDisappear();
		By exitBtnBy = By.xpath("//button[contains(normalize-space(),'Exit Mass Edit')]");
		if (!waitUtils.findElementsImmediate(exitBtnBy).isEmpty()) {
			return;
		}
		By massEditBtnBy = By.xpath("//button[contains(normalize-space(),'Mass Edit')]");
		WebElement btn = waitUtils.waitForVisibility(massEditBtnBy);
		waitUtils.waitForClickable(btn);
		try {
			clickElement(btn);
		} catch (Exception e) {
			waitUtils.clickUsingJS(btn);
		}
		waitUtils.waitForVisibility(exitBtnBy);
	}

	@StepName("Exit Mass Edit mode on Users screen")
	public void exitMassEditMode() {
		By exitBtnBy = By.xpath("//button[contains(normalize-space(),'Exit Mass Edit')]");
		List<WebElement> exitBtns = waitUtils.findElementsImmediate(exitBtnBy);
		if (!exitBtns.isEmpty() && exitBtns.get(0).isDisplayed()) {
			waitUtils.clickUsingJS(exitBtns.get(0));
			waitUtils.waitForVisibility(By.xpath("//button[contains(normalize-space(),'Mass Edit') and not(contains(normalize-space(),'Exit'))]"));
		}
	}

	public boolean isMassEditModeActive() {
		List<WebElement> exitBtns = waitUtils.findElementsImmediate(By.xpath("//button[contains(normalize-space(),'Exit Mass Edit')]"));
		return !exitBtns.isEmpty() && exitBtns.get(0).isDisplayed();
	}

	@StepName("Toggle Select All users checkbox in Mass Edit mode")
	public void toggleSelectAllInMassEdit() {
		By selectAllBy = By.xpath(
				"//input[@type='checkbox' and @aria-label='Select all users']"
				+ " | //*[@role='checkbox' and contains(@aria-label,'Select all')]"
				+ " | //table//thead//input[@type='checkbox']"
				+ " | //table//thead//*[@role='checkbox']");
		WebElement cb = waitUtils.waitForVisibility(selectAllBy);
		waitUtils.scrollIntoView(cb);
		waitUtils.clickUsingJS(cb);
	}

	@StepName("Select user row checkbox in Mass Edit mode")
	public void selectUserCheckboxInMassEdit(String emailOrName) {
		By rowCbBy = By.xpath(
				"//table//tbody//tr[not(contains(.,'No results')) and not(contains(.,'No matches')) and contains(.,'" + emailOrName + "')]//input[@type='checkbox']"
				+ " | //table//tbody//tr[not(contains(.,'No results')) and not(contains(.,'No matches')) and contains(.,'" + emailOrName + "')]//*[@role='checkbox']");
		WebElement cb = waitUtils.waitForVisibility(rowCbBy);
		waitUtils.scrollIntoView(cb);
		String ariaChecked = cb.getAttribute("aria-checked");
		if (!cb.isSelected() && !"true".equalsIgnoreCase(ariaChecked)) {
			waitUtils.clickUsingJS(cb);
		}
	}

	public String getMassEditSelectionCountText() {
		By countBadgeBy = By.xpath(
				"//div[contains(@class,'sticky')]//*[contains(@class,'bg-green-100') or contains(@class,'bg-blue-100') or contains(@class,'bg-primary') or contains(translate(.,'SELECTED','selected'),'selected')]");
		return waitUtils.waitForVisibility(countBadgeBy).getText().trim();
	}

	public boolean isMassEditActionBarVisible() {
		List<WebElement> bar = waitUtils.findElementsImmediate(By.xpath("//div[contains(@class,'sticky')]//button[contains(.,'Add new role') or contains(.,'Delete')]"));
		return !bar.isEmpty() && bar.get(0).isDisplayed();
	}

	@StepName("Click Clear on floating Mass Edit action bar")
	public void clickMassEditClear() {
		By clearBtnBy = By.xpath("//div[contains(@class,'sticky')]//button[contains(normalize-space(),'Clear')]");
		WebElement clearBtn = waitUtils.waitForVisibility(clearBtnBy);
		waitUtils.clickUsingJS(clearBtn);
		waitUtils.waitUntil(d -> waitUtils.findElementsImmediate(clearBtnBy).isEmpty());
	}

	@StepName("Open Mass Edit modal action from floating bar")
	public void clickMassEditAction(String actionLabel) {
		By actionBy = By.xpath("//div[contains(@class,'sticky')]//button[contains(normalize-space(),'" + actionLabel + "')]");
		try {
			waitUtils.clickElement(actionBy);
		} catch (Exception e) {
			WebElement freshBtn = waitUtils.waitForVisibility(actionBy);
			waitUtils.clickUsingJS(freshBtn);
		}
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
	}

	public String getMassEditAffectedUsersSummary() {
		By headerBy = By.xpath("//div[@role='dialog']//h3[contains(translate(.,'AFFECTS','affects'),'affects')]");
		return waitUtils.waitForVisibility(headerBy).getText().trim();
	}

	@StepName("Apply bulk Add New Role via Mass Edit")
	public void submitMassEditAddRole(String reason) {
		By modalBy = By.xpath("//div[@role='dialog'][.//h2[contains(.,'Add new role in bulk')]]");
		waitUtils.waitForVisibility(modalBy);

		By roleSelectBy = By.xpath("//div[@role='dialog']//button[@role='combobox' or @aria-haspopup='listbox']");
		WebElement combo = waitUtils.waitForVisibility(roleSelectBy);
		waitUtils.waitUntil(d -> {
			WebElement el = d.findElement(roleSelectBy);
			String disabled = el.getAttribute("disabled");
			String txt = el.getText();
			return (disabled == null || "false".equals(disabled)) && (txt == null || !txt.contains("Loading"));
		});
		clickElement(waitUtils.waitForVisibility(roleSelectBy));

		By roleOptionBy = By.xpath("//div[@role='listbox']//*[@role='option' and not(contains(.,'Select a role'))][1]");
		WebElement firstRole = waitUtils.waitForVisibility(roleOptionBy);
		waitUtils.clickUsingJS(firstRole);
		waitForListboxToClose();

		WebElement reasonEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//textarea"));
		safeTypeInput(reasonEl, reason);

		By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'Apply to') and not(@disabled)]");
		WebElement submitBtn = waitUtils.waitForVisibility(submitBy);
		waitUtils.clickUsingJS(submitBtn);
		waitForBackdropToDisappear();
	}

	@StepName("Apply bulk Group update via Mass Edit")
	public void submitMassEditGroups(String tabLabel, String reason) {
		By modalBy = By.xpath("//div[@role='dialog'][.//h2[contains(.,'Update groups')]]");
		waitUtils.waitForVisibility(modalBy);

		By tabBy = By.xpath("//div[@role='dialog']//button[@role='tab' and contains(normalize-space(),'" + tabLabel + "')] | //div[@role='dialog']//button[contains(normalize-space(),'" + tabLabel + "')]");
		WebElement tab = waitUtils.waitForVisibility(tabBy);
		waitUtils.clickUsingJS(tab);

		By groupTriggerBy = By.xpath("//div[@role='dialog']//button[@aria-haspopup='listbox']");
		WebElement trigger = waitUtils.waitForVisibility(groupTriggerBy);
		clickElement(trigger);

		By multiOptBy = By.xpath("//div[@role='dialog']//div[@role='listbox']//*[@role='option'][1]");
		WebElement firstOpt = waitUtils.waitForVisibility(multiOptBy);
		waitUtils.clickUsingJS(firstOpt);

		List<WebElement> doneBtns = waitUtils.findElementsImmediate(By.xpath("//div[@role='dialog']//button[normalize-space()='Done']"));
		if (!doneBtns.isEmpty() && doneBtns.get(0).isDisplayed()) {
			waitUtils.clickUsingJS(doneBtns.get(0));
		} else {
			// Close compact MultiSelect panel by clicking trigger again
			waitUtils.clickUsingJS(trigger);
		}

		WebElement reasonEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//textarea"));
		safeTypeInput(reasonEl, reason);

		String submitWord = tabLabel.toLowerCase().contains("remove") ? "Remove " : "Add ";
		By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'" + submitWord + "') and not(@disabled)]");
		WebElement submitBtn = waitUtils.waitForVisibility(submitBy);
		waitUtils.clickUsingJS(submitBtn);
		waitForBackdropToDisappear();
	}

	@StepName("Apply bulk Deactivate via Mass Edit")
	public void submitMassEditDeactivate(String reason) {
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'][.//h2[contains(.,'Deactivate users')]]"));
		WebElement reasonEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//textarea"));
		safeTypeInput(reasonEl, reason);

		By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'Deactivate') and not(@disabled)]");
		WebElement submitBtn = waitUtils.waitForVisibility(submitBy);
		waitUtils.clickUsingJS(submitBtn);
		waitForBackdropToDisappear();
	}

	@StepName("Apply bulk Reactivate via Mass Edit")
	public void submitMassEditReactivate(String reason) {
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'][.//h2[contains(.,'Reactivate users')]]"));
		WebElement reasonEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//textarea"));
		safeTypeInput(reasonEl, reason);

		By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'Reactivate') and not(@disabled)]");
		WebElement submitBtn = waitUtils.waitForVisibility(submitBy);
		waitUtils.clickUsingJS(submitBtn);
		waitForBackdropToDisappear();
	}

	@StepName("Apply bulk permanent Delete via Mass Edit with typed confirmation")
	public void submitMassEditDelete(int expectedCount, String reason) {
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'][.//h2[contains(.,'Delete users in bulk')]]"));
		WebElement reasonEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//textarea"));
		safeTypeInput(reasonEl, reason);

		WebElement confirmInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='text']"));
		safeTypeInput(confirmInput, "DELETE " + expectedCount);

		By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'Delete " + expectedCount + "') and not(@disabled)]");
		WebElement submitBtn = waitUtils.waitForVisibility(submitBy);
		waitUtils.clickUsingJS(submitBtn);
		waitForBackdropToDisappear();
	}
}
