package by.bsuir.finexchange.patterns;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Паттерн Singleton: единая точка конфигурации и подключений к PostgreSQL. */
public final class DatabaseConfig {
    private static volatile DatabaseConfig instance;
    private final Properties props = new Properties();

    private DatabaseConfig(String configPath) {
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        } catch (IOException e) {
            props.setProperty("server.port", "8085");
            props.setProperty("server.threadPoolSize", "16");
            props.setProperty("db.url", "jdbc:postgresql://localhost:5432/finexchange");
            props.setProperty("db.user", "postgres");
            props.setProperty("db.password", "postgres");
        }
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            synchronized (DatabaseConfig.class) {
                if (instance == null) {
                    instance = new DatabaseConfig("server.properties");
                }
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }

    public int getServerPort() { return Integer.parseInt(props.getProperty("server.port", "8085")); }
    public int getThreadPoolSize() { return Integer.parseInt(props.getProperty("server.threadPoolSize", "16")); }
    public String getProperty(String key, String def) { return props.getProperty(key, def); }
}
