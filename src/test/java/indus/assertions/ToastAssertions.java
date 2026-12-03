package indus.assertions;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.utils.ToastResponse;
import indus.utils.ToastUtils;

/**
 * Centralized toast assertion helpers wrapping {@link ToastUtils} and {@link ToastResponse}.
 */
public final class ToastAssertions {

	private ToastAssertions() {
	}

	/** Captures a toast if present, returning null if none appeared within the wait window. */
	public static ToastResponse captureOptional(ToastUtils toastUtils) {
		if (toastUtils == null) {
			return null;
		}
		try {
			return toastUtils.captureToast();
		} catch (Exception e) {
			return null;
		}
	}

	/** Waits for any visible toast to disappear without propagating timeout exceptions during cleanup. */
	public static void dismissQuietly(ToastUtils toastUtils) {
		if (toastUtils == null) {
			return;
		}
		try {
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {
		}
	}

	/** Captures the toast, asserts exact type and expected substring/equality via Assert. */
	public static ToastResponse assertToastEquals(ToastUtils toastUtils, String expectedMessage, String expectedType) {
		ToastResponse toast = toastUtils.captureToast();
		Assert.assertEquals(toast.getMessage(), expectedMessage, "Toast message mismatch");
		Assert.assertEquals(toast.getType(), expectedType, "Toast type mismatch");
		dismissQuietly(toastUtils);
		return toast;
	}

	/**
	 * Captures toast if displayed, soft-asserts or hard-asserts SUCCESS/INFO status,
	 * optionally verifies expected message keywords (case-insensitive), and dismisses the toast.
	 */
	public static void assertSuccessOrInfoIfPresent(ToastUtils toastUtils, SoftAssert softAssert, String context,
			String... expectedKeywords) {
		ToastResponse toast = captureOptional(toastUtils);
		if (toast == null || ("UNKNOWN".equalsIgnoreCase(toast.getType())
				&& (toast.getMessage() == null || toast.getMessage().isBlank()))) {
			return;
		}
		boolean okType = "SUCCESS".equalsIgnoreCase(toast.getType()) || "INFO".equalsIgnoreCase(toast.getType());
		String msg = toast.getMessage() == null ? "" : toast.getMessage();
		boolean okKeyword = expectedKeywords == null || expectedKeywords.length == 0
				|| containsAnyIgnoreCase(msg, expectedKeywords);

		if (softAssert != null) {
			softAssert.assertTrue(okType, context + " - unexpected toast type: " + toast.getType() + " (" + msg + ")");
			if (expectedKeywords != null && expectedKeywords.length > 0) {
				softAssert.assertTrue(okKeyword, context + " - unexpected toast message: " + msg);
			}
		} else {
			Assert.assertTrue(okType, context + " - unexpected toast type: " + toast.getType() + " (" + msg + ")");
			if (expectedKeywords != null && expectedKeywords.length > 0) {
				Assert.assertTrue(okKeyword, context + " - unexpected toast message: " + msg);
			}
		}
		dismissQuietly(toastUtils);
	}

	/** Verifies an error/warning/info toast containing at least one expected keyword (case-insensitive). */
	public static void assertErrorOrKeyword(ToastUtils toastUtils, SoftAssert softAssert, String context,
			String... expectedKeywords) {
		ToastResponse toast = toastUtils.captureToast();
		String msg = toast.getMessage() == null ? "" : toast.getMessage();
		boolean matches = "ERROR".equalsIgnoreCase(toast.getType())
				|| containsAnyIgnoreCase(msg, expectedKeywords);
		if (softAssert != null) {
			softAssert.assertTrue(matches, context + " - actual toast [" + toast.getType() + "]: " + msg);
		} else {
			Assert.assertTrue(matches, context + " - actual toast [" + toast.getType() + "]: " + msg);
		}
		dismissQuietly(toastUtils);
	}

	public static boolean containsAnyIgnoreCase(String text, String... keywords) {
		if (text == null) {
			return false;
		}
		String lower = text.toLowerCase();
		for (String kw : keywords) {
			if (kw != null && lower.contains(kw.toLowerCase())) {
				return true;
			}
		}
		return false;
	}
}
