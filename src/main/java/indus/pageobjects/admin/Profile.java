package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

/**
 * Page object modeling Admin Profile (/admin/profile).
 * Features:
 * - Admin Personal Information display
 * - Change Password modal trigger & password form submission
 * - 2FA toggle button
 */
public class Profile extends AbstractComponent {

    public Profile(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//a[.//span[normalize-space()='Profile']] | //a[contains(@href,'/profile')]")
    private WebElement profileSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Profile')] | //h2[contains(.,'Profile')] | //h3[contains(.,'Personal Information') or contains(.,'Profile')] | //button[contains(.,'Change Password')]")
    private WebElement personalInformationHeading;

    @FindBy(xpath = "//button[contains(.,'Change Password')]")
    private WebElement changePasswordBtn;

    @FindBy(xpath = "//h2[normalize-space()='Change Password'] | //h3[normalize-space()='Change Password']")
    private WebElement changePasswordModalTitle;

    @FindBy(xpath = "//input[@name='current' or @placeholder='Enter current password']")
    private WebElement currentPasswordInput;

    @FindBy(xpath = "//input[@name='next' or @placeholder='Enter new password' or contains(@placeholder,'At least 6')] | //label[normalize-space()='New Password']/..//input")
    private WebElement newPasswordInput;

    @FindBy(xpath = "//input[@name='confirm' or @placeholder='Confirm new password' or contains(@placeholder,'Re-enter new password')] | //label[normalize-space()='Confirm New Password']/..//input")
    private WebElement confirmPasswordInput;

    @FindBy(xpath = "//button[@type='submit' and contains(.,'Update Password')]")
    private WebElement updatePasswordSubmitBtn;

    @FindBy(xpath = "//button[normalize-space()='Cancel']")
    private WebElement cancelModalBtn;

    public void goToProfile() {
        openSidebarSection("Profile", "/profile");
        try {
            waitUtils.waitForUrlContains("/profile");
        } catch (Exception ignored) {
        }
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        waitUtils.waitForVisibility(personalInformationHeading);
    }

    public boolean isPersonalInformationDisplayed() {
        try {
            waitUtils.waitForVisibility(personalInformationHeading);
            return personalInformationHeading.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSecuritySectionDisplayed() {
        try {
            By locator = By.xpath("//*[contains(text(),'Security') or contains(text(),'Password') or contains(text(),'Two-Factor') or contains(text(),'2FA')]");
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void openChangePasswordModal() {
        waitUtils.waitForClickable(changePasswordBtn);
        changePasswordBtn.click();
        waitUtils.waitForVisibility(changePasswordModalTitle);
    }

    public boolean isChangePasswordModalOpen() {
        try {
            waitUtils.waitForVisibility(changePasswordModalTitle);
            return changePasswordModalTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void enterPasswords(String currentPw, String newPw, String confirmPw) {
        waitUtils.waitForVisibility(currentPasswordInput);
        currentPasswordInput.clear();
        currentPasswordInput.sendKeys(currentPw);

        waitUtils.waitForVisibility(newPasswordInput);
        newPasswordInput.clear();
        newPasswordInput.sendKeys(newPw);

        waitUtils.waitForVisibility(confirmPasswordInput);
        confirmPasswordInput.clear();
        confirmPasswordInput.sendKeys(confirmPw);
    }

    public void clickUpdatePassword() {
        waitUtils.waitForClickable(updatePasswordSubmitBtn);
        updatePasswordSubmitBtn.click();
    }

    public void cancelChangePassword() {
        waitUtils.waitForClickable(cancelModalBtn);
        cancelModalBtn.click();
    }
}
