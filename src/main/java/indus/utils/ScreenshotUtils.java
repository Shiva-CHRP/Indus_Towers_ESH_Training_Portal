package indus.utils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotUtils {

	public static String getScreenshot(WebDriver driver, String testName) {

		String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.ROOT).format(new Date());
		String sanitizedName = testName != null ? testName.replaceAll("[^a-zA-Z0-9_.-]", "_") : "screenshot";
		if (sanitizedName.length() > 60) {
			sanitizedName = sanitizedName.substring(0, 60);
		}

		Path screenshotsDir = AppPaths.getScreenshotsDir();
		Path destPath = screenshotsDir.resolve(sanitizedName + "_" + timestamp + ".png");

		try {
			Files.createDirectories(screenshotsDir);
			WebDriver activeDriver = driver != null ? driver : WebDriverFactory.getDriver();
			if (activeDriver instanceof TakesScreenshot) {
				File src = ((TakesScreenshot) activeDriver).getScreenshotAs(OutputType.FILE);
				FileUtils.copyFile(src, destPath.toFile());
			}
		} catch (Exception e) {
			ExecutionLogger.warn("Screenshot capture failed for '" + sanitizedName + "': " + e.getMessage());
		}

		return AppPaths.relativeToReportsDir(destPath);
	}
}
