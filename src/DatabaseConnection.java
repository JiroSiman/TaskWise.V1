// DatabaseConnection.java
// Handles SQLite database connection, table creation, and password hashing.
// Demonstrates: Exception Handling (try-catch-finally), JDBC.

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.File;

public class DatabaseConnection {

    // JDBC URL for SQLite. Database file stored in "database" folder.
    private static final String DB_URL = "jdbc:sqlite:database/taskwise.db";

    // Establishes and returns a connection to the SQLite database.
    public static Connection getConnection() throws Exception {
        // Force-load the SQLite JDBC driver so the driver manager can find it.
        Class.forName("org.sqlite.JDBC");
        return DriverManager.getConnection(DB_URL);
    }

    // Automatically creates the database folder, database file, and required tables if they do not exist.
    public static void initDatabase() {
        // Ensure the database folder exists.
        File dbDir = new File("database");
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }

        Connection conn = null;
        Statement stmt = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            stmt = conn.createStatement();

            // Table 1: users
            // Columns: account details, hashed password, and login lockout state.
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "full_name TEXT NOT NULL, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "failed_attempts INTEGER DEFAULT 0, " +
                    "lockout_until TEXT, " +
                    "age INTEGER NOT NULL DEFAULT 0, " +
                    "recovery_word_hash TEXT)");
            if (!columnExists(conn, "users", "age")) {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN age INTEGER NOT NULL DEFAULT 0");
            }
            if (!columnExists(conn, "users", "recovery_word_hash")) {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN recovery_word_hash TEXT");
            }

            // Tasks are standalone records; existing task rows are migrated below.
            if (!tableExists(conn, "tasks")) {
                createTasksTable(stmt, "tasks");
            } else if (columnExists(conn, "tasks", "project_id")) {
                migrateTasksWithoutProjects(stmt);
            }

            conn.commit();
            System.out.println("Database and tables initialized successfully.");

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close resources in finally block.
            try {
                if (stmt != null) stmt.close();
            } catch (Exception e) { /* ignore */ }
            try {
                if (conn != null) conn.close();
            } catch (Exception e) { /* ignore */ }
        }
    }

    private static void createTasksTable(Statement stmt, String tableName) throws Exception {
        stmt.executeUpdate("CREATE TABLE " + tableName + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "assigned_user_id INTEGER, " +
                    "task_name TEXT NOT NULL, " +
                    "description TEXT, " +
                    "priority TEXT, " +
                    "status TEXT, " +
                    "deadline TEXT, " +
                    "invitation_code TEXT UNIQUE, " +
                    "created_by INTEGER, " +
                    "FOREIGN KEY(assigned_user_id) REFERENCES users(id), " +
                    "FOREIGN KEY(created_by) REFERENCES users(id))");
    }

    private static boolean tableExists(Connection conn, String tableName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(
                    "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?");
            ps.setString(1, tableName);
            rs = ps.executeQuery();
            return rs.next();
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) throws Exception {
        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery("PRAGMA table_info(" + tableName + ")");
            while (rs.next()) {
                if (columnName.equalsIgnoreCase(rs.getString("name"))) return true;
            }
            return false;
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        }
    }

    private static void migrateTasksWithoutProjects(Statement stmt) throws Exception {
        createTasksTable(stmt, "tasks_without_projects");
        stmt.executeUpdate("INSERT INTO tasks_without_projects " +
                "(id, assigned_user_id, task_name, description, priority, status, deadline, invitation_code, created_by) " +
                "SELECT id, assigned_user_id, task_name, description, priority, status, deadline, invitation_code, created_by " +
                "FROM tasks");
        stmt.executeUpdate("DROP TABLE tasks");
        stmt.executeUpdate("ALTER TABLE tasks_without_projects RENAME TO tasks");
    }

    // Hashes a plain-text password using SHA-256.
    // Keeps password security simple and understandable.
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is always available in Java; this is just a safety catch.
            return password;
        }
    }
}
