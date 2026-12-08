package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

/**
 * Page object for Device Management (/admin/devices and /super-admin/devices):
 * approved devices, pending approval requests, rejected devices, sign-in rules, and filters.
 */
public class DeviceManagement extends AbstractComponent {

	public DeviceManagement(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[contains(normalize-space(),'Device Management')]")
	private WebElement pageHeading;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') and contains(@placeholder,'device')]")
	private WebElement searchInput;

	@StepName("Navigate to Device Management screen")
	public void goToDeviceManagement() {
		openSidebarSection("Device Management", "/devices");
		waitForPageLoaded();
	}

	public void waitForPageLoaded() {
		try {
			waitUtils.waitForUrlContains("/devices");
		} catch (Exception ignored) {
		}
		waitUtils.waitForVisibility(pageHeading);
	}

	public String getPageHeading() {
		waitUtils.waitForVisibility(pageHeading);
		return pageHeading.getText().trim();
	}

	@StepName("Switch Device Management tab")
	public void selectTab(String tabLabel) {
		By tabBy = By.xpath("//button[@role='tab' and contains(normalize-space(),'" + tabLabel + "')]");
		WebElement tab = waitUtils.waitForVisibility(tabBy);
		waitUtils.scrollIntoView(tab);
		try {
			clickElement(tab);
		} catch (Exception e) {
			waitUtils.clickUsingJS(tab);
		}
	}

	public boolean isTabSelected(String tabLabel) {
		By tabBy = By.xpath("//button[@role='tab' and contains(normalize-space(),'" + tabLabel + "')]");
		List<WebElement> tabs = waitUtils.findElementsImmediate(tabBy);
		return !tabs.isEmpty() && "true".equalsIgnoreCase(tabs.get(0).getAttribute("aria-selected"));
	}

	public boolean isSignInRulesButtonPresent() {
		return !waitUtils.findElementsImmediate(By.xpath("//button[contains(normalize-space(),'Sign-in rules')]")).isEmpty();
	}

	public void searchDevices(String query) {
		waitUtils.waitForVisibility(searchInput);
		safeTypeInput(searchInput, query);
	}
}
