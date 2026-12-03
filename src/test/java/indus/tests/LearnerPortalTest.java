package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.LearnerData;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * Learner Web Portal Restrictions & Companion App Download Validation Suite.
 */
@Listeners(Listener.class)
public class LearnerPortalTest extends BaseTest {

	private static final LearnerData LEARNER_DATA = TestDataUtil.getSingleLearnerData();

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Learner Access Control", description = "Verify Companion Mobile App banner and valid APK download link are accessible on login page")
	public void learner_Mobile_Companion_App_Banner_Validation() {
		learnerAccessManagement.verifyCompanionMobileAppBannerAndApkLink(LEARNER_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 2, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "Learner Access Control", description = "Verify Learner credentials are rejected cleanly when attempting web portal login")
	public void learner_Web_Portal_Access_Rejection() {
		learnerAccessManagement.verifyLearnerWebLoginBlocked(LEARNER_DATA, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "Learner Access Control", description = "Verify direct URL navigation to restricted Admin, Manager, and SuperAdmin routes redirects unauthenticated users back to /login")
	public void learner_Route_Guard_Direct_URL_Interception() {
		learnerAccessManagement.verifyProtectedRoutesRedirectToLogin(LEARNER_DATA.getRestrictedRoutes(), softAssert);
		softAssert.assertAll();
	}
}
