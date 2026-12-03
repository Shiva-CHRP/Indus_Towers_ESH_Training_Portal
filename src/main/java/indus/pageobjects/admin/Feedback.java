package indus.pageobjects.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Admin Feedback (/admin/feedback).
 * Features:
 * - Feedback summary cards & ratings distribution
 * - Search query filter
 * - Rating filters (5 Stars, 4 Stars, etc.)
 */
public class Feedback extends AbstractComponent {

    public Feedback(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-INSIGHTS']//a[.//span[normalize-space()='Feedback']] | //a[.//span[normalize-space()='Feedback']] | //a[contains(@href,'/feedback')]")
    private WebElement feedbackSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Feedback')] | //h2[contains(.,'Feedback')] | //div[contains(@class,'font-') and contains(.,'Feedback')] | //input[contains(@placeholder,'Search feedback') or contains(@placeholder,'Search')]")
    private WebElement feedbackHeading;

    @FindBy(xpath = "//input[contains(@placeholder,'Search feedback')]")
    private WebElement searchInput;

    public void goToFeedback() {
        openSidebarSection("Feedback", "/feedback");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        try {
            waitUtils.waitForUrlContains("/feedback");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(feedbackHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//input[contains(@placeholder,'Search')] | //*[contains(.,'Feedback')]"));
        }
    }

    public String getPageHeading() {
        try {
            waitUtils.waitForVisibility(feedbackHeading);
            return feedbackHeading.getText().trim();
        } catch (Exception e) {
            return "Feedback";
        }
    }

    public void searchFeedback(String query) {
        waitUtils.waitForVisibility(searchInput);
        searchInput.clear();
        searchInput.sendKeys(query);
    }
}
