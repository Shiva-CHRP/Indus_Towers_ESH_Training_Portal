package indus.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Centralized execution logger writing structured entries to both console and
 * logs/automation_<timestamp>.log while redacting credentials (SRS FR-07, NFR-04).
 */
public final class ExecutionLogger {

	private static final Logger FILE_LOGGER = Logger.getLogger("IndusESHAutomation");
	private static final Pattern SECRET_KEY_PATTERN = Pattern.compile(
			"(?i)(password|passwd|secret|otp|token|apikey|api_key|authorization|auth)");
	private static volatile boolean fileInitialized = false;
	private static volatile Path currentLogFile;
	private static FileHandler activeFileHandler;

	static {
		FILE_LOGGER.setUseParentHandlers(false);
		FILE_LOGGER.setLevel(Level.ALL);
	}

	private ExecutionLogger() {
	}

	public static synchronized Path initializeFileLogging() {
		if (fileInitialized && currentLogFile != null) {
			return currentLogFile;
		}
		try {
			Path logsDir = AppPaths.getLogsDir();
			Files.createDirectories(logsDir);
			String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(new Date());
			currentLogFile = logsDir.resolve("automation_" + ts + ".log");

			activeFileHandler = new FileHandler(currentLogFile.toString(), true);
			activeFileHandler.setEncoding("UTF-8");
			activeFileHandler.setFormatter(new Formatter() {
				private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT);

				@Override
				public String format(LogRecord record) {
					StringBuilder sb = new StringBuilder();
					sb.append(df.format(new Date(record.getMillis())))
							.append(" [")
							.append(record.getLevel().getName())
							.append("] ")
							.append(formatMessage(record))
							.append(System.lineSeparator());
					if (record.getThrown() != null) {
						StringWriter sw = new StringWriter();
						record.getThrown().printStackTrace(new PrintWriter(sw));
						sb.append(sanitizeText(sw.toString())).append(System.lineSeparator());
					}
					return sb.toString();
				}
			});
			FILE_LOGGER.addHandler(activeFileHandler);
			fileInitialized = true;
		} catch (IOException e) {
			System.err.println("[WARN] Unable to initialize file logger: " + e.getMessage());
		}
		return currentLogFile;
	}

	public static Path getCurrentLogFile() {
		return currentLogFile;
	}

	public static void info(String message) {
		String clean = sanitizeText(message);
		System.out.println(clean);
		if (fileInitialized) {
			FILE_LOGGER.log(Level.INFO, clean);
		}
	}

	public static void warn(String message) {
		String clean = sanitizeText(message);
		System.out.println("[WARN] " + clean);
		if (fileInitialized) {
			FILE_LOGGER.log(Level.WARNING, clean);
		}
	}

	public static void error(String message) {
		String clean = sanitizeText(message);
		System.err.println("[ERROR] " + clean);
		if (fileInitialized) {
			FILE_LOGGER.log(Level.SEVERE, clean);
		}
	}

	public static void error(String message, Throwable throwable) {
		String clean = sanitizeText(message);
		System.err.println("[ERROR] " + clean);
		if (throwable != null && throwable.getMessage() != null) {
			System.err.println("        Cause: " + sanitizeText(throwable.getMessage()));
		}
		if (fileInitialized) {
			FILE_LOGGER.log(Level.SEVERE, clean, throwable);
		}
	}

	/**
	 * Redacts sensitive values when logging configuration keys/arguments (NFR-04).
	 */
	public static String maskIfSensitive(String key, String value) {
		if (value == null) {
			return null;
		}
		if (key != null && SECRET_KEY_PATTERN.matcher(key).find()) {
			return "********";
		}
		return value;
	}

	/**
	 * Masks inline key=value secret patterns inside arbitrary strings before logging.
	 */
	public static String sanitizeText(String text) {
		if (text == null) {
			return "";
		}
		return text.replaceAll(
				"(?i)((?:password|passwd|secret|otp|token|api[_-]?key)\\s*[=:]\\s*)([^\\s,;\"']+)",
				"$1********");
	}

	public static synchronized void close() {
		if (activeFileHandler != null) {
			try {
				activeFileHandler.flush();
				activeFileHandler.close();
				FILE_LOGGER.removeHandler(activeFileHandler);
			} catch (Exception ignored) {
			}
			activeFileHandler = null;
			fileInitialized = false;
		}
	}
}
