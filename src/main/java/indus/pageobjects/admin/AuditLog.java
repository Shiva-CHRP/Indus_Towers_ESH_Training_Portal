package indus.pageobjects.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

/**
 * Page object for Admin Audit Log (/admin/audit-log): KPI cards, filters, search, and audit entries.
 */
public class AuditLog extends AbstractComponent {

	public AuditLog(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[contains(normalize-space(),'Audit Log')]")
	private WebElement pageHeading;

	@FindBy(xpath = "//main//input[contains(@placeholder,'Search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Refresh')]")
	private WebElement refreshButton;

	@StepName("Navigate to Admin Audit Log screen")
	public void goToAuditLog() {
		openSidebarSection("Audit Log", "/audit-log");
		waitForPageLoaded();
	}

	public void waitForPageLoaded() {
		try {
			waitUtils.waitForUrlContains("/audit-log");
		} catch (Exception ignored) {
		}
		waitUtils.waitForVisibility(pageHeading);
		try {
			waitUtils.waitUntil(d ->
					!waitUtils.findElementsImmediate(By.xpath("//main//table | //main//*[contains(normalize-space(),\"isn't available yet\") or contains(normalize-space(),'No audit entries')]")).isEmpty());
		} catch (Exception ignored) {
		}
	}

	public String getPageHeading() {
		waitUtils.waitForVisibility(pageHeading);
		return pageHeading.getText().trim();
	}

	public void searchLogs(String query) {
		try {
			java.util.List<WebElement> inputs = waitUtils.findElementsImmediate(By.xpath("//main//input[contains(@placeholder,'Search')]"));
			if (!inputs.isEmpty() && inputs.get(0).isDisplayed()) {
				safeTypeInput(inputs.get(0), query);
			}
		} catch (org.openqa.selenium.StaleElementReferenceException ignored) {
		}
	}

	public void clickRefresh() {
		if (!waitUtils.findElementsImmediate(By.xpath("//button[contains(normalize-space(),'Refresh')]")).isEmpty()) {
			clickElement(refreshButton);
		}
	}
}
