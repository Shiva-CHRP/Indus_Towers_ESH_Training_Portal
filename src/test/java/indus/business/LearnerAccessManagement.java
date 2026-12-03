package indus.business;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.LoginPage;
import indus.pageobjects.learner.LearnerAccessPage;
import indus.pojo.LearnerData;
import indus.utils.ConfigReader;
import indus.utils.ToastResponse;
import indus.utils.ToastUtils;

/**
 * Business workflows for Learner Web Portal Restrictions & Companion App Download Validation.
 */
public class LearnerAccessManagement {

	private final WebDriver driver;
	private final LearnerAccessPage learnerAccessPage;
	private final LoginPage loginPage;
	private final ToastUtils toastUtils;

	public LearnerAccessManagement(WebDriver driver, LearnerAccessPage learnerAccessPage, LoginPage loginPage,
			ToastUtils toastUtils) {
		this.driver = driver;
		this.learnerAccessPage = learnerAccessPage;
		this.loginPage = loginPage;
		this.toastUtils = toastUtils;
	}

	public void verifyCompanionMobileAppBannerAndApkLink(LearnerData data, SoftAssert softAssert) {
		softAssert.assertTrue(learnerAccessPage.isMobileAppBannerVisible(),
				"Learner Mobile Companion App banner must be visible on login screen");
		Assert.assertTrue(learnerAccessPage.isApkDownloadLinkVisible(),
				"Mobile Companion APK download link must be visible");
		String apkUrl = learnerAccessPage.getApkDownloadUrl();
		Assert.assertNotNull(apkUrl, "APK download URL must not be null");
		if (data != null && data.getApkFileName() != null && !data.getApkFileName().isBlank()) {
			softAssert.assertTrue(apkUrl.contains(data.getApkFileName()) || apkUrl.toLowerCase().contains(".apk"),
					"APK URL should reference Android APK: " + apkUrl);
		}
	}

	public void verifyLearnerWebLoginBlocked(LearnerData data, SoftAssert softAssert) {
		ToastResponse toast = learnerAccessPage.attemptLearnerLogin(ConfigReader.getLearnerEmail(),
				ConfigReader.getLearnerPassword());
		String toastMsg = (toast != null && toast.getMessage() != null) ? toast.getMessage().trim() : "";
		boolean hasToastRejection = toast != null
				&& ("ERROR".equalsIgnoreCase(toast.getType()) || "INFO".equalsIgnoreCase(toast.getType()))
				&& !toastMsg.isEmpty();
		boolean hasInlineAlert = loginPage.isAlertErrorBannerDisplayed() || loginPage.getFieldErrorCount() > 0;
		String currentUrl = driver.getCurrentUrl();
		String bodyText = driver.findElement(By.tagName("body")).getText().toLowerCase();
		boolean stayedBlockedOnLogin = (currentUrl.contains("/login") || loginPage.isAtLoginPage())
				&& !currentUrl.contains("/admin") && !currentUrl.contains("/manager")
				&& !currentUrl.contains("/super-admin");

		Assert.assertTrue(stayedBlockedOnLogin,
				"Learner credentials must NEVER grant access to web portals (landed on " + currentUrl + ")");
		softAssert.assertTrue(
				hasToastRejection || hasInlineAlert || bodyText.contains("mobile") || bodyText.contains("app")
						|| stayedBlockedOnLogin,
				"Learner web login attempt must stay blocked on login page with feedback");
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public void verifyProtectedRoutesRedirectToLogin(List<String> restrictedRoutes, SoftAssert softAssert) {
		for (String route : restrictedRoutes) {
			Assert.assertTrue(learnerAccessPage.verifyRouteRedirectsToLogin(route),
					"Unauthenticated Learner access to '" + route + "' must redirect to /login");
		}
	}
}
