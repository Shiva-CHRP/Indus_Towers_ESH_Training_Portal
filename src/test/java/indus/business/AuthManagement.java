package indus.business;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.LoginPage;
import indus.pageobjects.admin.Overview;
import indus.pageobjects.manager.ManagerTeamPage;
import indus.pageobjects.superadmin.AccessControlPage;
import indus.utils.ConfigReader;
import indus.utils.ToastUtils;

/**
 * Shared authentication, session handling, negative login validation, and sign-out business flows
 * across Admin, SuperAdmin, Manager, and Security test classes.
 */
public class AuthManagement {

	private final WebDriver driver;
	private final LoginPage loginPage;
	private final Overview overview;
	private final AccessControlPage accessControlPage;
	private final ManagerTeamPage managerTeamPage;
	private final ToastUtils toastUtils;

	public AuthManagement(WebDriver driver, LoginPage loginPage, Overview overview,
			AccessControlPage accessControlPage, ManagerTeamPage managerTeamPage, ToastUtils toastUtils) {
		this.driver = driver;
		this.loginPage = loginPage;
		this.overview = overview;
		this.accessControlPage = accessControlPage;
		this.managerTeamPage = managerTeamPage;
		this.toastUtils = toastUtils;
	}

	/** Logs in as Admin unless already authenticated on /admin with shell visible. */
	public void loginAsAdmin() {
		if (driver.getCurrentUrl().contains("/admin")
				&& !driver.findElements(By.xpath("//aside | //header")).isEmpty()) {
			overview.waitForPageLoaded();
			Assert.assertTrue(driver.getCurrentUrl().contains("/admin"),
					"Admin must land on Admin dashboard");
			return;
		}
		submitEmailCredentials(ConfigReader.getAdminEmail(), ConfigReader.getAdminPassword());
		loginPage.handleActiveSessionsIfPresent();
		overview.waitForPageLoaded();
		ToastAssertions.dismissQuietly(toastUtils);
		Assert.assertTrue(driver.getCurrentUrl().contains("/admin"),
				"Admin must log in and land on /admin dashboard");
	}

	/** Logs in as SuperAdmin using configured credentials and static 2FA OTP. */
	public void loginAsSuperAdminWith2FA() {
		submitEmailCredentials(ConfigReader.getSuperAdminEmail(), ConfigReader.getSuperAdminPassword());
		if (loginPage.isOtpScreenDisplayed()) {
			loginPage.waitForOtpScreen();
			loginPage.enterOtp(ConfigReader.getStaticOtp());
			loginPage.clickVerifyOtp();
		}
		loginPage.handleActiveSessionsIfPresent();
		ToastAssertions.dismissQuietly(toastUtils);
		Assert.assertTrue(driver.getCurrentUrl().contains("/super-admin")
				|| loginPage.isSuperAdminAccessControlDisplayed(),
				"SuperAdmin must land on /super-admin portal after 2FA");
	}

	/** Logs in as Reporting Manager and waits for My Team dashboard. */
	public void loginAsManager() {
		submitEmailCredentials(ConfigReader.getManagerEmail(), ConfigReader.getManagerPassword());
		loginPage.handleActiveSessionsIfPresent();
		managerTeamPage.waitForPageLoaded();
		ToastAssertions.dismissQuietly(toastUtils);
		Assert.assertTrue(driver.getCurrentUrl().contains("/manager"),
				"Manager must land on /manager dashboard");
	}

	/** Attempts login with invalid credentials and verifies inline alert or error toast and staying on login page. */
	public void verifyInvalidCredentialsRejected(String email, String password, SoftAssert softAssert) {
		submitEmailCredentials(email, password);
		if (loginPage.isAlertErrorBannerDisplayed()) {
			String bannerText = loginPage.getAlertErrorText();
			softAssert.assertTrue(
					ToastAssertions.containsAnyIgnoreCase(bannerText,
							"invalid", "incorrect", "failed", "unauthorized", "credentials", "error", "not found"),
					"Unexpected invalid login alert text: " + bannerText);
		} else {
			ToastAssertions.assertErrorOrKeyword(toastUtils, softAssert, "Invalid login toast",
					"invalid", "incorrect", "failed", "unauthorized", "credentials", "error", "not found");
		}
		softAssert.assertTrue(loginPage.isAtLoginPage() || driver.getCurrentUrl().contains("/login"),
				"User must remain on login page after invalid credentials");
	}

	/** Verifies email-format / empty-field validation and disabled sign-in guard. */
	public void verifyEmptyOrMalformedLoginValidation(SoftAssert softAssert) {
		loginPage.loginByEmail();
		loginPage.clearFields();
		boolean disabled = !loginPage.isSignInButtonEnabled();
		if (!disabled) {
			loginPage.clickLogin();
		}
		softAssert.assertTrue(disabled || loginPage.getFieldErrorCount() > 0 || loginPage.isAlertErrorBannerDisplayed(),
				"Sign in button must be disabled or display validation errors when credentials are blank");
	}

	/** Submits specific invalid/malformed/short credentials and verifies client or toast rejection. */
	public void verifyFieldLevelRejection(String email, String password, SoftAssert softAssert) {
		loginPage.loginByEmail();
		loginPage.clearFields();
		loginPage.enterUserEmail(email);
		loginPage.enterPassword(password);
		boolean disabled = !loginPage.isSignInButtonEnabled();
		if (!disabled) {
			loginPage.clickLogin();
		}
		boolean hasFieldErr = loginPage.getFieldErrorCount() > 0 || loginPage.isAlertErrorBannerDisplayed();
		if (!disabled && !hasFieldErr) {
			ToastAssertions.assertErrorOrKeyword(toastUtils, softAssert, "Validation error",
					"invalid", "format", "password", "short", "error", "email", "required");
		} else {
			softAssert.assertTrue(disabled || hasFieldErr,
					"Validation error or disabled submit expected for email=" + email);
		}
	}

	/** Verifies invalid OTP fails gracefully on SuperAdmin 2FA step. */
	public void verifyInvalidSuperAdminOtpRejected(String badOtp, SoftAssert softAssert) {
		submitEmailCredentials(ConfigReader.getSuperAdminEmail(), ConfigReader.getSuperAdminPassword());
		Assert.assertTrue(loginPage.isOtpScreenDisplayed(), "SuperAdmin login must trigger 2FA OTP prompt");
		loginPage.waitForOtpScreen();
		loginPage.enterOtp(badOtp);
		loginPage.clickVerifyOtp();
		ToastAssertions.assertErrorOrKeyword(toastUtils, softAssert, "Invalid SuperAdmin OTP",
				"invalid", "incorrect", "otp", "expired", "failed", "error");
		softAssert.assertFalse(driver.getCurrentUrl().contains("/super-admin"),
				"Invalid OTP must not grant access to /super-admin");
		loginPage.goToLogin();
	}

	/** Cleanly signs out of the portal if currently logged in. */
	public void signOut() {
		loginPage.signOutFromPortal();
	}

	/** Verifies direct navigation to /super-admin routes is blocked for standard Admin users. */
	public void verifyRoutesBlockedForCurrentSession(List<String> restrictedPaths, String deniedKeyword,
			String unexpectedUrlSegment, SoftAssert softAssert) {
		String currentUrl = driver.getCurrentUrl();
		String baseOrigin = currentUrl.replaceAll("(https?://[^/]+).*", "$1");

		for (String path : restrictedPaths) {
			driver.navigate().to(baseOrigin + path);
			String afterUrl = driver.getCurrentUrl();
			String bodyText = driver.findElement(By.tagName("body")).getText().toLowerCase();
			boolean redirectedAway = !afterUrl.contains(unexpectedUrlSegment);
			boolean showsDeniedUi = bodyText.contains(deniedKeyword.toLowerCase())
					|| bodyText.contains("go to dashboard") || bodyText.contains("unauthorized")
					|| bodyText.contains("access denied");
			softAssert.assertTrue(redirectedAway || showsDeniedUi,
					"Restricted route '" + path + "' was unexpectedly accessible at " + afterUrl);
		}
	}

	private void submitEmailCredentials(String email, String password) {
		loginPage.loginByEmail();
		loginPage.clearFields();
		loginPage.enterUserEmail(email);
		loginPage.enterPassword(password);
		loginPage.clickLogin();
	}

	public AccessControlPage getAccessControlPage() {
		return accessControlPage;
	}
}
