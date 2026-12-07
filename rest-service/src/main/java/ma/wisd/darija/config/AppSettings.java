package ma.wisd.darija.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Reads secrets from the project {@code .env} file so WildFly can start
 * without {@code export GEMINI_API_KEY=...} on the command line.
 */
public final class AppSettings {

    private static final Logger LOGGER = Logger.getLogger(AppSettings.class.getName());
    private static final Map<String, String> DOTENV = loadDotEnv();

    private AppSettings() {
    }

    public static String get(String key, String... fallbacks) {
        String fromEnv = firstNonBlank(DOTENV.get(key), System.getenv(key));
        if (!fromEnv.isBlank()) {
            return fromEnv;
        }
        for (String fallback : fallbacks) {
            if (fallback != null && !fallback.isBlank()) {
                return fallback;
            }
        }
        return "";
    }

    private static Map<String, String> loadDotEnv() {
        Map<String, String> values = new LinkedHashMap<>();
        Path file = findDotEnv();
        if (file == null) {
            LOGGER.warning("No .env file found. Create one at the project root (see .env.example).");
            return values;
        }
        try {
            for (String rawLine : Files.readAllLines(file)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int split = line.indexOf('=');
                String key = line.substring(0, split).trim();
                String value = unquote(line.substring(split + 1).trim());
                if (!key.isEmpty()) {
                    values.put(key, value);
                }
            }
            LOGGER.info("Loaded environment from " + file.toAbsolutePath().normalize());
        } catch (IOException e) {
            LOGGER.warning("Could not read .env: " + e.getMessage());
        }
        return values;
    }

    private static Path findDotEnv() {
        List<Path> candidates = List.of(
                Path.of(".env"),
                Path.of("../.env"),
                Path.of(System.getProperty("user.dir", "."), ".env"),
                Path.of(System.getProperty("user.dir", "."), "..", ".env"),
                Path.of(System.getProperty("user.dir", "."), "..", "..", ".env")
        );
        for (Path candidate : candidates) {
            Path normalized = candidate.toAbsolutePath().normalize();
            if (Files.isRegularFile(normalized)) {
                return normalized;
            }
        }
        return null;
    }

    private static String unquote(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.isBlank() && !value.startsWith("${")) {
                return value;
            }
        }
        return "";
    }
}
