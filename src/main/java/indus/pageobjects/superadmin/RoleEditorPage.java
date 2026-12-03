package indus.pageobjects.superadmin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class RoleEditorPage extends AbstractComponent {

	public RoleEditorPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[contains(@class,'font-bold')]")
	private WebElement roleHeading;

	@FindBy(xpath = "//span[normalize-space()='Locked']")
	private WebElement lockedBadge;

	@FindBy(xpath = "//button[contains(.,'Save changes')]")
	private WebElement saveChangesButton;

	@FindBy(xpath = "//button[@role='tab' and (contains(.,'Permissions') or contains(.,'permissions'))] | //button[contains(.,'Permissions')]")
	private WebElement permissionsTab;

	@FindBy(xpath = "//button[@role='tab' and (contains(.,'Users') or contains(.,'People') or contains(.,'Members'))] | //button[contains(.,'Users') or contains(.,'People') or contains(.,'Members')]")
	private WebElement usersTab;

	@FindBy(xpath = "//button[contains(normalize-space(.),'Back to Roles') or contains(@aria-label,'Back')] | //a[contains(normalize-space(.),'Back to Roles')]")
	private WebElement backButton;

	@StepName("Verify if Role Editor is loaded")
	public boolean isRoleEditorOpen() {
		try {
			waitUtils.waitForUrlContains("/roles");
			return true;
		} catch (Exception ignored) {}
		try {
			By headerBy = By.xpath("//button[@role='tab' and contains(.,'Permissions')] | //button[contains(.,'Save changes')] | //span[normalize-space()='Locked']");
			WebElement el = waitUtils.waitForVisibility(headerBy);
			return el != null && el.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	/** Quick non-blocking check whether the browser is already on the Role Editor view. */
	public boolean isOnRoleEditorScreen() {
		try {
			return driver.getCurrentUrl().contains("/roles") 
					|| (!driver.findElements(By.xpath("//button[@role='tab' and contains(.,'Permissions')] | //button[contains(.,'Save changes')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Get role title from Role Editor header")
	public String getRoleTitle() {
		waitElementToAppear(roleHeading);
		return roleHeading.getText().trim();
	}

	@StepName("Switch to Permissions tab")
	public void clickPermissionsTab() {
		By permTabBy = By.xpath("//button[@role='tab' and (contains(.,'Permissions') or contains(.,'permissions'))] | //button[contains(.,'Permissions')]");
		try {
			waitUtils.clickElement(permTabBy);
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(permTabBy);
				waitUtils.clickUsingJS(btn);
			} catch (Exception ignored) {}
		}
	}

	@StepName("Check if Permissions tab is active")
	public boolean isPermissionsTabActive() {
		try {
			String state = permissionsTab.getAttribute("data-state");
			String aria = permissionsTab.getAttribute("aria-selected");
			return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria) || isPermissionsSurfaceDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Verify Permissions surface is displayed")
	public boolean isPermissionsSurfaceDisplayed() {
		try {
			By locator = By.xpath("//table | //div[contains(@class,'divide-y')] | //button[@role='checkbox']");
			WebElement el = waitUtils.waitForVisibility(locator);
			return el != null && el.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Switch to Users tab")
	public void clickUsersTab() {
		By usersTabBy = By.xpath("//button[@role='tab' and (contains(.,'Users') or contains(.,'People') or contains(.,'Members'))] | //button[contains(.,'Users') or contains(.,'People') or contains(.,'Members')]");
		try {
			waitUtils.clickElement(usersTabBy);
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(usersTabBy);
				waitUtils.clickUsingJS(btn);
			} catch (Exception ignored) {}
		}
	}

	@StepName("Check if Users tab is active")
	public boolean isUsersTabActive() {
		try {
			String state = usersTab.getAttribute("data-state");
			String aria = usersTab.getAttribute("aria-selected");
			return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Verify Users surface is displayed on Role Editor")
	public boolean isUsersSurfaceDisplayed() {
		try {
			By locator = By.xpath("//div[contains(@class,'space-y')] | //table | //p[contains(.,'user')] | //button[contains(.,'Assign')] | //input[contains(@placeholder,'Search')]");
			WebElement el = waitUtils.waitForVisibility(locator);
			return el != null && el.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Verify if role has locked template badge")
	public boolean isRoleLocked() {
		try {
			return lockedBadge.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Toggle permission checkbox for a feature")
	public void toggleFeatureCheckbox(String featureName) {
		By checkboxBy = By.xpath(
				"(//*[self::span or self::p or self::td or self::div][normalize-space(.)='" + featureName + "']"
						+ "[not(.//*[normalize-space(.)='" + featureName + "'])]"
						+ "/ancestor::*[.//button[@role='checkbox']][1]//button[@role='checkbox'])[1]");
		WebElement cb = waitUtils.waitForVisibility(checkboxBy);
		scrollToElement(cb);
		waitElementToBeClickable(cb);
		cb.click();
	}

	/** Quick non-blocking check whether a Save changes button is rendered. */
	public boolean isSaveButtonVisible() {
		try {
			return !driver.findElements(By.xpath("//button[contains(.,'Save changes')]")).isEmpty()
					&& saveChangesButton.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Save Changes button is enabled")
	public boolean isSaveButtonEnabled() {
		try {
			return saveChangesButton.isEnabled();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click Save Changes button")
	public void clickSaveChanges() {
		try {
			if (saveChangesButton.isEnabled()) {
				waitElementToBeClickable(saveChangesButton);
				saveChangesButton.click();
			}
		} catch (Exception ignored) {}
	}

	@StepName("Navigate back to Roles list")
	public void clickBack() {
		try {
			waitElementToBeClickable(backButton);
			backButton.click();
		} catch (Exception ignored) {}
	}
}
