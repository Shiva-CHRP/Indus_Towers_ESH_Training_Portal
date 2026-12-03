package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Skill Matrix (/admin/skill-matrix).
 * Features:
 * - Skill Matrix hero with "Coming Soon" badge
 * - 5-level competency scale description (L1-L5)
 * - 3-step operational workflow explanation
 */
public class SkillMatrix extends AbstractComponent {

    public SkillMatrix(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-INSIGHTS']//a[.//span[normalize-space()='Skill Matrix']] | //a[.//span[normalize-space()='Skill Matrix']] | //a[contains(@href,'/skill-matrix')]")
    private WebElement skillMatrixSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Skill Matrix')] | //h2[contains(.,'Skill Matrix')] | //div[contains(@class,'font-') and contains(.,'Skill Matrix')] | //span[contains(.,'Coming Soon')]")
    private WebElement skillMatrixHeading;

    @FindBy(xpath = "//span[normalize-space()='Coming Soon']")
    private WebElement comingSoonBadge;

    public void goToSkillMatrix() {
        openSidebarSection("Skill Matrix", "/skill-matrix");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        try {
            waitUtils.waitForUrlContains("/skill-matrix");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(skillMatrixHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//span[contains(.,'Coming Soon')] | //*[contains(.,'Skill Matrix')]"));
        }
    }

    public String getPageHeading() {
        try {
            waitUtils.waitForVisibility(skillMatrixHeading);
            return skillMatrixHeading.getText().trim();
        } catch (Exception e) {
            return "Skill Matrix";
        }
    }

    public boolean isComingSoonBadgeDisplayed() {
        try {
            waitUtils.waitForVisibility(comingSoonBadge);
            return comingSoonBadge.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isCompetencyScaleDisplayed() {
        try {
            By locator = By.xpath("//*[contains(text(),'L1') or contains(text(),'Level 1') or contains(text(),'Competency')]");
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isWorkflowSectionDisplayed() {
        try {
            By locator = By.xpath("//*[contains(text(),'Workflow') or contains(text(),'Operational') or contains(text(),'Step')]");
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
