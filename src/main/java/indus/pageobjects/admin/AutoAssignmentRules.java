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
 * Page object for Admin Auto Assignment Rules (/admin/auto-assignment):
 * policy metrics, Card/List view toggle, search, and Create Policy trigger.
 */
public class AutoAssignmentRules extends AbstractComponent {

	public AutoAssignmentRules(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[contains(normalize-space(),'Auto-Assignment Policy') or contains(normalize-space(),'Auto Assignment')]")
	private WebElement pageHeading;

	@FindBy(xpath = "//input[contains(@placeholder,'Search policies')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create Policy')]")
	private WebElement createPolicyButton;

	@StepName("Navigate to Auto Assignment Rules screen")
	public void goToAutoAssignmentRules() {
		openSidebarSection("Auto Assignment Rules", "/auto-assignment");
		waitForPageLoaded();
	}

	public void waitForPageLoaded() {
		try {
			waitUtils.waitForUrlContains("/auto-assignment");
		} catch (Exception ignored) {
		}
		waitUtils.waitForVisibility(pageHeading);
	}

	public String getPageHeading() {
		waitUtils.waitForVisibility(pageHeading);
		return pageHeading.getText().trim();
	}

	@StepName("Toggle Auto-Assignment view mode")
	public void switchViewMode(String label) {
		By tabBy = By.xpath("//button[@role='tab' and normalize-space()='" + label + "']");
		List<WebElement> tabs = waitUtils.findElementsImmediate(tabBy);
		if (!tabs.isEmpty()) {
			clickElement(tabs.get(0));
		}
	}

	public boolean isCreatePolicyButtonDisplayed() {
		return !waitUtils.findElementsImmediate(By.xpath("//button[contains(normalize-space(),'Create Policy')]")).isEmpty();
	}

	public void searchPolicies(String query) {
		if (!waitUtils.findElementsImmediate(By.xpath("//input[contains(@placeholder,'Search policies')]")).isEmpty()) {
			safeTypeInput(searchInput, query);
		}
	}
}
