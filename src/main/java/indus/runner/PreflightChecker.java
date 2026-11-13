package indus.runner;

import java.io.File;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import indus.utils.AppPaths;
import indus.utils.ConfigReader;
import indus.utils.ExecutionLogger;

/**
 * Validates target host prerequisites before launching TestNG suites
 * so environment issues produce actionable messages (SRS FR-09, Section 3.2).
 */
public final class PreflightChecker {

	public static class PreflightException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public PreflightException(String message) {
			super(message);
		}

		public PreflightException(String message, Throwable cause) {
			super(message, cause);
		}
	}

	private PreflightChecker() {
	}

	public static void validate(boolean needsBrowser, String browserName, List<String> suiteResources) {
		// 1. Validate writable directories (logs, screenshots, reports)
		try {
			AppPaths.ensureWritableDirectories();
		} catch (IllegalStateException e) {
			throw new PreflightException("Permission / filesystem error: " + e.getMessage(), e);
		}

		// 2. Validate requested TestNG suite resources exist
		for (String suite : suiteResources) {
			if (!resourceOrFileExists(suite)) {
				throw new PreflightException(
						"Application configuration error: TestNG suite not found -> '" + suite + "'. "
								+ "Run with --list-suites to inspect available bundled suites.");
			}
		}

		// 3. Validate browser availability when UI tests are selected
		if (needsBrowser) {
			String normalized = browserName != null ? browserName.toLowerCase() : "chrome";
			if (normalized.contains("chrome")) {
				Path chromeExe = findChromeExecutable();
				if (chromeExe == null) {
					throw new PreflightException(
							"Chrome browser not found on this Windows system. "
									+ "Install Google Chrome (64-bit) or specify -Dchrome.binary=<path-to-chrome.exe>.");
				}
				ExecutionLogger.info("Detected Google Chrome binary: " + chromeExe);
			}
		}

		// 4. Validate basic network reachability for non-local target URLs unless bypassed
		if (!Boolean.parseBoolean(System.getProperty("skip.network.check", "false"))) {
			validateTargetConnectivity();
		}
	}

	public static Path findChromeExecutable() {
		String override = firstNonBlank(
				System.getProperty("chrome.binary"),
				ConfigReader.get("chrome.binary"),
				System.getenv("CHROME_PATH"));
		if (override != null) {
			Path p = Paths.get(override);
			return Files.isRegularFile(p) ? p : null;
		}

		List<Path> candidates = new ArrayList<>();
		addIfEnvSet(candidates, System.getenv("PROGRAMFILES"), "Google\\Chrome\\Application\\chrome.exe");
		addIfEnvSet(candidates, System.getenv("PROGRAMFILES(X86)"), "Google\\Chrome\\Application\\chrome.exe");
		addIfEnvSet(candidates, System.getenv("LOCALAPPDATA"), "Google\\Chrome\\Application\\chrome.exe");
		candidates.add(Paths.get("C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe"));
		candidates.add(Paths.get("C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe"));

		for (Path candidate : candidates) {
			if (candidate != null && Files.isRegularFile(candidate)) {
				return candidate;
			}
		}
		return null;
	}

	private static void validateTargetConnectivity() {
		String targetUrl = System.getProperty("api.base.url");
		if (targetUrl == null || targetUrl.trim().isEmpty()) {
			targetUrl = ConfigReader.getUrl();
		}
		try {
			URI uri = URI.create(targetUrl.trim());
			String host = uri.getHost();
			if (host == null || "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host)) {
				return;
			}
			// If an HTTP proxy is configured, verify connectivity to proxy instead of direct target
			String proxy = firstNonBlank(System.getProperty("proxy"), System.getenv("SE_PROXY"),
					ConfigReader.get("proxy"));
			if (proxy != null && proxy.contains(":")) {
				String[] parts = proxy.replaceFirst("^https?://", "").split(":");
				int proxyPort = Integer.parseInt(parts[1].replaceAll("[^0-9].*", ""));
				try (Socket socket = new Socket()) {
					socket.connect(new InetSocketAddress(parts[0], proxyPort), 5000);
				}
				return;
			}

			int port = uri.getPort();
			if (port <= 0) {
				port = "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
			}
			try (Socket socket = new Socket()) {
				socket.connect(new InetSocketAddress(host, port), 5000);
			}
		} catch (Exception e) {
			throw new PreflightException(
					"Internet connectivity / host reachability check failed for target URL '" + targetUrl
							+ "': " + e.getMessage()
							+ ". Verify network connection, VPN, or proxy settings (-Dproxy=host:port).",
					e);
		}
	}

	private static boolean resourceOrFileExists(String suitePath) {
		if (AppPaths.resolveExistingFile(suitePath) != null || new File(suitePath).isFile()) {
			return true;
		}
		try (InputStream is = AppPaths.openResource(suitePath)) {
			return is != null;
		} catch (Exception e) {
			return false;
		}
	}

	private static void addIfEnvSet(List<Path> list, String base, String subPath) {
		if (base != null && !base.trim().isEmpty()) {
			list.add(Paths.get(base, subPath));
		}
	}

	private static String firstNonBlank(String... values) {
		for (String v : values) {
			if (v != null && !v.trim().isEmpty()) {
				return v.trim();
			}
		}
		return null;
	}
}
