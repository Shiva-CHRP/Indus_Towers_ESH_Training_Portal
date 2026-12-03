package indus.utils;

import org.testng.Assert;

import indus.reports.ExtentTestManager;

public class AssertUtils {
	public static void assertEquals(Object actual, Object expected, String message) {

		try {
			Assert.assertEquals(actual, expected);
			try {
				if (ExtentTestManager.getTest() != null) {
					ExtentTestManager.getTest().pass("✓ " + message);
				}
			} catch (Exception ignored) {}
		} catch (AssertionError e) {
			try {
				if (ExtentTestManager.getTest() != null) {
					ExtentTestManager.getTest().fail("✗ " + message);
					ExtentTestManager.getTest().fail(e.getMessage());
				}
			} catch (Exception ignored) {}
			throw e;
		}

	}

}
