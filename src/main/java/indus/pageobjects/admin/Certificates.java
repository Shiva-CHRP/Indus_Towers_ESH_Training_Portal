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
 * Page object for Admin Certificate Templates (/admin/certificates):
 * Built-in & Custom template tabs, search, Certified By modal, and Create Template navigation.
 */
public class Certificates extends AbstractComponent {

	public Certificates(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[contains(normalize-space(),'Certificate Templates')]")
	private WebElement pageHeading;

	@FindBy(xpath = "//input[contains(@placeholder,'Search templates')]")
	private WebElement searchInput;

	@StepName("Navigate to Certificate Templates screen")
	public void goToCertificates() {
		openSidebarSection("Certificates", "/certificates");
		waitForPageLoaded();
	}

	public void waitForPageLoaded() {
		try {
			waitUtils.waitForUrlContains("/certificates");
		} catch (Exception ignored) {
		}
		waitUtils.waitForVisibility(pageHeading);
	}

	public String getPageHeading() {
		waitUtils.waitForVisibility(pageHeading);
		return pageHeading.getText().trim();
	}

	@StepName("Select Certificate Templates tab")
	public void selectTab(String tabLabel) {
		By tabBy = By.xpath("//button[@role='tab' and contains(normalize-space(),'" + tabLabel + "')]");
		WebElement tab = waitUtils.waitForVisibility(tabBy);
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

	public void searchTemplates(String query) {
		if (!waitUtils.findElementsImmediate(By.xpath("//input[contains(@placeholder,'Search templates')]")).isEmpty()) {
			safeTypeInput(searchInput, query);
		}
	}
}
