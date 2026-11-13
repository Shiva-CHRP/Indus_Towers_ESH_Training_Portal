package indus.runner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.testng.TestListenerAdapter;
import org.testng.TestNG;

import indus.reports.ExtentReportNG;
import indus.runner.PreflightChecker.PreflightException;
import indus.utils.AppPaths;
import indus.utils.ConfigReader;
import indus.utils.ExecutionLogger;
import indus.utils.WebDriverFactory;

/**
 * Portable executable entry point for Indus Towers ESH Training Portal Automation.
 * Supports interactive menu execution (aligned with GitHub Actions workflow choices)
 * as well as non-interactive CLI flags for automated scheduling and validation.
 */
public class AutomationMain {

	public static final String APP_NAME = "IndusESHAutomation";
	public static final String DEFAULT_VERSION = "1.0.0";

	private static final String[] UI_SUITES = { "Smoke", "Sanity", "Regression", "E2E", "Full" };
	private static final String[] UI_PORTALS = { "All", "SuperAdmin", "Admin", "Manager", "Learner" };
	private static final String[] BROWSERS = { "chrome", "firefox", "edge", "headless-chrome" };
	private static final String[] API_SUITES = { "Smoke", "Sanity", "Regression", "All", "HealthCheck" };
	private static final String[] ENVIRONMENTS = { "Stage", "Dev", "Local", "Prod" };

	private static final String[] BUNDLED_SUITES = {
			"testng.xml",
			"testng-smoke.xml", "testng-sanity.xml", "testng-regression.xml", "testng-e2e.xml",
			"testng-admin.xml", "testng-superadmin.xml", "testng-manager.xml", "testng-learner.xml",
			"suites/api-smoke.xml", "suites/api-sanity.xml", "suites/api-regression.xml",
			"suites/api-all.xml", "suites/api-healthcheck.xml",
			"suites/smoke-all.xml", "suites/smoke-admin.xml", "suites/smoke-superadmin.xml",
			"suites/smoke-manager.xml", "suites/smoke-learner.xml",
			"suites/sanity-all.xml", "suites/sanity-admin.xml", "suites/sanity-superadmin.xml",
			"suites/sanity-manager.xml", "suites/sanity-learner.xml",
			"suites/e2e-all.xml", "suites/e2e-admin.xml", "suites/e2e-superadmin.xml",
			"suites/e2e-manager.xml", "suites/e2e-learner.xml",
			"suites/regression-all.xml", "suites/regression-admin.xml", "suites/regression-superadmin.xml",
			"suites/regression-manager.xml", "suites/regression-learner.xml",
			"suites/full-all.xml", "suites/full-admin.xml", "suites/full-superadmin.xml",
			"suites/full-manager.xml", "suites/full-learner.xml"
	};

	static final class RunOptions {
		String category = "UI";
		String uiSuite = "Smoke";
		String uiPortal = "All";
		String apiSuite = "Smoke";
		String apiBaseUrl = "";
		String environment = "Stage";
		String browser = "chrome";
		boolean headless = false;
		String customUrl = "";
		String explicitSuite = "";
		boolean prodConfirmed = false;
		boolean interactive = false;
		boolean pauseBeforeExit = false;
		boolean showHelp = false;
		boolean showVersion = false;
		boolean listSuites = false;
	}

	public static void main(String[] args) {
		registerShutdownHook();
		int exitCode = execute(args);
		System.exit(exitCode);
	}

	static int execute(String[] args) {
		long startMillis = System.currentTimeMillis();
		RunOptions options;
		try {
			options = parseArgs(args);
		} catch (IllegalArgumentException e) {
			System.err.println("[ERROR] " + e.getMessage());
			printUsage();
			return 2;
		}

		if (options.showHelp) {
			printUsage();
			return 0;
		}
		if (options.showVersion) {
			System.out.println(APP_NAME + " v" + resolveAppVersion());
			return 0;
		}
		if (options.listSuites) {
			printBundledSuites();
			return 0;
		}

		if (options.interactive) {
			try {
				runInteractiveMenu(options);
			} catch (Exception e) {
				System.err.println("[ERROR] Interactive selection aborted: " + e.getMessage());
				return 2;
			}
		}

		if ("prod".equalsIgnoreCase(options.environment) && !options.prodConfirmed) {
			System.err.println("[SAFETY ABORT] Production execution requires confirmation (--prod-confirm or 'YES' in menu).");
			maybePause(options);
			return 2;
		}

		applySystemProperties(options);
		Path logFile = ExecutionLogger.initializeFileLogging();
		String appVersion = resolveAppVersion();

		ExecutionLogger.info("========================================================================");
		ExecutionLogger.info("  " + APP_NAME + " v" + appVersion + " - Execution Started");
		ExecutionLogger.info("========================================================================");
		ExecutionLogger.info("Start Time   : " + formatTimestamp(startMillis));
		ExecutionLogger.info("App Home     : " + AppPaths.getAppHome());
		ExecutionLogger.info("Config Dir   : " + AppPaths.getConfigDir());
		ExecutionLogger.info("Log File     : " + (logFile != null ? logFile : "console-only"));
		ExecutionLogger.info("Category     : " + options.category.toUpperCase(Locale.ROOT));
		ExecutionLogger.info("Environment  : " + ConfigReader.getEnvironment() + " (" + ConfigReader.getUrl() + ")");
		if (needsBrowser(options)) {
			ExecutionLogger.info("Browser      : " + ConfigReader.getBrowser()
					+ (Boolean.parseBoolean(System.getProperty("headless", "false")) ? " [headless]" : ""));
		}

		List<String> suitesToRun = resolveSuitesToRun(options);
		ExecutionLogger.info("Suite(s)     : " + String.join(", ", suitesToRun));

		int exitCode = 0;
		int totalPassed = 0;
		int totalFailed = 0;
		int totalSkipped = 0;

		try {
			PreflightChecker.validate(needsBrowser(options), ConfigReader.getBrowser(), suitesToRun);

			for (String suite : suitesToRun) {
				ExecutionLogger.info("------------------------------------------------------------------------");
				ExecutionLogger.info("Executing TestNG Suite: " + suite);
				TestListenerAdapter summary = runSingleSuite(suite);
				int passed = summary.getPassedTests().size();
				int failed = summary.getFailedTests().size() + summary.getConfigurationFailures().size();
				int skipped = summary.getSkippedTests().size() + summary.getConfigurationSkips().size();
				totalPassed += passed;
				totalFailed += failed;
				totalSkipped += skipped;

				ExecutionLogger.info("Suite Result [" + suite + "] -> Passed: " + passed
						+ ", Failed: " + failed + ", Skipped: " + skipped);
				if (failed > 0 || summary.getFailedTests().size() > 0) {
					exitCode = 1;
				}
			}
		} catch (PreflightException e) {
			ExecutionLogger.error(e.getMessage(), e);
			exitCode = 2;
		} catch (Throwable t) {
			ExecutionLogger.error("Unexpected automation execution failure: " + t.getMessage(), t);
			exitCode = 2;
		} finally {
			WebDriverFactory.quitDriver();
			ExtentReportNG.flushIfInitialized();

			long endMillis = System.currentTimeMillis();
			String durationSec = String.format(Locale.ROOT, "%.2f", (endMillis - startMillis) / 1000.0);
			ExecutionLogger.info("========================================================================");
			ExecutionLogger.info("  Execution Summary (" + APP_NAME + " v" + appVersion + ")");
			ExecutionLogger.info("========================================================================");
			ExecutionLogger.info("End Time     : " + formatTimestamp(endMillis) + " (Duration: " + durationSec + "s)");
			ExecutionLogger.info("Results      : Passed=" + totalPassed + ", Failed=" + totalFailed + ", Skipped=" + totalSkipped);
			Path reportPath = ExtentReportNG.getReportFilePath();
			if (reportPath != null) {
				ExecutionLogger.info("HTML Report  : " + reportPath.toAbsolutePath());
			}
			ExecutionLogger.info("Screenshots  : " + AppPaths.getScreenshotsDir().toAbsolutePath());
			ExecutionLogger.info("Logs         : " + AppPaths.getLogsDir().toAbsolutePath());
			ExecutionLogger.info("Exit Status  : " + exitCode + statusDescription(exitCode));
			ExecutionLogger.info("========================================================================");
			ExecutionLogger.close();
		}

		maybePause(options);
		return exitCode;
	}

	private static RunOptions parseArgs(String[] args) {
		RunOptions opts = new RunOptions();
		if (args == null || args.length == 0) {
			String preSetSuite = System.getProperty("suiteXmlFile");
			if (preSetSuite != null && !preSetSuite.trim().isEmpty()) {
				opts.explicitSuite = preSetSuite.trim();
			} else {
				opts.interactive = true;
				opts.pauseBeforeExit = true;
			}
			return opts;
		}

		for (int i = 0; i < args.length; i++) {
			String arg = args[i];
			switch (arg) {
				case "-h":
				case "--help":
					opts.showHelp = true;
					return opts;
				case "-v":
				case "--version":
					opts.showVersion = true;
					return opts;
				case "--list-suites":
					opts.listSuites = true;
					return opts;
				case "--category":
					opts.category = requireValue(args, ++i, arg);
					break;
				case "--ui-suite":
					opts.uiSuite = requireValue(args, ++i, arg);
					break;
				case "--portal":
					opts.uiPortal = requireValue(args, ++i, arg);
					break;
				case "--api-suite":
					opts.apiSuite = requireValue(args, ++i, arg);
					break;
				case "--api-base-url":
					opts.apiBaseUrl = requireValue(args, ++i, arg);
					break;
				case "--suite":
					opts.explicitSuite = requireValue(args, ++i, arg);
					break;
				case "--env":
					opts.environment = requireValue(args, ++i, arg);
					break;
				case "--browser":
					opts.browser = requireValue(args, ++i, arg);
					break;
				case "--headless":
					opts.headless = true;
					break;
				case "--url":
					opts.customUrl = requireValue(args, ++i, arg);
					break;
				case "--chrome-binary":
					System.setProperty("chrome.binary", requireValue(args, ++i, arg));
					break;
				case "--proxy":
					System.setProperty("proxy", requireValue(args, ++i, arg));
					break;
				case "--config":
					AppPaths.setConfigDirOverride(Paths.get(requireValue(args, ++i, arg)));
					ConfigReader.reload();
					break;
				case "--app-home":
					AppPaths.setAppHomeOverride(Paths.get(requireValue(args, ++i, arg)));
					ConfigReader.reload();
					break;
				case "--prod-confirm":
					opts.prodConfirmed = true;
					break;
				case "--interactive":
					opts.interactive = true;
					break;
				case "--pause":
					opts.pauseBeforeExit = true;
					break;
				case "--no-pause":
					opts.pauseBeforeExit = false;
					break;
				default:
					if (arg.startsWith("-D") && arg.contains("=")) {
						int eqIdx = arg.indexOf('=');
						String propKey = arg.substring(2, eqIdx).trim();
						String propVal = arg.substring(eqIdx + 1);
						if (!propKey.isEmpty()) {
							System.setProperty(propKey, propVal);
							break;
						}
					}
					throw new IllegalArgumentException("Unknown option: " + arg);
			}
		}
		return opts;
	}

	private static String requireValue(String[] args, int index, String flag) {
		if (index >= args.length) {
			throw new IllegalArgumentException("Missing value for option: " + flag);
		}
		return args[index];
	}

	private static void runInteractiveMenu(RunOptions opts) throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
		System.out.println("========================================================================");
		System.out.println("  Indus Towers ESH Training Portal - Automation Launcher v" + resolveAppVersion());
		System.out.println("========================================================================");
		System.out.println("  App Home : " + AppPaths.getAppHome());
		System.out.println("  Config   : " + AppPaths.getConfigDir());
		System.out.println("------------------------------------------------------------------------");

		opts.category = promptChoice(reader, "Select Test Category",
				new String[] { "UI", "API", "Both" }, 0);

		String catUpper = opts.category.toUpperCase(Locale.ROOT);
		if ("UI".equals(catUpper) || "BOTH".equals(catUpper)) {
			opts.uiSuite = promptChoice(reader, "[UI] Select UI Suite", UI_SUITES, 0);
			opts.uiPortal = promptChoice(reader, "[UI] Select Portal Scope", UI_PORTALS, 0);
			String selectedBrowser = promptChoice(reader, "[UI] Select Browser", BROWSERS, 0);
			if ("headless-chrome".equalsIgnoreCase(selectedBrowser)) {
				opts.browser = "chrome";
				opts.headless = true;
			} else {
				opts.browser = selectedBrowser;
			}
		}

		if ("API".equals(catUpper) || "BOTH".equals(catUpper)) {
			opts.apiSuite = promptChoice(reader, "[API] Select API Suite", API_SUITES, 0);
			System.out.print("[API] Base URL override (press Enter for default): ");
			opts.apiBaseUrl = readLineTrimmed(reader);
		}

		opts.environment = promptChoice(reader, "Select Target Environment", ENVIRONMENTS, 0);
		if ("Prod".equalsIgnoreCase(opts.environment)) {
			System.out.print("[WARNING] Production target selected! Type 'YES' to confirm execution: ");
			String confirm = readLineTrimmed(reader);
			opts.prodConfirmed = "YES".equalsIgnoreCase(confirm) || "true".equalsIgnoreCase(confirm);
		}

		if ("UI".equals(catUpper) || "BOTH".equals(catUpper)) {
			System.out.print("[UI] Custom URL override (press Enter for environment default): ");
			opts.customUrl = readLineTrimmed(reader);
		}
		System.out.println();
	}

	private static String promptChoice(BufferedReader reader, String title, String[] choices, int defaultIdx)
			throws IOException {
		System.out.println();
		System.out.println(title + ":");
		for (int i = 0; i < choices.length; i++) {
			String marker = (i == defaultIdx) ? " [Default]" : "";
			System.out.println("  [" + (i + 1) + "] " + choices[i] + marker);
		}
		System.out.print("Enter choice [1-" + choices.length + "] (default " + (defaultIdx + 1) + "): ");
		String input = readLineTrimmed(reader);
		if (input.isEmpty()) {
			return choices[defaultIdx];
		}
		try {
			int num = Integer.parseInt(input);
			if (num >= 1 && num <= choices.length) {
				return choices[num - 1];
			}
		} catch (NumberFormatException ignored) {
			for (String c : choices) {
				if (c.equalsIgnoreCase(input)) {
					return c;
				}
			}
		}
		System.out.println("  -> Invalid selection '" + input + "', using default: " + choices[defaultIdx]);
		return choices[defaultIdx];
	}

	private static String readLineTrimmed(BufferedReader reader) throws IOException {
		String line = reader.readLine();
		return line != null ? line.trim() : "";
	}

	private static void applySystemProperties(RunOptions opts) {
		System.setProperty("env", opts.environment.toLowerCase(Locale.ROOT));
		String browser = opts.browser.toLowerCase(Locale.ROOT);
		if ("headless-chrome".equals(browser)) {
			System.setProperty("browser", "chrome");
			System.setProperty("headless", "true");
		} else {
			System.setProperty("browser", browser);
			if (opts.headless) {
				System.setProperty("headless", "true");
			}
		}
		if (!opts.customUrl.isEmpty()) {
			System.setProperty("url", opts.customUrl);
		}
		if (!opts.apiBaseUrl.isEmpty()) {
			System.setProperty("api.base.url", opts.apiBaseUrl);
		}
		ConfigReader.reload();
	}

	private static List<String> resolveSuitesToRun(RunOptions opts) {
		if (!opts.explicitSuite.isEmpty()) {
			return Collections.singletonList(opts.explicitSuite);
		}
		List<String> suites = new ArrayList<>();
		String cat = opts.category.toUpperCase(Locale.ROOT);

		if ("API".equals(cat) || "BOTH".equals(cat)) {
			String apiKey = "suites/api-" + opts.apiSuite.toLowerCase(Locale.ROOT) + ".xml";
			suites.add(firstAvailableSuite(apiKey, "suites/api-smoke.xml"));
		}
		if ("UI".equals(cat) || "BOTH".equals(cat)) {
			String uiS = opts.uiSuite.toLowerCase(Locale.ROOT);
			String uiP = opts.uiPortal.toLowerCase(Locale.ROOT);
			suites.add(firstAvailableSuite(
					"suites/" + uiS + "-" + uiP + ".xml",
					"testng-" + uiP + ".xml",
					"testng-" + uiS + ".xml",
					"testng.xml"));
		}
		return suites;
	}

	private static String firstAvailableSuite(String... candidates) {
		for (String candidate : candidates) {
			if (AppPaths.resolveExistingFile(candidate) != null) {
				return candidate;
			}
			try (InputStream is = AppPaths.openResource(candidate)) {
				if (is != null) {
					return candidate;
				}
			} catch (IOException ignored) {
			}
		}
		return candidates[0];
	}

	private static boolean needsBrowser(RunOptions opts) {
		if (!opts.explicitSuite.isEmpty()) {
			return !opts.explicitSuite.toLowerCase(Locale.ROOT).contains("api-");
		}
		String cat = opts.category.toUpperCase(Locale.ROOT);
		return "UI".equals(cat) || "BOTH".equals(cat);
	}

	private static TestListenerAdapter runSingleSuite(String suitePathOrResource) throws IOException {
		Path physicalFile = AppPaths.resolveExistingFile(suitePathOrResource);
		Path tempFile = null;
		String suiteLocation;

		if (physicalFile != null) {
			suiteLocation = physicalFile.toString();
		} else {
			tempFile = Files.createTempFile("indus-testng-suite-", ".xml");
			tempFile.toFile().deleteOnExit();
			try (InputStream in = AppPaths.openResource(suitePathOrResource)) {
				Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
			}
			suiteLocation = tempFile.toString();
		}

		try {
			TestNG testng = new TestNG();
			testng.setUseDefaultListeners(false);
			testng.setTestSuites(Collections.singletonList(suiteLocation));
			TestListenerAdapter summaryAdapter = new TestListenerAdapter();
			testng.addListener(summaryAdapter);
			testng.run();
			return summaryAdapter;
		} finally {
			if (tempFile != null) {
				try {
					Files.deleteIfExists(tempFile);
				} catch (IOException ignored) {
				}
			}
		}
	}

	private static void registerShutdownHook() {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			WebDriverFactory.quitDriver();
			ExtentReportNG.flushIfInitialized();
			ExecutionLogger.close();
		}, "indus-shutdown-cleanup"));
	}

	private static String resolveAppVersion() {
		Package pkg = AutomationMain.class.getPackage();
		if (pkg != null && pkg.getImplementationVersion() != null) {
			return pkg.getImplementationVersion();
		}
		String release = ConfigReader.get("release");
		return (release != null && !release.isEmpty()) ? release : DEFAULT_VERSION;
	}

	private static String formatTimestamp(long millis) {
		return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date(millis));
	}

	private static String statusDescription(int code) {
		switch (code) {
			case 0:
				return " (SUCCESS)";
			case 1:
				return " (TEST FAILURES)";
			default:
				return " (ENVIRONMENT / CONFIG ERROR)";
		}
	}

	private static void maybePause(RunOptions opts) {
		if (!opts.pauseBeforeExit) {
			return;
		}
		try {
			System.out.println();
			System.out.print("Press Enter to exit...");
			new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();
		} catch (Exception ignored) {
		}
	}

	private static void printBundledSuites() {
		Map<String, String> grouped = new LinkedHashMap<>();
		for (String s : BUNDLED_SUITES) {
			grouped.put(s, s.startsWith("suites/api") ? "API" : "UI");
		}
		System.out.println("Available TestNG Suites (" + APP_NAME + "):");
		grouped.forEach((name, kind) -> System.out.printf("  [%-3s] %s%n", kind, name));
	}

	private static void printUsage() {
		System.out.println(APP_NAME + " v" + resolveAppVersion() + " - Portable Selenium & API Test Runner");
		System.out.println();
		System.out.println("Usage:");
		System.out.println("  " + APP_NAME + ".exe                 Launch interactive GitHub-Actions-style menu");
		System.out.println("  " + APP_NAME + ".exe [options]       Run directly without interactive prompts");
		System.out.println();
		System.out.println("Options:");
		System.out.println("  --category <UI|API|Both>            Test execution category (default: UI)");
		System.out.println("  --ui-suite <Smoke|Sanity|Regression|E2E|Full>");
		System.out.println("  --portal <All|SuperAdmin|Admin|Manager|Learner>");
		System.out.println("  --api-suite <Smoke|Sanity|Regression|All|HealthCheck>");
		System.out.println("  --api-base-url <url>                API base URL override");
		System.out.println("  --suite <xmlPathOrResource>         Run an explicit TestNG XML suite");
		System.out.println("  --env <Stage|Dev|Local|Prod>        Target environment (default: Stage)");
		System.out.println("  --prod-confirm                      Required when --env Prod");
		System.out.println("  --browser <chrome|firefox|edge|headless-chrome>");
		System.out.println("  --headless                          Run browser in headless mode");
		System.out.println("  --url <customUrl>                   Override portal login URL");
		System.out.println("  --chrome-binary <path>              Override chrome.exe path");
		System.out.println("  --proxy <host:port>                 Proxy server for browser/network");
		System.out.println("  --config <dir>                      Override external config directory");
		System.out.println("  --list-suites                       List bundled TestNG XML suites");
		System.out.println("  --version                           Print application version");
		System.out.println("  --help                              Show this help message");
	}
}
