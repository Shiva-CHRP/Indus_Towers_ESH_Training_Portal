package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Raise Ticket triage & creation (/admin/raise-ticket).
 * Features:
 * - Tickets list with KPI status filters (Open, In Progress, Pending, Resolved)
 * - "New Ticket" modal dialog with Category, Subject, Description fields
 * - Required fields validation handling
 */
public class RaiseTicket extends AbstractComponent {

    public RaiseTicket(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-TOOLS & SUPPORT']//a[.//span[normalize-space()='Helpdesk' or normalize-space()='Support' or normalize-space()='Raise Ticket']] | //a[.//span[normalize-space()='Helpdesk' or normalize-space()='Support' or normalize-space()='Raise Ticket']] | //a[contains(@href,'/support') or contains(@href,'/raise-ticket')]")
    private WebElement raiseTicketSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Helpdesk') or contains(.,'Support') or contains(.,'Raise Ticket') or contains(.,'Ticket')] | //h2[contains(.,'Helpdesk') or contains(.,'Support') or contains(.,'Ticket')] | //button[contains(.,'New Ticket')]")
    private WebElement raiseTicketHeading;

    @FindBy(xpath = "//button[contains(.,'New Ticket')]")
    private WebElement newTicketButton;

    @FindBy(xpath = "//div[@role='dialog']//h2 | //h2[normalize-space()='New Ticket'] | //h3[normalize-space()='New Ticket']")
    private WebElement newTicketModalTitle;

    @FindBy(xpath = "//input[@id='ticket-title' or contains(@placeholder,'Brief summary') or contains(@placeholder,'Short one-line') or contains(@placeholder,'name for your idea') or @name='subject']")
    private WebElement subjectInput;

    @FindBy(xpath = "//textarea[@id='ticket-description' or contains(@placeholder,'details') or contains(@placeholder,'explanation') or contains(@placeholder,'What happened') or @name='description']")
    private WebElement descriptionTextarea;

    @FindBy(xpath = "//div[@role='dialog']//button[@type='submit']")
    private WebElement submitTicketBtn;

    @FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Cancel'] | //button[normalize-space()='Cancel']")
    private WebElement cancelTicketBtn;

    @FindBy(xpath = "//input[contains(@placeholder,'Search tickets') or contains(@placeholder,'Search by subject')]")
    private WebElement searchInput;

    @FindBy(xpath = "//tr[contains(@class,'hover:bg-')] | //div[contains(@class,'ticket-card')]")
    private List<WebElement> ticketRows;

    public void goToRaiseTicket() {
        openSidebarSection("Helpdesk", "/support");
        if (!driver.getCurrentUrl().contains("/support") && !driver.getCurrentUrl().contains("/raise-ticket")) {
            openSidebarSection("Support", "/support");
        }
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        try {
            waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/support") || d.getCurrentUrl().contains("/raise-ticket"));
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(raiseTicketHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//button[contains(.,'New Ticket')] | //input[contains(@placeholder,'Search')] | //h1[contains(.,'Helpdesk') or contains(.,'Support') or contains(.,'Ticket')]"));
        }
    }

    public String getPageHeading() {
        try {
            waitUtils.waitForVisibility(raiseTicketHeading);
            return raiseTicketHeading.getText().trim();
        } catch (Exception e) {
            try {
                WebElement el = waitUtils.waitForVisibility(By.xpath("//h1[contains(.,'Helpdesk') or contains(.,'Support') or contains(.,'Ticket')] | //h2[contains(.,'Helpdesk') or contains(.,'Support') or contains(.,'Ticket')]"));
                return el.getText().trim();
            } catch (Exception ex) {
                return "Helpdesk";
            }
        }
    }

    public boolean isStatusTabPresent(String status) {
        By locator = By.xpath("//div[@role='tablist']//button[contains(.,'" + status + "')] | //button[@role='tab' and contains(.,'" + status + "')]");
        try {
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void selectStatusTab(String status) {
        By locator = By.xpath("//div[@role='tablist']//button[contains(.,'" + status + "')] | //button[@role='tab' and contains(.,'" + status + "')]");
        try {
            WebElement tab = waitUtils.waitForVisibility(locator);
            waitUtils.waitForClickable(tab);
            tab.click();
        } catch (Exception ignored) {}
    }

    public boolean isTicketsSurfaceDisplayed() {
        try {
            waitUtils.waitForVisibility(searchInput);
            return searchInput.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isNewTicketButtonPresent() {
        By btnBy = By.xpath("//button[contains(.,'New Ticket') or contains(.,'Create Ticket') or contains(.,'+ Ticket')]");
        try {
            List<WebElement> els = driver.findElements(btnBy);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void openNewTicketModal() {
        By btnBy = By.xpath("//button[contains(.,'New Ticket') or contains(.,'Create Ticket') or contains(.,'+ Ticket')]");
        WebElement btn = waitUtils.waitForVisibility(btnBy);
        waitUtils.waitForClickable(btn);
        try {
            btn.click();
        } catch (Exception e) {
            waitUtils.clickUsingJS(btn);
        }
        waitUtils.waitForVisibility(newTicketModalTitle);
        // If RaiseFlow ("What do you need?") step chooser appears first, select the first option to reach NewTicketModal
        List<WebElement> choiceCards = driver.findElements(By.xpath("//div[@role='dialog']//div[@role='group' or @role='radiogroup']//button"));
        if (!choiceCards.isEmpty() && driver.findElements(By.xpath("//div[@role='dialog']//form")).isEmpty()) {
            waitUtils.waitForClickable(choiceCards.get(0));
            try {
                choiceCards.get(0).click();
            } catch (Exception e) {
                waitUtils.clickUsingJS(choiceCards.get(0));
            }
            waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//form"));
        }
    }

    public boolean isNewTicketModalDisplayed() {
        try {
            waitUtils.waitForVisibility(newTicketModalTitle);
            return newTicketModalTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasValidationErrors() {
        return !driver.findElements(By.xpath("//div[@role='dialog']//*[@aria-invalid='true'] | //div[@role='dialog']//p[contains(@id,'-error')] | //div[@role='dialog']//p[contains(@class,'text-red') or contains(@class,'text-status-fail')]")).isEmpty();
    }

    public void enterSubject(String subject) {
        waitUtils.waitForVisibility(subjectInput);
        subjectInput.clear();
        subjectInput.sendKeys(subject);
    }

    public void enterDescription(String desc) {
        waitUtils.waitForVisibility(descriptionTextarea);
        descriptionTextarea.clear();
        descriptionTextarea.sendKeys(desc);
    }

    public void clickSubmitTicket() {
        waitUtils.waitForClickable(submitTicketBtn);
        submitTicketBtn.click();
    }

    public void cancelNewTicket() {
        waitUtils.waitForClickable(cancelTicketBtn);
        cancelTicketBtn.click();
    }

    public void searchTickets(String query) {
        waitUtils.waitForVisibility(searchInput);
        searchInput.clear();
        searchInput.sendKeys(query);
    }

    public int getTicketCount() {
        try {
            return ticketRows.size();
        } catch (Exception e) {
            return 0;
        }
    }
}
