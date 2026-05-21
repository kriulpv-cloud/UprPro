package com.detask.db;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages PostgreSQL database connection.
 * Falls back to embedded H2 only if PostgreSQL is unreachable.
 */
public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());

    // PostgreSQL connection settings
    private static final String PG_URL  = "jdbc:postgresql://localhost:5432/detask";
    private static final String PG_USER = "postgres";
    private static final String PG_PASS = "postgres";

    private static Connection connection;
    private static boolean usingEmbedded = false;

    private DatabaseManager() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Connection check failed, reconnecting...", e);
            connect();
        }
        return connection;
    }

    private static void connect() {
        // Primary: PostgreSQL
        try {
            Class.forName("org.postgresql.Driver");
            // Явно указываем UTF-8 для соединения
            java.util.Properties props = new java.util.Properties();
            props.setProperty("user", PG_USER);
            props.setProperty("password", PG_PASS);
            props.setProperty("characterEncoding", "UTF-8");
            props.setProperty("useUnicode", "true");
            connection = DriverManager.getConnection(PG_URL, props);
            connection.setAutoCommit(true);
            // Принудительно устанавливаем кодировку сессии
            try (Statement st = connection.createStatement()) {
                st.execute("SET client_encoding = 'UTF8'");
            }
            usingEmbedded = false;
            LOGGER.info("Connected to PostgreSQL: " + PG_URL);
            ensureSchema();
            return;
        } catch (Exception e) {
            LOGGER.warning("PostgreSQL unavailable (" + e.getMessage() + "), falling back to H2...");
        }

        // Fallback: H2 embedded
        try {
            Class.forName("org.h2.Driver");
            connection = DriverManager.getConnection(
                    "jdbc:h2:./detask_data;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
            connection.setAutoCommit(true);
            usingEmbedded = true;
            LOGGER.info("Connected to H2 embedded database (fallback)");
            ensureSchema();
        } catch (Exception e) {
            LOGGER.severe("Cannot connect to any database: " + e.getMessage());
            throw new RuntimeException(
                    "Cannot connect to database.\n" +
                    "Make sure PostgreSQL is running on localhost:5432\n" +
                    "Database: detask, User: postgres", e);
        }
    }

    public static boolean isUsingEmbedded() {
        return usingEmbedded;
    }

    /**
     * Creates tables and seeds default data if they don't exist yet.
     * For PostgreSQL the schema is already applied via db/init.sql,
     * but this ensures the app works even on a fresh DB.
     */
    private static void ensureSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {
            if (usingEmbedded) {
                // H2 uses IDENTITY instead of SERIAL
                st.execute("CREATE TABLE IF NOT EXISTS status (" +
                        "id IDENTITY PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE)");
                st.execute("CREATE TABLE IF NOT EXISTS team (" +
                        "id IDENTITY PRIMARY KEY, name VARCHAR(200) NOT NULL UNIQUE)");
                st.execute("CREATE TABLE IF NOT EXISTS member (" +
                        "id IDENTITY PRIMARY KEY, name VARCHAR(200), " +
                        "email VARCHAR(200) NOT NULL UNIQUE, role VARCHAR(100) NOT NULL, " +
                        "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE, " +
                        "password VARCHAR(200))");
                st.execute("CREATE TABLE IF NOT EXISTS task (" +
                        "id IDENTITY PRIMARY KEY, name VARCHAR(300) NOT NULL, " +
                        "description VARCHAR(4000), creation_date DATE NOT NULL, " +
                        "end_date DATE, assigner VARCHAR(200), " +
                        "status_id INTEGER REFERENCES status(id), " +
                        "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE)");
                st.execute("CREATE TABLE IF NOT EXISTS report (" +
                        "id IDENTITY PRIMARY KEY, " +
                        "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE, " +
                        "sprint VARCHAR(100), member_email VARCHAR(200), " +
                        "resolved_task INTEGER DEFAULT 0, in_progress INTEGER DEFAULT 0)");
                seedStatuses(st, true);
            } else {
                // PostgreSQL — tables already created by init.sql, just ensure statuses exist
                st.execute("CREATE TABLE IF NOT EXISTS status (" +
                        "id SERIAL PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE)");
                st.execute("CREATE TABLE IF NOT EXISTS team (" +
                        "id SERIAL PRIMARY KEY, name VARCHAR(200) NOT NULL UNIQUE)");
                st.execute("CREATE TABLE IF NOT EXISTS member (" +
                        "id SERIAL PRIMARY KEY, name VARCHAR(200), " +
                        "email VARCHAR(200) NOT NULL UNIQUE, role VARCHAR(100) NOT NULL, " +
                        "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE, " +
                        "password VARCHAR(200))");
                st.execute("CREATE TABLE IF NOT EXISTS task (" +
                        "id SERIAL PRIMARY KEY, name VARCHAR(300) NOT NULL, " +
                        "description TEXT, creation_date DATE NOT NULL, " +
                        "end_date DATE, assigner VARCHAR(200), " +
                        "status_id INTEGER REFERENCES status(id), " +
                        "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE)");
                st.execute("CREATE TABLE IF NOT EXISTS report (" +
                        "id SERIAL PRIMARY KEY, " +
                        "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE, " +
                        "sprint VARCHAR(100), member_email VARCHAR(200), " +
                        "resolved_task INTEGER DEFAULT 0, in_progress INTEGER DEFAULT 0)");
                seedStatuses(st, false);
            }
        }
    }

    private static void seedStatuses(Statement st, boolean h2) throws SQLException {
        String[] defaults = {
            "\u0421\u043e\u0437\u0434\u0430\u043d\u043e",           // Создано
            "\u0412 \u0440\u0430\u0431\u043e\u0442\u0435",          // В работе
            "\u0412\u044b\u043f\u043e\u043b\u043d\u0435\u043d\u043e", // Выполнено
            "\u0422\u0440\u0435\u0431\u0443\u0435\u0442 \u0430\u043d\u0430\u043b\u0438\u0437\u0430", // Требует анализа
            "\u041d\u0430 \u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0435", // На проверке
            "\u041e\u0442\u043b\u043e\u0436\u0435\u043d\u043e"      // Отложено
        };
        Connection conn = st.getConnection();
        String sql = h2
            ? "MERGE INTO status (name) KEY(name) VALUES (?)"
            : "INSERT INTO status (name) VALUES (?) ON CONFLICT (name) DO NOTHING";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String name : defaults) {
                try {
                    ps.setString(1, name);
                    ps.executeUpdate();
                } catch (SQLException ignored) {}
            }
        }
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOGGER.info("Database connection closed.");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error closing connection", e);
        }
    }
}
