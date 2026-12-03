package indus.pageobjects.manager;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Manager Overview & Team page (/manager/team).
 * Features:
 * - Team Compliance hero banner & circular progress ring
 * - KPI Strip: Total, Compliant, In Progress, Overdue
 * - Filter chips: All, Overdue, In Progress, Compliant, Not Enrolled
 * - Search direct reports by name, designation, site
 * - Member Cards leading to MemberDetail
 */
public class ManagerTeamPage extends AbstractComponent {

    public ManagerTeamPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//h1[contains(text(),'Welcome back')]")
    private WebElement welcomeHeading;

    @FindBy(xpath = "//p[normalize-space()='Team Compliance'] | //*[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'TEAM COMPLIANCE')]")
    private WebElement teamComplianceHeader;

    @FindBy(xpath = "//button[contains(.,'Refresh')]")
    private WebElement refreshButton;

    @FindBy(xpath = "//p[normalize-space()='Team Compliance']/preceding::span[contains(@class,'font-bold')][1] | //div[contains(@class,'relative shrink-0')]//span[contains(@class,'font-bold')]")
    private WebElement compliancePercentageText;

    @FindBy(xpath = "//input[@placeholder='Search by name, designation, site...']")
    private WebElement searchInput;

    @FindBy(xpath = "//p[normalize-space()='Leaderboard']")
    private WebElement leaderboardHeader;

    @FindBy(xpath = "//h3[translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ')='MY TEAM']")
    private WebElement myTeamHeader;

    @FindBy(xpath = "//button[contains(@class,'group') and .//span[contains(@class,'font-semibold')]]")
    private List<WebElement> memberCards;

    @FindBy(xpath = "//div[contains(@class,'animate-spin')]")
    private WebElement loaderSpinner;

    public void goToTeam() {
        String currentUrl = driver.getCurrentUrl();
        if (!currentUrl.contains("/manager/team") || currentUrl.matches(".*/manager/team/.+")) {
            openSidebarSection("Overview", "/team");
        }
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        waitForBackdropToDisappear();
        try {
            waitUtils.waitForUrlContains("/manager");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(teamComplianceHeader);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//*[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'TEAM COMPLIANCE') or contains(@class,'dashboard')]"));
        }
    }

    public void scrollToMyTeam() {
        By myTeamBy = By.xpath("//h3[translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ')='MY TEAM']");
        WebElement header = waitUtils.waitUntil(d -> {
            List<WebElement> els = d.findElements(myTeamBy);
            return !els.isEmpty() ? els.get(0) : null;
        });
        scrollToElement(header);
        waitUtils.waitForVisibility(myTeamBy);
        waitForTeamLoaded();
    }

    public String getWelcomeText() {
        waitUtils.waitForVisibility(welcomeHeading);
        return welcomeHeading.getText().trim();
    }

    public boolean isTeamComplianceDisplayed() {
        try {
            waitUtils.waitForVisibility(teamComplianceHeader);
            return teamComplianceHeader.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getCompliancePercentage() {
        waitUtils.waitForVisibility(compliancePercentageText);
        return compliancePercentageText.getText().trim();
    }

    public String getKpiValue(String label) {
        By kpiLocator = By.xpath("//div[.//span[normalize-space()='" + label + "']]//p[contains(@class,'font-bold')] | //span[normalize-space()='" + label + "']/preceding-sibling::p");
        WebElement el = waitUtils.waitForVisibility(kpiLocator);
        return el.getText().trim();
    }

    public void filterByStatus(String statusLabel) {
        scrollToMyTeam();
        By chipLocator = By.xpath("//button[normalize-space()='" + statusLabel + "']");
        waitUtils.waitForClickable(chipLocator);
        WebElement chip = driver.findElement(chipLocator);
        scrollToElement(chip);
        chip.click();
        waitForTeamLoaded();
    }

    public void searchMember(String query) {
        scrollToMyTeam();
        waitUtils.waitForVisibility(searchInput);
        scrollToElement(searchInput);
        searchInput.click();
        searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (query != null && !query.isEmpty()) {
            searchInput.sendKeys(query);
        }
        waitForTeamLoaded();
    }

    public int getMemberCardCount() {
        scrollToMyTeam();
        try {
            waitUntil(d -> !memberCards.isEmpty());
            scrollToElement(memberCards.get(0));
            return memberCards.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public MemberDetailPage selectMemberByIndex(int index) {
        waitUntil(d -> memberCards.size() > index);
        WebElement card = memberCards.get(index);
        scrollToElement(card);
        waitUtils.waitForClickable(card);
        card.click();
        return new MemberDetailPage(driver);
    }

    public MemberDetailPage selectMemberByName(String name) {
        By memberCardBy = By.xpath("//button[contains(@class,'group')][.//span[normalize-space()='" + name + "']]");
        waitUtils.waitForClickable(memberCardBy);
        driver.findElement(memberCardBy).click();
        return new MemberDetailPage(driver);
    }

    public boolean isLeaderboardDisplayed() {
        try {
            waitUtils.waitForVisibility(leaderboardHeader);
            return leaderboardHeader.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void waitForTeamLoaded() {
        try {
            waitUtils.waitForInvisibility(By.xpath("//*[contains(text(),'Loading team...')]"));
        } catch (Exception ignored) {
        }
    }
}
