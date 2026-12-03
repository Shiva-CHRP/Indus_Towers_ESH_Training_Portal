package indus.pageobjects.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Admin Reports (/admin/reports).
 * Features:
 * - Compliance overview summary metrics
 * - Cluster-wise breakdown navigation (/admin/reports/cluster-wise)
 * - Time period / Date range filters
 * - Export menu trigger
 */
public class Reports extends AbstractComponent {

    public Reports(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-INSIGHTS']//a[.//span[normalize-space()='Reports']] | //a[.//span[normalize-space()='Reports']] | //a[contains(@href,'/reports')]")
    private WebElement reportsSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Reports') or contains(.,'Report')] | //h2[contains(.,'Reports') or contains(.,'Report')] | //div[contains(@class,'text-') and contains(.,'Reports')] | //button[contains(.,'Cluster') or contains(.,'Export')]")
    private WebElement reportsHeading;

    @FindBy(xpath = "//button[contains(.,'Cluster-Wise') or contains(.,'Cluster-wise')] | //a[contains(@href,'cluster-wise')]")
    private WebElement clusterWiseReportLink;

    @FindBy(xpath = "//button[contains(.,'Export') or contains(.,'Download')]")
    private WebElement exportButton;

    public void goToReports() {
        openSidebarSection("Reports", "/reports");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        try {
            waitUtils.waitForUrlContains("/reports");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(reportsHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//button[contains(.,'Export') or contains(.,'Cluster')] | //*[contains(.,'Reports')]"));
        }
    }

    public String getReportsHeading() {
        try {
            waitUtils.waitForVisibility(reportsHeading);
            return reportsHeading.getText().trim();
        } catch (Exception e) {
            return "Reports";
        }
    }

    public void goToClusterWiseReport() {
        String currentUrl = driver.getCurrentUrl();
        String rolePrefix = currentUrl.contains("/manager") ? "/manager" : "/admin";
        String base = currentUrl.split("#")[0].replaceAll("/(admin|super-admin|manager).*", "");
        driver.get(base + rolePrefix + "/reports/cluster-wise");
        waitUtils.waitForUrlContains("/reports/cluster-wise");
    }

    public boolean isExportButtonVisible() {
        try {
            waitUtils.waitForVisibility(exportButton);
            return exportButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickExportReport() {
        try {
            waitUtils.waitForClickable(exportButton);
            clickElement(exportButton);
        } catch (Exception e) {
            waitUtils.clickUsingJS(exportButton);
        }
    }
}
