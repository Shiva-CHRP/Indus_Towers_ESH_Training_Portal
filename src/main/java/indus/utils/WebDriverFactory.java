package indus.utils;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.Proxy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.NoSuchDriverException;
import org.openqa.selenium.support.events.EventFiringDecorator;

import indus.selenium.listener.SeleniumListener;
import io.github.bonigarcia.wdm.WebDriverManager;

public class WebDriverFactory {
	private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

	public WebDriver initializeDriver() throws IOException {
		String browserName = ConfigReader.getBrowser().toLowerCase();
		boolean isHeadless = Boolean.parseBoolean(System.getProperty("headless", "false"))
				|| browserName.contains("headless");
		boolean useWdm = Boolean.parseBoolean(System.getProperty("use.wdm", "false"));
		String proxyAddress = resolveProxy();

		try {
			WebDriver rawDriver;
			if (browserName.contains("firefox")) {
				rawDriver = createFirefoxDriver(isHeadless, useWdm, proxyAddress);
			} else if (browserName.contains("edge")) {
				rawDriver = createEdgeDriver(isHeadless, useWdm, proxyAddress);
			} else {
				rawDriver = createChromeDriver(isHeadless, useWdm, proxyAddress);
			}

			SeleniumListener listener = new SeleniumListener();
			EventFiringDecorator<WebDriver> decorator = new EventFiringDecorator<>(listener);
			WebDriver decoratedDriver = decorator.decorate(rawDriver);
			driver.set(decoratedDriver);

			if (!isHeadless) {
				decoratedDriver.manage().window().maximize();
			}
			decoratedDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

			ExecutionLogger.info("Initialized WebDriver successfully (" + browserName
					+ (isHeadless ? ", headless" : "") + ")");
			return decoratedDriver;
		} catch (NoSuchDriverException e) {
			String msg = "WebDriver initialization failed: Selenium Manager could not locate or download the browser driver. "
					+ "Check that Google Chrome is installed and internet/proxy access is available for initial ChromeDriver setup.";
			ExecutionLogger.error(msg, e);
			throw new IllegalStateException(msg, e);
		} catch (SessionNotCreatedException e) {
			String msg = "Browser startup failed: incompatible browser/driver version or browser launch blocked by policy.";
			ExecutionLogger.error(msg, e);
			throw new IllegalStateException(msg, e);
		} catch (WebDriverException e) {
			String msg = "Browser WebDriver error during initialization: " + e.getMessage();
			ExecutionLogger.error(msg, e);
			throw new IllegalStateException(msg, e);
		}
	}

	private ChromeDriver createChromeDriver(boolean isHeadless, boolean useWdm, String proxyAddress) {
		if (useWdm) {
			WebDriverManager.chromedriver().setup();
		}
		ChromeOptions options = new ChromeOptions();
		Map<String, Object> prefs = new HashMap<>();
		// 1 = Allow browser notifications automatically (suppresses native Show notifications prompt)
		prefs.put("profile.default_content_setting_values.notifications", 1);
		// Suppress Chrome Password Manager / Leak Detection bubbles that can steal WebContents focus on form submit
		prefs.put("credentials_enable_service", false);
		prefs.put("profile.password_manager_enabled", false);
		prefs.put("profile.password_manager_leak_detection", false);
		options.setExperimentalOption("prefs", prefs);
		options.addArguments(
				"--disable-save-password-bubble",
				"--disable-features=PasswordLeakDetection,PasswordManagerOnboarding,AutofillServerCommunication");
		String chromeBinary = firstNonBlank(System.getProperty("chrome.binary"), ConfigReader.get("chrome.binary"));
		if (chromeBinary != null && new File(chromeBinary).isFile()) {
			options.setBinary(chromeBinary);
		}
		if (proxyAddress != null) {
			Proxy proxy = new Proxy();
			proxy.setHttpProxy(proxyAddress);
			proxy.setSslProxy(proxyAddress);
			options.setProxy(proxy);
		}
		if (isHeadless) {
			options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage",
					"--disable-gpu", "--window-size=1920,1080");
		}
		return new ChromeDriver(options);
	}

	private FirefoxDriver createFirefoxDriver(boolean isHeadless, boolean useWdm, String proxyAddress) {
		if (useWdm) {
			WebDriverManager.firefoxdriver().setup();
		}
		FirefoxOptions options = new FirefoxOptions();
		options.addPreference("permissions.default.desktop-notification", 1);
		if (proxyAddress != null) {
			Proxy proxy = new Proxy();
			proxy.setHttpProxy(proxyAddress);
			proxy.setSslProxy(proxyAddress);
			options.setProxy(proxy);
		}
		if (isHeadless) {
			options.addArguments("-headless", "--window-size=1920,1080");
		}
		return new FirefoxDriver(options);
	}

	private EdgeDriver createEdgeDriver(boolean isHeadless, boolean useWdm, String proxyAddress) {
		if (useWdm) {
			WebDriverManager.edgedriver().setup();
		}
		EdgeOptions options = new EdgeOptions();
		Map<String, Object> prefs = new HashMap<>();
		prefs.put("profile.default_content_setting_values.notifications", 1);
		prefs.put("credentials_enable_service", false);
		prefs.put("profile.password_manager_enabled", false);
		prefs.put("profile.password_manager_leak_detection", false);
		options.setExperimentalOption("prefs", prefs);
		options.addArguments(
				"--disable-save-password-bubble",
				"--disable-features=PasswordLeakDetection,PasswordManagerOnboarding,AutofillServerCommunication");
		if (proxyAddress != null) {
			Proxy proxy = new Proxy();
			proxy.setHttpProxy(proxyAddress);
			proxy.setSslProxy(proxyAddress);
			options.setProxy(proxy);
		}
		if (isHeadless) {
			options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage",
					"--window-size=1920,1080");
		}
		return new EdgeDriver(options);
	}

	private static String resolveProxy() {
		return firstNonBlank(
				System.getProperty("proxy"),
				System.getenv("SE_PROXY"),
				ConfigReader.get("proxy"));
	}

	private static String firstNonBlank(String... values) {
		for (String v : values) {
			if (v != null && !v.trim().isEmpty()) {
				return v.trim();
			}
		}
		return null;
	}

	public static WebDriver getDriver() {
		return driver.get();
	}

	public static void quitDriver() {
		WebDriver active = driver.get();
		if (active != null) {
			try {
				active.quit();
			} catch (Exception e) {
				ExecutionLogger.warn("Error while closing WebDriver session: " + e.getMessage());
			} finally {
				driver.remove();
			}
		}
	}
}
