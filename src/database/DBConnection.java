package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class DBConnection {

    // Local .env is optional and ignored by Git; environment variables take priority.
    private static final Map<String, String> LOCAL_SETTINGS = readLocalSettings();
    private static final String URL = settingOrDefault("PLACEPILOT_DB_URL", "jdbc:mysql://localhost:3306/placepilot_db");
    private static final String USER = settingOrDefault("PLACEPILOT_DB_USER", "placepilot_app");
    private static final String PASSWORD = settingOrDefault("PLACEPILOT_DB_PASSWORD", "");

    private static String settingOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            value = LOCAL_SETTINGS.get(name);
        }
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    private static Map<String, String> readLocalSettings() {
        Map<String, String> settings = new HashMap<>();
        Path envFile = Path.of(".env");
        if (!Files.isRegularFile(envFile)) {
            return settings;
        }
        try {
            for (String line : Files.readAllLines(envFile)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                int separator = trimmed.indexOf('=');
                if (separator < 1) continue;
                String key = trimmed.substring(0, separator).trim();
                String value = trimmed.substring(separator + 1).trim();
                if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                settings.put(key, value);
            }
        } catch (IOException e) {
            System.out.println("Could not read local .env file: " + e.getMessage());
        }
        return settings;
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver not found. Add mysql-connector-j.jar in classpath (lib folder).");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            System.out.println("DB Error: " + e.getMessage());
            return false;
        }
    }
}
