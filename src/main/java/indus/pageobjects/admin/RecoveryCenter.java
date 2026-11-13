package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Recovery Center (/admin/recovery-center).
 * Features:
 * - Soft-deleted items table and restored history tabs
 * - Type filtering chips (All Types, Users, Courses, Groups, etc.)
 * - Search query filter
 * - Restore & permanent delete triggers
 */
public class RecoveryCenter extends AbstractComponent {

    public RecoveryCenter(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-TOOLS & SUPPORT']//a[.//span[normalize-space()='Recovery Center']]")
    private WebElement recoveryCenterSidebarLink;

    @FindBy(xpath = "//h1[normalize-space()='Recovery Center']")
    private WebElement recoveryCenterHeading;

    @FindBy(xpath = "//button[normalize-space()='Deleted Items']")
    private WebElement deletedItemsTab;

    @FindBy(xpath = "//button[normalize-space()='Restored History']")
    private WebElement restoredHistoryTab;

    @FindBy(xpath = "//input[contains(@placeholder,'Search deleted items') or contains(@placeholder,'Search')]")
    private WebElement searchInput;

    @FindBy(xpath = "//div[contains(@class,'grid')]//div[contains(@class,'rounded-xl border')]")
    private List<WebElement> deletedItemCards;

    public void goToRecoveryCenter() {
        openSidebarSection("Recovery Center", "/recovery-center");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        waitUtils.waitForVisibility(recoveryCenterHeading);
    }

    public String getPageHeading() {
        waitUtils.waitForVisibility(recoveryCenterHeading);
        return recoveryCenterHeading.getText().trim();
    }

    public void selectDeletedItemsTab() {
        waitUtils.waitForClickable(deletedItemsTab);
        deletedItemsTab.click();
    }

    public boolean isDeletedItemsTabSelected() {
        try {
            String state = deletedItemsTab.getAttribute("data-state");
            String aria = deletedItemsTab.getAttribute("aria-selected");
            return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria) || isDeletedItemsSurfaceDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isDeletedItemsSurfaceDisplayed() {
        try {
            By locator = By.xpath("//input[contains(@placeholder,'Search')] | //div[contains(@class,'grid')] | //table | //p[contains(.,'deleted')]");
            WebElement el = waitUtils.waitForVisibility(locator);
            return el != null && el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void selectRestoredHistoryTab() {
        waitUtils.waitForClickable(restoredHistoryTab);
        restoredHistoryTab.click();
    }

    public boolean isRestoredHistoryTabSelected() {
        try {
            String state = restoredHistoryTab.getAttribute("data-state");
            String aria = restoredHistoryTab.getAttribute("aria-selected");
            return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria) || isRestoredHistorySurfaceDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isRestoredHistorySurfaceDisplayed() {
        try {
            By locator = By.xpath("//table | //div[contains(@class,'divide-y')] | //p[contains(.,'restored') or contains(.,'No restored') or contains(.,'history')] | //div[contains(@class,'space-y')]");
            WebElement el = waitUtils.waitForVisibility(locator);
            return el != null && el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void filterByType(String typeLabel) {
        By typeChipBy = By.xpath("//button[contains(.,'" + typeLabel + "')]");
        waitUtils.waitForClickable(typeChipBy);
        driver.findElement(typeChipBy).click();
    }

    public boolean isFilterTypeActive(String typeLabel) {
        By typeChipBy = By.xpath("//button[contains(.,'" + typeLabel + "')]");
        try {
            WebElement chip = waitUtils.waitForVisibility(typeChipBy);
            String state = chip.getAttribute("data-state");
            String aria = chip.getAttribute("aria-selected");
            String clazz = chip.getAttribute("class");
            return "active".equalsIgnoreCase(state) || "true".equalsIgnoreCase(aria)
                    || (clazz != null && (clazz.contains("bg-primary") || clazz.contains("shadow-sm") || clazz.contains("text-white") || clazz.contains("border-primary")));
        } catch (Exception e) {
            return false;
        }
    }

    public void search(String query) {
        waitUtils.waitForVisibility(searchInput);
        searchInput.clear();
        searchInput.sendKeys(query);
    }

    public int getDeletedItemsCount() {
        try {
            return deletedItemCards.size();
        } catch (Exception e) {
            return 0;
        }
    }
}
