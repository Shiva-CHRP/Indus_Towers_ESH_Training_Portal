package indus.reports;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.openqa.selenium.BuildInfo;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import indus.utils.AppPaths;
import indus.utils.ConfigReader;
import indus.utils.ExecutionLogger;

public class ExtentReportNG {

	private static ExtentReports extent;
	private static Path reportFilePath;

	public static synchronized ExtentReports getInstance() {
		if (extent == null) {
			Path reportsDir = AppPaths.getReportsDir();
			try {
				Files.createDirectories(reportsDir);
			} catch (Exception e) {
				ExecutionLogger.warn("Could not create reports directory '" + reportsDir + "': " + e.getMessage());
			}

			String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(new Date());
			reportFilePath = reportsDir.resolve("AutomationReport_" + ts + ".html");
			AppPaths.copyBundledIfAbsent("indus_logo.png", reportsDir.resolve("logo.png"));

			ExtentSparkReporter spark = new ExtentSparkReporter(reportFilePath.toString());
			spark.config().setTheme(Theme.STANDARD);
			spark.config().setReportName("ESH Portal Automation Report");
			spark.config().setDocumentTitle("Automation Report");
			spark.config().setTimelineEnabled(true);
			spark.config().setEncoding("UTF-8");
			spark.config().setJs("document.querySelector('.navbar-brand').innerHTML='<img src=\"logo.png\" width=\"180\">'");
			spark.config().setCss(".logo { display:block; margin-bottom:10px; }");

			extent = new ExtentReports();
			extent.attachReporter(spark);
			extent.setSystemInfo("Project", safeVal(ConfigReader.get("project"), "ESH Portal"));
			extent.setSystemInfo("Release", safeVal(ConfigReader.get("release"), "1.0.0"));
			extent.setSystemInfo("Environment", ConfigReader.getEnvironment());
			extent.setSystemInfo("Target URL", ConfigReader.getUrl());
			extent.setSystemInfo("OS", System.getProperty("os.name"));
			extent.setSystemInfo("Java", System.getProperty("java.version"));
			BuildInfo buildInfo = new BuildInfo();
			extent.setSystemInfo("Selenium Version", buildInfo.getReleaseLabel());
			extent.setSystemInfo("Framework", safeVal(ConfigReader.get("framework"), "Selenium + TestNG"));
			extent.setSystemInfo("Executed By", safeVal(ConfigReader.get("tester"), System.getProperty("user.name")));
		}
		return extent;
	}

	public static synchronized Path getReportFilePath() {
		return reportFilePath;
	}

	public static synchronized void flushIfInitialized() {
		if (extent != null) {
			extent.flush();
		}
	}

	private static String safeVal(String value, String fallback) {
		return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
	}
}
