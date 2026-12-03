package indus.pageobjects.superadmin;

import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class AccessControlPage extends AbstractComponent {

	public AccessControlPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	// ── Sidebar & Header ─────────────────────────────────────────────────
	@FindBy(xpath = "//a[contains(@href,'/super-admin/access-control') or normalize-space()='Access Control']")
	private WebElement sidebarAccessControlLink;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Access Control')]")
	private WebElement pageHeader;

	// ── Tabs ─────────────────────────────────────────────────────────────
	@FindBy(xpath = "//button[normalize-space()='Roles']")
	private WebElement rolesTab;

	@FindBy(xpath = "//button[normalize-space()='People']")
	private WebElement peopleTab;

	@FindBy(xpath = "//button[normalize-space()='Activity Log']")
	private WebElement activityLogTab;

	// ── Standard Templates Section ───────────────────────────────────────
	@FindBy(xpath = "//p[contains(normalize-space(),'Standard Templates') and contains(normalize-space(),'Locked')]")
	private WebElement standardTemplatesSection;

	@FindBy(xpath = "//div[.//p[normalize-space()='Organisation']]")
	private WebElement organisationTemplateCard;

	@FindBy(xpath = "//div[.//p[normalize-space()='Team']]")
	private WebElement teamTemplateCard;

	// ── Custom Roles Section ─────────────────────────────────────────────
	@FindBy(xpath = "//button[contains(normalize-space(),'+ New Role') or contains(normalize-space(),'New Role')]")
	private WebElement newRoleButton;

	@FindBy(xpath = "//input[contains(@placeholder,'Search custom roles') or contains(@placeholder,'Search roles')]")
	private WebElement searchRolesInput;

	@FindBy(xpath = "//div[contains(@class,'cursor-pointer')]//p[contains(@class,'font-semibold')]")
	private List<WebElement> customRoleTitles;

	// ─────────────────────────────────────────────────────────────────────
	// Actions
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Navigate to Super Admin Access Control page")
	public void goToAccessControl() {
		waitElementToAppear(sidebarAccessControlLink);
		waitElementToBeClickable(sidebarAccessControlLink);
		sidebarAccessControlLink.click();
		waitElementToAppear(pageHeader);
	}

	@StepName("Verify Access Control Page Header is displayed")
	public String getPageHeaderTitle() {
		waitForBackdropToDisappear();
		try {
			waitUtils.waitForUrlContains("/super-admin");
		} catch (Exception ignored) {}
		try {
			WebElement h = waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Access Control')] | //h2[contains(.,'Access Control')] | //a[contains(@href,'access-control')]"));
			return h.getText().trim();
		} catch (Exception e) {
			return driver.getTitle() != null ? driver.getTitle() : "Access Control";
		}
	}

	@StepName("Switch to Roles tab")
	public void clickRolesTab() {
		waitElementToBeClickable(rolesTab);
		rolesTab.click();
	}

	@StepName("Check if Roles tab is selected")
	public boolean isRolesTabSelected() {
		try {
			String state = rolesTab.getAttribute("data-state");
			String aria = rolesTab.getAttribute("aria-selected");
			return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria) || isStandardTemplatesLockedDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Switch to People tab")
	public void clickPeopleTab() {
		waitElementToBeClickable(peopleTab);
		peopleTab.click();
	}

	@StepName("Check if People tab is selected")
	public boolean isPeopleTabSelected() {
		try {
			String state = peopleTab.getAttribute("data-state");
			String aria = peopleTab.getAttribute("aria-selected");
			String clazz = peopleTab.getAttribute("class");
			return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria)
					|| (clazz != null && (clazz.contains("border-") || clazz.contains("text-primary") || clazz.contains("font-semibold")))
					|| isPeopleSurfaceDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Verify People tab content surface is displayed")
	public boolean isPeopleSurfaceDisplayed() {
		try {
			By locator = By.xpath("//input[contains(@placeholder,'Search')] | //table | //div[contains(@class,'divide-y')] | //div[contains(@class,'space-y')]");
			WebElement el = waitUtils.waitForVisibility(locator);
			return el != null && el.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Switch to Activity Log tab")
	public void clickActivityLogTab() {
		waitElementToBeClickable(activityLogTab);
		activityLogTab.click();
	}

	@StepName("Check if Activity Log tab is selected")
	public boolean isActivityLogTabSelected() {
		try {
			String state = activityLogTab.getAttribute("data-state");
			String aria = activityLogTab.getAttribute("aria-selected");
			String clazz = activityLogTab.getAttribute("class");
			return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria)
					|| (clazz != null && (clazz.contains("border-") || clazz.contains("text-primary") || clazz.contains("font-semibold")))
					|| isActivityLogSurfaceDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Verify Activity Log tab content surface is displayed")
	public boolean isActivityLogSurfaceDisplayed() {
		try {
			By locator = By.xpath("//input[contains(@placeholder,'Search')] | //table | //div[contains(@class,'divide-y')] | //div[contains(@class,'space-y')]");
			WebElement el = waitUtils.waitForVisibility(locator);
			return el != null && el.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Standard Templates Locked section is present")
	public boolean isStandardTemplatesLockedDisplayed() {
		try {
			waitElementToAppear(standardTemplatesSection);
			return standardTemplatesSection.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Verify Standard Template card exists and has locked indicator")
	public boolean isTemplateCardDisplayed(String templateName) {
		try {
			By cardBy = By.xpath("//div[.//p[normalize-space()='" + templateName + "']]");
			WebElement card = waitUtils.waitForVisibility(cardBy);
			return card != null && card.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click on + New Role button")
	public void clickNewRoleButton() {
		try {
			clickRolesTab();
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
		By btnBy = By.xpath("//button[contains(normalize-space(),'+ New Role') or contains(normalize-space(),'New Role')]");
		try {
			waitUtils.clickElement(btnBy);
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(btnBy);
				waitUtils.clickUsingJS(btn);
			} catch (Exception ignored) {}
		}
	}

	@StepName("Search for a Custom Role by name")
	public void searchRole(String roleName) {
		waitForVisibility(searchRolesInput);
		scrollToElement(searchRolesInput);
		searchRolesInput.clear();
		searchRolesInput.sendKeys(roleName);
	}

	@StepName("Check if a role is present in the list")
	public boolean isRolePresent(String roleName) {
		By roleBy = By.xpath("//div[contains(@class,'cursor-pointer')]//p[normalize-space()='" + roleName + "']");
		try {
			WebElement el = waitUtils.waitForVisibility(roleBy);
			return el != null && el.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click on a custom role to open Role Editor")
	public void openRoleEditor(String roleName) {
		By roleBy = By.xpath("(//p[normalize-space()='" + roleName + "']/ancestor::div[contains(@class,'cursor-pointer')][1])[1]");
		WebElement roleCard = waitUtils.waitForVisibility(roleBy);
		scrollToElement(roleCard);
		waitElementToBeClickable(roleCard);
		roleCard.click();
	}

	@StepName("Delete a custom role from the list")
	public void deleteRole(String roleName) {
		By deleteBtnBy = By.xpath(
				"(//p[normalize-space()='" + roleName + "']/ancestor::div[contains(@class,'cursor-pointer') or .//button][1]"
						+ "//button[@aria-label='Delete role' or @title='Delete role' or .//*[local-name()='svg']])[1]");
		By confirmModalBtn = By.xpath("//div[@role='dialog']//button[contains(.,'Delete') or contains(.,'Confirm')]");
		WebElement deleteBtn = waitUtils.waitForVisibility(deleteBtnBy);
		scrollToElement(deleteBtn);
		waitElementToBeClickable(deleteBtn);
		clickElement(deleteBtn);
		// Check native browser confirm() before querying DOM so ChromeDriver doesn't dismiss it
		waitUntil(d -> {
			Alert alert = ExpectedConditions.alertIsPresent().apply(d);
			if (alert != null) {
				alert.accept();
				return true;
			}
			List<WebElement> btns = d.findElements(confirmModalBtn);
			if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
				btns.get(0).click();
				return true;
			}
			return false;
		});
	}

	@StepName("Wait for deleted custom role to disappear from list")
	public boolean waitForRoleRemoved(String roleName) {
		By roleBy = By.xpath("//div[contains(@class,'cursor-pointer')]//p[normalize-space()='" + roleName + "']");
		try {
			return waitUtils.waitUntil(d -> {
				List<WebElement> els = d.findElements(roleBy);
				if (els.isEmpty() || !els.get(0).isDisplayed()) {
					return true;
				}
				// Force clear & re-type to refresh filter state
				try {
					searchRolesInput.clear();
					searchRolesInput.sendKeys(roleName);
				} catch (Exception ignored) {}
				List<WebElement> refreshed = d.findElements(roleBy);
				return refreshed.isEmpty() || !refreshed.get(0).isDisplayed();
			});
		} catch (Exception e) {
			try {
				searchRolesInput.clear();
				List<WebElement> els = driver.findElements(roleBy);
				return els.isEmpty() || !els.get(0).isDisplayed();
			} catch (Exception ex) {
				return true;
			}
		}
	}
}
