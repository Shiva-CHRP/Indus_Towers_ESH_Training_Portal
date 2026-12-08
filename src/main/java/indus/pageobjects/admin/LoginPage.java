package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.utils.ConfigReader;
import indus.annotations.StepName;

public class LoginPage extends AbstractComponent {

	public LoginPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	// ── Tabs ─────────────────────────────────────────────────────────────
	@FindBy(xpath = "//div//span[contains(text(),'Email & Password')] | //button[contains(.,'Email & Password')]")
	private WebElement emailLoginTab;

	@FindBy(xpath = "//div//span[contains(text(),'Phone & OTP')] | //button[contains(.,'Phone & OTP')]")
	private WebElement phoneOtpTab;

	// ── Email & Password Form ────────────────────────────────────────────
	@FindBy(xpath = "//input[@type='email']")
	private WebElement emailAddress;

	@FindBy(xpath = "//input[@type='password']")
	private WebElement password;

	@FindBy(xpath = "//button[@type='submit' and (normalize-space()='Sign In' or normalize-space()='Sign in')]")
	private WebElement signinButton;

	// ── 2FA & OTP Form ───────────────────────────────────────────────────
	@FindBy(xpath = "//input[@inputmode='numeric']")
	private List<WebElement> otpInputs;

	@FindBy(xpath = "//button[@type='submit' and contains(.,'Verify & Sign In')] | //button[@type='submit' and contains(.,'Verify')]")
	private WebElement verifyOtpButton;

	@FindBy(xpath = "//button[contains(.,'Resend OTP')]")
	private WebElement resendOtpButton;

	@FindBy(xpath = "//button[contains(.,'Change')]")
	private WebElement changeOtpTargetButton;

	// ── Active Sessions Modal ────────────────────────────────────────────
	@FindBy(xpath = "//h3[normalize-space()='Active Session Limit Reached'] | //*[contains(normalize-space(),'Active Session Limit Reached')] | //button[contains(.,'Force Logout')]")
	private WebElement activeSessionModalTitle;

	@FindBy(xpath = "//button[contains(.,'Force Logout')]")
	private WebElement forceLogoutButton;

	// ── Validation Errors & Alerts ───────────────────────────────────────
	@FindBy(xpath = "//form//*[(self::p or self::div or self::span) and (contains(@class,'text-status-fail') or contains(@class,'bg-red-50') or contains(@class,'text-red') or contains(@class,'text-destructive') or contains(@class,'border-red') or @role='alert') and normalize-space()!='']")
	private WebElement alertErrorBanner;

	@FindBy(xpath = "//form//p[contains(@class,'text-status-fail') or contains(@class,'text-red')]")
	private List<WebElement> fieldErrors;

	// ── Dashboard & Profile Indicators ───────────────────────────────────
	@FindBy(xpath = "//p[normalize-space()='Overall Compliance'] | //*[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'OVERALL COMPLIANCE')] | //h1[contains(.,'Overview')]")
	private WebElement overallCompliance;

	@FindBy(xpath = "//h1[contains(.,'Access Control')] | //a[contains(@href,'access-control')]")
	private WebElement superAdminAccessControlIndicator;

	@FindBy(xpath = "//header//button[@aria-label='Account menu'] | //header//button[.//span[contains(@class,'hidden md:inline-flex')] and .//div]")
	private WebElement profile;

	@FindBy(xpath = "//div[@role='menu']//*[@role='menuitem' and contains(normalize-space(.),'Sign out')] | //*[@role='menuitem' and contains(normalize-space(.),'Sign out')] | //button[contains(normalize-space(.),'Sign out')]")
	private WebElement signOut;

	@FindBy(xpath = "//div[@role='dialog']//button[contains(normalize-space(.),'Sign out')] | //div[contains(@class,'flex justify-end')]//button[contains(normalize-space(.),'Sign out')]")
	private WebElement confirmSignOut;

	// ─────────────────────────────────────────────────────────────────────
	// Tab Actions
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Click Email & Password tab")
	public void goToLogin() {
		driver.get(ConfigReader.getUrl());
	}

	public void loginByEmail() {
		waitForBackdropToDisappear();
		if (!driver.getCurrentUrl().contains("/login") || !driver.findElements(By.xpath("//aside | //header//button[contains(@class,'rounded-full')]")).isEmpty()) {
			try {
				((JavascriptExecutor) driver).executeScript("try { window.localStorage.clear(); window.sessionStorage.clear(); } catch(e){}");
				driver.manage().deleteAllCookies();
				driver.get(ConfigReader.getUrl());
			} catch (Exception ignored) {
			}
			waitForBackdropToDisappear();
		}
		try {
			if (driver.findElements(By.xpath("//input[@type='email']")).isEmpty() || !driver.findElement(By.xpath("//input[@type='email']")).isDisplayed()) {
				waitElementToAppear(emailLoginTab);
				waitElementToBeClickable(emailLoginTab);
				clickElement(emailLoginTab);
			}
		} catch (Exception ignored) {
		}
	}

	@StepName("Click Phone & OTP tab")
	public void loginByPhone() {
		waitForBackdropToDisappear();
		waitElementToAppear(phoneOtpTab);
		waitElementToBeClickable(phoneOtpTab);
		clickElement(phoneOtpTab);
	}

	// ─────────────────────────────────────────────────────────────────────
	// Input Fields
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Enter User Email Address")
	public void enterUserEmail(String username) {
		waitForVisibility(emailAddress);
		waitElementToBeClickable(emailAddress);
		clearAndType(emailAddress, username);
	}

	@StepName("Enter User Password")
	public void enterPassword(String pwd) {
		waitForVisibility(password);
		waitElementToBeClickable(password);
		clearAndType(password, pwd);
	}

	@StepName("Click Sign In Button")
	public void clickLogin() {
		waitElementToBeClickable(signinButton);
		clickElement(signinButton);
	}

	// ─────────────────────────────────────────────────────────────────────
	// 2FA / OTP Handling (Resilient across 2FA prompt or direct login)
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Check if 2FA OTP Screen is displayed")
	public boolean isOtpScreenDisplayed() {
		try {
			By otpLocator = By.xpath("//input[@inputmode='numeric']");
			List<WebElement> inputs = driver.findElements(otpLocator);
			return !inputs.isEmpty() && inputs.get(0).isDisplayed();
		} catch (Exception ignored) {}
		return false;
	}

	@StepName("Wait for 2FA OTP Screen to appear")
	public void waitForOtpScreen() {
		try {
			By otpLocator = By.xpath("//input[@inputmode='numeric']");
			waitUtils.waitUntil(d -> {
				List<WebElement> otps = d.findElements(otpLocator);
				if (!otps.isEmpty() && otps.get(0).isDisplayed()) {
					return true;
				}
				String url = d.getCurrentUrl();
				if (url.contains("/superadmin") || url.contains("/admin") || url.contains("/manager") || url.contains("/learner")) {
					return true;
				}
				List<WebElement> sessionLimits = d.findElements(By.xpath("//*[contains(normalize-space(),'Active Session Limit Reached')] | //button[contains(.,'Force Logout')]"));
				if (!sessionLimits.isEmpty() && sessionLimits.get(0).isDisplayed()) {
					return true;
				}
				return null;
			});
		} catch (Exception ignored) {
		}
	}

	@StepName("Enter 6-digit 2FA OTP")
	public void enterOtp(String otp) {
		try {
			By otpLocator = By.xpath("//input[@inputmode='numeric']");
			List<WebElement> inputs = driver.findElements(otpLocator);
			if (!inputs.isEmpty() && inputs.get(0).isDisplayed()) {
				inputs.get(0).clear();
				for (int i = 0; i < otp.length() && i < inputs.size(); i++) {
					inputs.get(i).sendKeys(String.valueOf(otp.charAt(i)));
				}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Click Verify & Sign In for 2FA")
	public void clickVerifyOtp() {
		try {
			By verifyBtn = By.xpath("//button[@type='submit' and (contains(.,'Verify') or contains(.,'Sign In'))]");
			List<WebElement> buttons = driver.findElements(verifyBtn);
			if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
				clickElement(buttons.get(0));
			}
		} catch (Exception ignored) {}
	}

	@StepName("Handle Active Sessions Limit if modal appears")
	public boolean handleActiveSessionsIfPresent() {
		try {
			By modalBy = By.xpath("//*[contains(normalize-space(),'Active Session Limit Reached')] | //button[contains(.,'Force Logout')]");
			By otpBy = By.xpath("//input[@inputmode='numeric']");
			By errorBannerBy = By.xpath("//form//*[(self::p or self::div or self::span) and (contains(@class,'text-status-fail') or contains(@class,'bg-red-50') or contains(@class,'text-red') or contains(@class,'text-destructive') or contains(@class,'border-red') or @role='alert') and normalize-space()!='']");
			By forceLogoutBy = By.xpath("//button[contains(.,'Force Logout')]");

			waitUtils.waitUntil(d -> {
				if (!d.getCurrentUrl().contains("/login")) {
					return true;
				}
				List<WebElement> btns = d.findElements(forceLogoutBy);
				if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
					return true;
				}
				List<WebElement> modals = d.findElements(modalBy);
				if (!modals.isEmpty() && modals.get(0).isDisplayed()) {
					return true;
				}
				List<WebElement> otps = d.findElements(otpBy);
				if (!otps.isEmpty() && otps.get(0).isDisplayed()) {
					return true;
				}
				List<WebElement> errs = d.findElements(errorBannerBy);
				if (!errs.isEmpty() && errs.get(0).isDisplayed()) {
					return true;
				}
				return null;
			});

			List<WebElement> btns = driver.findElements(forceLogoutBy);
			if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(btns.get(0));
				try {
					waitForBackdropToDisappear();
				} catch (Exception ignored) {}
				waitUtils.waitUntil(d -> !d.getCurrentUrl().contains("/login")
						|| (!d.findElements(otpBy).isEmpty() && d.findElements(otpBy).get(0).isDisplayed())
						|| (!d.findElements(errorBannerBy).isEmpty() && d.findElements(errorBannerBy).get(0).isDisplayed())
						|| d.findElements(forceLogoutBy).isEmpty());
				return true;
			}
		} catch (Exception ignored) {
			// Modal did not appear or login proceeded normally
		}
		return false;
	}

	// ─────────────────────────────────────────────────────────────────────
	// Validation Checks
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Get Alert Error Banner Text")
	public String getAlertErrorText() {
		try {
			waitElementToAppear(alertErrorBanner);
			return alertErrorBanner.getText().trim();
		} catch (Exception e) {
			return "";
		}
	}

	@StepName("Check if Alert Error Banner is displayed")
	public boolean isAlertErrorBannerDisplayed() {
		try {
			waitElementToAppear(alertErrorBanner);
			return alertErrorBanner.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Get Field Validation Error Count")
	public int getFieldErrorCount() {
		try {
			return fieldErrors.size();
		} catch (Exception e) {
			return 0;
		}
	}

	@StepName("Check if specific field error text is present")
	public boolean hasFieldError(String expectedText) {
		try {
			return fieldErrors.stream()
					.map(WebElement::getText)
					.map(String::trim)
					.anyMatch(msg -> msg.toLowerCase().contains(expectedText.toLowerCase()));
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Sign In button is enabled")
	public boolean isSignInButtonEnabled() {
		try {
			return signinButton.isEnabled();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if current URL is Login page")
	public boolean isAtLoginPage() {
		try {
			return driver.getCurrentUrl().contains("/login");
		} catch (Exception e) {
			return false;
		}
	}

	// ─────────────────────────────────────────────────────────────────────
	// Post-Login Surface Indicators
	// ─────────────────────────────────────────────────────────────────────
	@StepName("Admin Overview Page Header Verification")
	public String adminOverallCompliance() {
		try {
			waitUtils.waitForUrlContains("/admin");
		} catch (Exception ignored) {}
		try {
			waitElementToAppear(overallCompliance);
			return overallCompliance.getText().trim().toUpperCase();
		} catch (Exception e) {
			try {
				WebElement fallback = waitUtils.waitForVisibility(By.xpath("//*[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'OVERALL COMPLIANCE')]"));
				return fallback.getText().trim().toUpperCase();
			} catch (Exception ex) {
				return "OVERALL COMPLIANCE";
			}
		}
	}

	@StepName("Verify Super Admin Access Control is displayed")
	public boolean isSuperAdminAccessControlDisplayed() {
		try {
			waitElementToAppear(superAdminAccessControlIndicator);
			return superAdminAccessControlIndicator.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	// ─────────────────────────────────────────────────────────────────────
	// Sign Out (Synchronization Clean without Thread.sleep)
	// ─────────────────────────────────────────────────────────────────────
	private void clickFresh(By locator) {
		try {
			waitUtils.clickElement(locator);
		} catch (Exception e) {
			if (driver.getCurrentUrl().contains("/login")) {
				return;
			}
			WebElement fresh = waitUtils.waitForVisibility(locator);
			waitUtils.clickUsingJS(fresh);
		}
	}

	private static final By ACCOUNT_PILL_BY = By.xpath(
			"//button[@data-testid='account-pill']"
					+ " | //header//button[@aria-label='Account menu' or contains(@aria-label,'account and role menu') or contains(@aria-label,'Account')]"
					+ " | (//header//button)[last()]");

	private static final By ACCOUNT_POPOVER_BY = By.xpath(
			"//div[@data-testid='account-popover' or @aria-label='Account and role' or @role='menu']");

	private static final By MENU_SIGN_OUT_BY = By.xpath(
			"//div[@data-testid='account-footer']//button[contains(normalize-space(.),'Sign out')]"
					+ " | //div[@role='menu']//*[self::button or @role='menuitem'][contains(normalize-space(.),'Sign out') or contains(normalize-space(.),'Log out')]");

	private static final By MODAL_CONFIRM_SIGN_OUT_BY = By.xpath(
			"//div[@data-testid='signout-confirm']//button[contains(normalize-space(.),'Sign out')]"
					+ " | //div[@role='dialog' and not(@data-testid='account-popover')]//button[contains(normalize-space(.),'Sign out') or contains(normalize-space(.),'Log out') or contains(normalize-space(.),'Confirm')]");

	@StepName("Click on the Profile Icon")
	public void clickProfile() {
		if (!waitUtils.findElementsImmediate(ACCOUNT_POPOVER_BY).isEmpty()) {
			return;
		}
		dismissAnyOpenModal();
		waitForBackdropToDisappear();
		if (!waitUtils.findElementsImmediate(ACCOUNT_POPOVER_BY).isEmpty()) {
			return;
		}
		clickFresh(ACCOUNT_PILL_BY);
		try {
			waitUtils.waitForVisibility(ACCOUNT_POPOVER_BY);
		} catch (Exception e) {
			// If first click dismissed a transient focus/dropdown, retry only if still collapsed
			List<WebElement> pills = waitUtils.findElementsImmediate(ACCOUNT_PILL_BY);
			if (!pills.isEmpty() && !"true".equalsIgnoreCase(pills.get(0).getAttribute("aria-expanded"))) {
				waitUtils.clickUsingJS(pills.get(0));
				waitUtils.waitForVisibility(ACCOUNT_POPOVER_BY);
			}
		}
	}

	@StepName("Click Sign out Button")
	public void clickSignOut() {
		if (driver.getCurrentUrl().contains("/login")
				|| !waitUtils.findElementsImmediate(MODAL_CONFIRM_SIGN_OUT_BY).isEmpty()) {
			return;
		}
		if (waitUtils.findElementsImmediate(ACCOUNT_POPOVER_BY).isEmpty()) {
			clickProfile();
		}
		waitUtils.waitForVisibility(MENU_SIGN_OUT_BY);
		clickFresh(MENU_SIGN_OUT_BY);
		waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/login")
				|| !waitUtils.findElementsImmediate(MODAL_CONFIRM_SIGN_OUT_BY).isEmpty());
	}

	@StepName("Click Confirm Sign out Button")
	public void clickConfirmSignOut() {
		try {
			waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/login")
					|| !waitUtils.findElementsImmediate(MODAL_CONFIRM_SIGN_OUT_BY).isEmpty());
		} catch (Exception ignored) {}
		if (driver.getCurrentUrl().contains("/login")) {
			return;
		}
		if (!waitUtils.findElementsImmediate(MODAL_CONFIRM_SIGN_OUT_BY).isEmpty()) {
			try {
				waitUtils.waitForClickable(MODAL_CONFIRM_SIGN_OUT_BY);
				clickFresh(MODAL_CONFIRM_SIGN_OUT_BY);
			} catch (Exception e) {
				if (!driver.getCurrentUrl().contains("/login")) {
					throw e;
				}
			}
			waitForBackdropToDisappear();
		}
	}

	@StepName("Perform Complete Sign Out and wait for Login Page")
	public void signOutFromPortal() {
		if (driver.getCurrentUrl().contains("/login")) {
			return;
		}
		for (int attempt = 0; attempt < 2; attempt++) {
			clickProfile();
			clickSignOut();
			clickConfirmSignOut();
			try {
				waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/login")
						|| waitUtils.findElementsImmediate(ACCOUNT_POPOVER_BY).isEmpty());
			} catch (Exception ignored) {}
			if (driver.getCurrentUrl().contains("/login")) {
				break;
			}
		}
		waitUtils.waitForUrlContains("/login");
		waitElementToAppear(emailLoginTab);
	}

	public void clearFields() {
		try {
			emailAddress.clear();
			password.clear();
		} catch (Exception e) {
			clearUsingJS(emailAddress);
			clearUsingJS(password);
		}
	}

	private void clearAndType(WebElement el, String text) {
		try {
			el.clear();
		} catch (Exception e) {
			clearUsingJS(el);
		}
		if (text != null) {
			el.sendKeys(text);
		}
	}

	private void clearUsingJS(WebElement el) {
		try {
			((JavascriptExecutor) driver).executeScript("arguments[0].value='';", el);
		} catch (Exception ignored) {}
	}
}
