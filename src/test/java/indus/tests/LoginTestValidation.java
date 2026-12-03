package indus.tests;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.testcomponents.BaseTest;
import indus.utils.TestDataUtil;

/**
 * Authentication & Login Validation Suite (Valid Admin, Valid SuperAdmin 2FA, and Negative Flows).
 */
@Listeners(Listener.class)
public class LoginTestValidation extends BaseTest {

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify valid Admin email login, active session guard, landing on dashboard, and clean sign-out")
	public void verify_Login_With_Valid_Email() {
		authManagement.loginAsAdmin();
		authManagement.signOut();
	}

	@Test(priority = 2, groups = {"Regression"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify sign-in is prevented and validation displays when email and password fields are empty")
	public void verify_Login_With_Empty_Credentials() {
		authManagement.verifyEmptyOrMalformedLoginValidation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify email format validation rejects malformed email addresses")
	public void verify_Login_With_Invalid_Email_Format() {
		authManagement.verifyFieldLevelRejection(
				TestDataUtil.getData("loginValidation.invalidEmailFormat.useremail"),
				TestDataUtil.getData("loginValidation.invalidEmailFormat.password"),
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Regression"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify short password validation prevents submission or shows length error")
	public void verify_Login_With_Short_Password() {
		authManagement.verifyFieldLevelRejection(
				TestDataUtil.getData("loginValidation.passwordLength.useremail"),
				TestDataUtil.getData("loginValidation.passwordLength.password"),
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 5, groups = {"Sanity", "Regression"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify unregistered credentials trigger error notification and stay on login page")
	public void verify_Login_With_Unregistered_Credentials() {
		authManagement.verifyInvalidCredentialsRejected(
				TestDataUtil.getData("loginValidation.invalidCredentials.useremail"),
				TestDataUtil.getData("loginValidation.invalidCredentials.password"),
				softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 6, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify SuperAdmin email login with valid 2FA OTP verification and clean sign-out")
	public void verify_SuperAdmin_Login_With_2FA() {
		authManagement.loginAsSuperAdminWith2FA();
		authManagement.signOut();
	}

	@Test(priority = 7, groups = {"Regression"})
	@TestInfo(author = "Shiva", module = "Authentication", description = "Verify SuperAdmin login rejects invalid OTP and blocks portal access")
	public void verify_SuperAdmin_Login_With_Invalid_OTP() {
		String invalidOtp = TestDataUtil.getData("loginValidation.superAdminLogin.invalidOtp");
		authManagement.verifyInvalidSuperAdminOtpRejected(invalidOtp, softAssert);
		softAssert.assertAll();
	}
}
