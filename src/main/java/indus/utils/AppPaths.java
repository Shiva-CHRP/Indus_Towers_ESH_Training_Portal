package indus.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.CodeSource;

/**
 * Resolves portable application directories (config, logs, screenshots, reports)
 * and loads resources cleanly across both Maven/IDE runs and jpackage deployments.
 */
public final class AppPaths {

	private static volatile Path appHomeOverride;
	private static volatile Path configDirOverride;

	private AppPaths() {
	}

	/** Override detected application home directory (e.g. from CLI). */
	public static void setAppHomeOverride(Path path) {
		appHomeOverride = path != null ? path.toAbsolutePath().normalize() : null;
	}

	/** Override external config directory (e.g. from CLI --config). */
	public static void setConfigDirOverride(Path path) {
		configDirOverride = path != null ? path.toAbsolutePath().normalize() : null;
	}

	/**
	 * Resolves the writable root directory of the application:
	 * 1. Explicit override / -Dapp.home
	 * 2. APP_HOME environment variable
	 * 3. Parent of app/ when running from jpackage's app/automation.jar
	 * 4. Working directory (user.dir) for Maven / IDE execution
	 */
	public static Path getAppHome() {
		if (appHomeOverride != null) {
			return appHomeOverride;
		}

		String sysProp = System.getProperty("app.home");
		if (sysProp != null && !sysProp.trim().isEmpty()) {
			return Paths.get(sysProp.trim()).toAbsolutePath().normalize();
		}

		String envHome = System.getenv("APP_HOME");
		if (envHome != null && !envHome.trim().isEmpty()) {
			return Paths.get(envHome.trim()).toAbsolutePath().normalize();
		}

		Path detectedFromJar = detectFromCodeSource();
		if (detectedFromJar != null) {
			return detectedFromJar;
		}

		return Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
	}

	private static Path detectFromCodeSource() {
		try {
			CodeSource source = AppPaths.class.getProtectionDomain().getCodeSource();
			if (source == null || source.getLocation() == null) {
				return null;
			}
			Path location = Paths.get(source.getLocation().toURI()).toAbsolutePath().normalize();
			if (Files.isRegularFile(location) && location.getFileName().toString().endsWith(".jar")) {
				Path jarDir = location.getParent();
				if (jarDir != null && "app".equalsIgnoreCase(jarDir.getFileName().toString())
						&& jarDir.getParent() != null) {
					return jarDir.getParent();
				}
				if (jarDir != null && "target".equalsIgnoreCase(jarDir.getFileName().toString())
						&& jarDir.getParent() != null) {
					return jarDir.getParent();
				}
				return jarDir;
			}
		} catch (URISyntaxException | SecurityException ignored) {
		}
		return null;
	}

	public static Path getConfigDir() {
		if (configDirOverride != null) {
			return configDirOverride;
		}
		String custom = System.getProperty("app.config");
		if (custom != null && !custom.trim().isEmpty()) {
			return Paths.get(custom.trim()).toAbsolutePath().normalize();
		}
		return getAppHome().resolve("config");
	}

	public static Path getLogsDir() {
		return getAppHome().resolve("logs");
	}

	public static Path getScreenshotsDir() {
		return getAppHome().resolve("screenshots");
	}

	public static Path getReportsDir() {
		return getAppHome().resolve("reports");
	}

	/**
	 * Creates required writable runtime folders and fails fast with a clear
	 * message if the host directory lacks write permissions.
	 */
	public static void ensureWritableDirectories() {
		Path[] dirs = { getLogsDir(), getScreenshotsDir(), getReportsDir() };
		for (Path dir : dirs) {
			try {
				Files.createDirectories(dir);
				if (!Files.isWritable(dir)) {
					throw new IllegalStateException(
							"Application directory is not writable: " + dir
									+ ". Move the portable folder to a writable location (e.g. Desktop, Documents, or D:\\).");
				}
				// Verify write access on Windows ACLs by creating and deleting a tiny probe file
				Path probe = Files.createTempFile(dir, ".write_check_", ".tmp");
				Files.deleteIfExists(probe);
			} catch (IOException e) {
				throw new IllegalStateException(
						"Cannot write to required folder '" + dir + "': " + e.getMessage()
								+ ". Ensure you have read/write permissions for the application folder.",
						e);
			}
		}
	}

	/**
	 * Opens a resource stream using the lookup precedence:
	 * 1. External override under config/<relativePath> (or direct absolute/relative path)
	 * 2. Development workspace (src/main/resources, src/test/resources, user.dir)
	 * 3. Bundled classpath resource inside the executable JAR
	 */
	public static InputStream openResource(String relativePath) throws IOException {
		if (relativePath == null || relativePath.trim().isEmpty()) {
			throw new IOException("Resource path must not be null or empty");
		}
		String normalized = relativePath.replace('\\', '/').replaceFirst("^/+", "");

		Path externalFile = resolveExistingFile(normalized);
		if (externalFile != null) {
			return new FileInputStream(externalFile.toFile());
		}

		// Try stripped testdata/ prefix inside config/ as convenience
		if (normalized.startsWith("testdata/")) {
			Path directConfig = getConfigDir().resolve(normalized.substring("testdata/".length()));
			if (Files.isRegularFile(directConfig)) {
				return new FileInputStream(directConfig.toFile());
			}
		}

		ClassLoader cl = Thread.currentThread().getContextClassLoader();
		if (cl == null) {
			cl = AppPaths.class.getClassLoader();
		}
		InputStream stream = cl.getResourceAsStream(normalized);
		if (stream == null && !normalized.startsWith("testdata/")) {
			stream = cl.getResourceAsStream("testdata/" + normalized);
		}
		if (stream != null) {
			return stream;
		}

		throw new IOException("Resource not found in external config, workspace, or classpath: " + relativePath);
	}

	/**
	 * Resolves a physical file path if present externally in config/ or dev workspace.
	 */
	public static Path resolveExistingFile(String pathOrRelative) {
		if (pathOrRelative == null || pathOrRelative.trim().isEmpty()) {
			return null;
		}
		Path direct = Paths.get(pathOrRelative);
		if (direct.isAbsolute() && Files.isRegularFile(direct)) {
			return direct;
		}

		String normalized = pathOrRelative.replace('\\', '/').replaceFirst("^/+", "");
		Path appHome = getAppHome();
		Path userDir = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();

		Path[] candidates = {
				getConfigDir().resolve(normalized),
				normalized.startsWith("testdata/")
						? getConfigDir().resolve(normalized.substring("testdata/".length()))
						: getConfigDir().resolve("testdata").resolve(normalized),
				appHome.resolve(normalized),
				userDir.resolve(normalized),
				userDir.resolve("src/main/resources").resolve(normalized),
				userDir.resolve("src/main/resources/testdata").resolve(normalized),
				userDir.resolve("src/test/resources").resolve(normalized)
		};

		for (Path candidate : candidates) {
			if (Files.isRegularFile(candidate)) {
				return candidate.toAbsolutePath().normalize();
			}
		}
		return null;
	}

	/**
	 * Copies a bundled classpath resource to destination if destination does not already exist.
	 */
	public static boolean copyBundledIfAbsent(String classpathResource, Path destination) {
		try {
			if (Files.isRegularFile(destination)) {
				return true;
			}
			if (destination.getParent() != null) {
				Files.createDirectories(destination.getParent());
			}
			try (InputStream in = openResource(classpathResource)) {
				Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
				return true;
			}
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * Computes a portable relative path (forward slashes) from reportsDir to targetFile
	 * so HTML reports remain portable across folders/machines.
	 */
	public static String relativeToReportsDir(Path targetFile) {
		try {
			Path reportsDir = getReportsDir().toAbsolutePath().normalize();
			Path target = targetFile.toAbsolutePath().normalize();
			return reportsDir.relativize(target).toString().replace(File.separatorChar, '/');
		} catch (Exception e) {
			return targetFile.toString().replace(File.separatorChar, '/');
		}
	}
}
