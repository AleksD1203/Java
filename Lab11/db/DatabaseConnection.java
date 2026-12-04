package db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {
    private static final String PROPERTIES_FILE = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection() {
        Properties props = loadProperties();
        this.url = props.getProperty("db.url", "").trim();
        this.user = props.getProperty("db.user", "").trim();
        this.password = props.getProperty("db.password", "").trim();

        if (this.url.isEmpty()) {
            throw new IllegalStateException("Missing 'db.url' in " + PROPERTIES_FILE);
        }
    }

    public Connection getConnection() throws SQLException {
        Connection connection = user.isEmpty()
                ? DriverManager.getConnection(url)
                : DriverManager.getConnection(url, user, password);

        if (url.startsWith("jdbc:sqlite:")) {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }
        return connection;
    }

    public String getUrl() {
        return url;
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
                return props;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + PROPERTIES_FILE + " from classpath", e);
        }

        Path fallback = Path.of("resources", PROPERTIES_FILE);
        try (InputStream in = Files.newInputStream(fallback)) {
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Could not find " + PROPERTIES_FILE + " in classpath or " + fallback, e);
        }
    }
}