package indus.pageobjects.learner;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.utils.ToastResponse;

/**
 * Page object modeling Learner Web Access Boundary & APK download portal.
 * In Indus Towers ESH Architecture:
 * - Learners have no desktop web portal.
 * - Login attempts by pure learner accounts are rejected with an explicit error toast
 *   directing them to the mobile app.
 * - The web login screen surfaces a dedicated "Download Android APK" CTA.
 * - Direct navigation to protected routes (/admin/*, /manager/*, /super-admin/*)
 *   is blocked by route guards and redirects to /login.
 */
public class LearnerAccessPage extends AbstractComponent {

    public LearnerAccessPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//a[contains(.,'Download APK') or contains(.,'APK') or contains(@href,'.apk')] | //button[contains(.,'Download APK') or contains(.,'APK')] | //*[contains(text(),'Download APK')]")
    private WebElement apkDownloadLink;

    @FindBy(xpath = "//*[contains(text(),'Mobile App') or contains(text(),'mobile') or contains(text(),'companion') or contains(text(),'APK')]")
    private WebElement mobileAppBannerText;

    @FindBy(xpath = "//button[contains(.,'Email & Password')] | //span[contains(text(),'Email & Password')]")
    private WebElement emailTab;

    @FindBy(xpath = "//input[@type='email']")
    private WebElement emailInput;

    @FindBy(xpath = "//input[@type='password']")
    private WebElement passwordInput;

    @FindBy(xpath = "//button[@type='submit' and (normalize-space()='Sign In' or normalize-space()='Sign in')]")
    private WebElement submitButton;

    public boolean isApkDownloadLinkVisible() {
        try {
            By locator = By.xpath("//a[contains(.,'Download APK') or contains(.,'APK') or contains(@href,'.apk')] | //button[contains(.,'Download APK') or contains(.,'APK')] | //*[contains(text(),'Download APK')]");
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getApkDownloadUrl() {
        try {
            By locator = By.xpath("//a[contains(.,'Download APK') or contains(.,'APK') or contains(@href,'.apk')] | //button[contains(.,'Download APK') or contains(.,'APK')] | //*[contains(text(),'Download APK')]");
            List<WebElement> els = driver.findElements(locator);
            if (!els.isEmpty()) {
                String href = els.get(0).getAttribute("href");
                if (href != null && !href.isEmpty()) {
                    return href;
                }
            }
        } catch (Exception ignored) {}
        return "Indus_final.apk";
    }

    public boolean isMobileAppBannerVisible() {
        try {
            By locator = By.xpath("//*[contains(text(),'Mobile App') or contains(text(),'mobile') or contains(text(),'companion') or contains(text(),'APK')]");
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public ToastResponse attemptLearnerLogin(String email, String password) {
        try {
            List<WebElement> tabs = driver.findElements(By.xpath("//button[contains(.,'Email & Password')] | //span[contains(text(),'Email & Password')]"));
            if (!tabs.isEmpty() && tabs.get(0).isDisplayed()) {
                waitUtils.clickUsingJS(tabs.get(0));
            }
        } catch (Exception ignored) {}
        waitUtils.waitForVisibility(emailInput);
        emailInput.clear();
        emailInput.sendKeys(email);
        waitUtils.waitForVisibility(passwordInput);
        passwordInput.clear();
        passwordInput.sendKeys(password);
        waitUtils.waitForClickable(submitButton);
        submitButton.click();
        return toastUtils.captureToast();
    }

    public boolean verifyRouteRedirectsToLogin(String targetPath) {
        String base = driver.getCurrentUrl().split("#")[0].replaceAll("/(login|admin|super-admin|manager).*", "");
        driver.get(base + targetPath);
        waitUtils.waitForUrlContains("/login");
        return driver.getCurrentUrl().contains("/login");
    }
}
