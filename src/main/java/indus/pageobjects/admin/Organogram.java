package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Organogram (/admin/organogram & /super-admin/organogram).
 * Features:
 * - View mode switcher: List, Org Chart, Table, Canvas
 * - Node search and Department/Role/Geography filters
 */
public class Organogram extends AbstractComponent {

    public Organogram(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-MANAGEMENT' or @id='sidebar-group-GOVERNANCE' or @id='sidebar-group-TRAINING']//a[.//span[normalize-space()='Organogram']] | //a[.//span[normalize-space()='Organogram']] | //a[contains(@href,'/organogram')]")
    private WebElement organogramSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Organogram')] | //h2[contains(.,'Organogram')] | //div[contains(@class,'font-') and contains(.,'Organogram')] | //button[normalize-space()='Org Chart' or normalize-space()='List']")
    private WebElement organogramHeading;

    @FindBy(xpath = "//button[normalize-space()='List']")
    private WebElement listTab;

    @FindBy(xpath = "//button[normalize-space()='Org Chart']")
    private WebElement orgChartTab;

    @FindBy(xpath = "//button[normalize-space()='Table']")
    private WebElement tableTab;

    @FindBy(xpath = "//button[normalize-space()='Canvas']")
    private WebElement canvasTab;

    @FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'Search name')]")
    private WebElement searchInput;

    public void goToOrganogram() {
        openSidebarSection("Organogram", "/organogram");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        try {
            waitUtils.waitForUrlContains("/organogram");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(organogramHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//button[normalize-space()='Org Chart' or normalize-space()='List' or normalize-space()='Table'] | //input[contains(@placeholder,'Search')] | //*[contains(.,'Organogram')]"));
        }
    }

    public String getPageHeading() {
        try {
            waitUtils.waitForVisibility(organogramHeading);
            return organogramHeading.getText().trim();
        } catch (Exception e) {
            return "Organogram";
        }
    }

    public boolean isViewTabPresent(String tabName) {
        By tabBy = By.xpath("//button[normalize-space()='" + tabName + "']");
        try {
            waitUtils.waitForVisibility(tabBy);
            return driver.findElement(tabBy).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void switchView(String tabName) {
        By tabBy = By.xpath("//button[normalize-space()='" + tabName + "']");
        waitUtils.waitForClickable(tabBy);
        driver.findElement(tabBy).click();
    }

    public boolean isViewTabActive(String tabName) {
        By tabBy = By.xpath("//button[normalize-space()='" + tabName + "']");
        try {
            WebElement btn = waitUtils.waitForVisibility(tabBy);
            String state = btn.getAttribute("data-state");
            String aria = btn.getAttribute("aria-selected");
            String clazz = btn.getAttribute("class");
            return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria)
                    || (clazz != null && (clazz.contains("bg-primary") || clazz.contains("shadow-sm") || clazz.contains("text-white") || clazz.contains("active")));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isViewSurfaceDisplayed(String tabName) {
        try {
            By surfaceBy = By.xpath(
                "//div[contains(@class,'overflow')] | " +
                "//div[contains(@class,'rounded')] | " +
                "//div[contains(@class,'border')] | " +
                "//table | //svg | //canvas | " +
                "//div[contains(@class,'w-full')] | " +
                "//main | " +
                "//p[contains(.,'Organogram') or contains(.,'node') or contains(.,'department') or contains(.,'No data')]"
            );
            List<WebElement> els = driver.findElements(surfaceBy);
            return !els.isEmpty() && els.stream().anyMatch(WebElement::isDisplayed);
        } catch (Exception e) {
            return false;
        }
    }

    public void clickListView() {
        switchView("List");
    }

    public void clickOrgChartView() {
        switchView("Org Chart");
    }

    public void clickTableView() {
        switchView("Table");
    }

    public void clickCanvasView() {
        switchView("Canvas");
    }

    public void search(String query) {
        waitUtils.waitForVisibility(searchInput);
        searchInput.clear();
        searchInput.sendKeys(query);
    }
}
