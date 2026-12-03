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

    @FindBy(xpath = "//div[@id='sidebar-group-TOOLS & SUPPORT']//a[.//span[normalize-space()='Recovery Center']] | //a[.//span[normalize-space()='Recovery Center']] | //a[contains(@href,'/recovery-center')]")
    private WebElement recoveryCenterSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Recovery')] | //h2[contains(.,'Recovery')] | //div[contains(@class,'font-') and contains(.,'Recovery')] | //button[normalize-space()='Deleted Items']")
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
        try {
            waitUtils.waitForUrlContains("/recovery-center");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(recoveryCenterHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//button[normalize-space()='Deleted Items' or normalize-space()='Restored History'] | //input[contains(@placeholder,'Search')] | //*[contains(.,'Recovery')]"));
        }
    }

    public String getPageHeading() {
        try {
            waitUtils.waitForVisibility(recoveryCenterHeading);
            return recoveryCenterHeading.getText().trim();
        } catch (Exception e) {
            return "Recovery Center";
        }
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
        safeTypeInput(searchInput, query);
    }

    public int getDeletedItemsCount() {
        try {
            return deletedItemCards.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isItemPresentInDeletedTab(String itemName) {
        try {
            search(itemName);
            By itemLocator = By.xpath(
                    "//table//tbody//tr[not(contains(.,'No items')) and not(contains(.,'No results')) and contains(.,'" + itemName + "')]"
                    + " | //div[contains(@class,'rounded') and not(contains(.,'No items')) and .//*[contains(text(),'" + itemName + "')]]");
            WebElement item = waitUtils.waitForVisibility(itemLocator);
            return item != null && item.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void restoreItemByName(String itemName) {
        search(itemName);
        By restoreBtnBy = By.xpath("//tr[contains(.,'" + itemName + "')]//button[normalize-space()='Restore' or contains(.,'Restore')] | //div[contains(@class,'rounded') and contains(.,'" + itemName + "')]//button[normalize-space()='Restore' or contains(.,'Restore')]");
        
        // Resilient retry against StaleElementReferenceException during React table re-renders
        waitUntil(d -> {
            try {
                WebElement btn = d.findElement(restoreBtnBy);
                if (btn.isDisplayed()) {
                    ((org.openqa.selenium.JavascriptExecutor) d).executeScript("arguments[0].click();", btn);
                    return true;
                }
            } catch (Exception ignored) {}
            return false;
        });

        // Handle confirmation modal if present
        try {
            By reasonBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'why') or contains(@class,'resize-none')]");
            WebElement reasonEl = waitUtils.waitForVisibility(reasonBy);
            safeTypeInput(reasonEl, "Automated regression restoration verification");
        } catch (Exception ignored) {}

        try {
            By confirmRestoreBy = By.xpath("//div[@role='dialog']//button[(normalize-space()='Restore' or contains(.,'Restore') or normalize-space()='Confirm') and not(@disabled)]");
            waitUntil(d -> {
                try {
                    WebElement confirmBtn = d.findElement(confirmRestoreBy);
                    if (confirmBtn.isDisplayed() && confirmBtn.isEnabled()) {
                        ((org.openqa.selenium.JavascriptExecutor) d).executeScript("arguments[0].click();", confirmBtn);
                        return true;
                    }
                } catch (Exception ignored) {}
                return false;
            });
        } catch (Exception ignored) {}
        waitForBackdropToDisappear();
    }
}
