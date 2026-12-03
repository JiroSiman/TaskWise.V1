// Services.java
// Contains AuthenticationService and TaskService.
// Keeps all database operations separate from GUI code.
// Demonstrates: ArrayList, Exception Handling, try-catch-finally, PreparedStatement.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import java.util.UUID;

// =====================================================================
// AuthenticationService
// Handles user registration, login, lockout, and account management.
// =====================================================================
class AuthenticationService {

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCKOUT_MINUTES = 5;

    // Validates password strength.
    // Requirements: at least 4 chars, one uppercase, one lowercase, one number, one special character.
    public static boolean isPasswordValid(String password, StringBuilder errorMessage) {
        if (password == null || password.length() < 4) {
            errorMessage.append("Password must be at least 4 characters long.");
            return false;
        }
        if (!password.matches(".*[A-Z].*")) {
            errorMessage.append("Password must contain at least one uppercase letter (A-Z).");
            return false;
        }
        if (!password.matches(".*[a-z].*")) {
            errorMessage.append("Password must contain at least one lowercase letter (a-z).");
            return false;
        }
        if (!password.matches(".*[0-9].*")) {
            errorMessage.append("Password must contain at least one number (0-9).");
            return false;
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            errorMessage.append("Password must contain at least one special character (e.g. ! @ # $ %).");
            return false;
        }
        return true;
    }

    // Registers a new user. Validates input and prevents duplicate usernames.
    // Full name is not required during registration - it can be null.
    public User register(String fullName, String username, String password,
                         String confirmPassword, String recoveryWord) throws Exception {

        // Input validation - username and password required. Full name is optional.
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Username is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new Exception("Password is required.");
        }
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            throw new Exception("Please confirm your password.");
        }
        if (!password.equals(confirmPassword)) {
            throw new Exception("Passwords do not match.");
        }
        String normalizedRecoveryWord = normalizeRecoveryWord(recoveryWord);

        // Validate password strength.
        StringBuilder passwordError = new StringBuilder();
        String safePassword = password.trim();
        if (!isPasswordValid(safePassword, passwordError)) {
            throw new Exception(passwordError.toString());
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            // Full name is optional during registration - treat null as empty string.
            String safeFullName = (fullName == null) ? "" : fullName.trim();
            String safeUsername = username.trim();

            // Prevent duplicate usernames.
            ps = conn.prepareStatement("SELECT id FROM users WHERE username = ?");
            ps.setString(1, safeUsername);
            rs = ps.executeQuery();
            if (rs.next()) {
                throw new Exception("Username already exists. Please choose another.");
            }
            ps.close();

            // Hash the password before saving (simple password security).
            String hashedPassword = DatabaseConnection.hashPassword(safePassword);

            ps = conn.prepareStatement(
                    "INSERT INTO users(full_name, username, password, failed_attempts, lockout_until, recovery_word_hash) " +
                            "VALUES(?, ?, ?, 0, NULL, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, safeFullName);
            ps.setString(2, safeUsername);
            ps.setString(3, hashedPassword);
            ps.setString(4, DatabaseConnection.hashPassword(normalizedRecoveryWord));
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            int newId = 0;
            if (rs.next()) {
                newId = rs.getInt(1);
            }

            return new User(newId, safeFullName, safeUsername, hashedPassword);

        } finally {
            close(rs, ps, conn);
        }
    }

    // Verifies login credentials, checks lockout, and returns the User object.
    public User login(String username, String password) throws Exception {

        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Please enter a username.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new Exception("Please enter a password.");
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            ps = conn.prepareStatement(
                    "SELECT id, full_name, username, password, failed_attempts, lockout_until, age " +
                            "FROM users WHERE username = ?");
            ps.setString(1, username.trim());
            rs = ps.executeQuery();

            // Account not found - username does not exist.
            if (!rs.next()) {
                throw new Exception("Account not found.");
            }

            int id = rs.getInt("id");
            String fullName = rs.getString("full_name");
            String dbPassword = rs.getString("password");
            int failedAttempts = rs.getInt("failed_attempts");
            String lockoutUntil = rs.getString("lockout_until");
            int age = rs.getInt("age");

            // Check whether the account is currently locked.
            if (lockoutUntil != null && !lockoutUntil.isEmpty()) {
                LocalDateTime lockoutTime = LocalDateTime.parse(lockoutUntil);
                if (LocalDateTime.now().isBefore(lockoutTime)) {
                    throw new Exception("Account is temporarily locked. " +
                            "Please try again after " + lockoutTime.toString() + ".");
                } else {
                    // Lockout expired - reset counter and allow login attempt.
                    resetFailedAttempts(conn, id);
                    failedAttempts = 0;
                }
            }

            // Verify the hashed password.
            String inputHash = DatabaseConnection.hashPassword(password.trim());
            if (!inputHash.equals(dbPassword)) {
                // Increment failed attempts.
                failedAttempts++;

                if (failedAttempts >= MAX_ATTEMPTS) {
                    // Third consecutive failure - lock account for 5 minutes.
                    LocalDateTime lockout = LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES);
                    updateLockout(conn, id, failedAttempts, lockout);
                    throw new Exception("Account locked for 5 minutes due to too many failed login attempts.");
                } else {
                    updateFailedAttempts(conn, id, failedAttempts);
                    throw new Exception("Invalid username or password. Attempt " +
                            failedAttempts + " of " + MAX_ATTEMPTS + ".");
                }
            }

            // Successful login - reset failed attempts and lockout.
            resetFailedAttempts(conn, id);

            return new User(id, (fullName == null ? "" : fullName), username.trim(), dbPassword,
                    age);

        } finally {
            close(rs, ps, conn);
        }
    }

    // Retrieves a user by ID from the database.
    public User getUserById(int id) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "SELECT id, full_name, username, password, age FROM users WHERE id = ?");
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getInt("age"));
            }
            return null;
        } finally {
            close(rs, ps, conn);
        }
    }

    // Updates a user's full name, username, and age.
    public void updateUser(int id, String fullName, String username, int age) throws Exception {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new Exception("Full name is required.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Username is required.");
        }
        if (age < 1 || age > 120) {
            throw new Exception("Age must be between 1 and 120.");
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            // Check for duplicate username (excluding current user).
            ps = conn.prepareStatement("SELECT id FROM users WHERE username = ? AND id != ?");
            ps.setString(1, username.trim());
            ps.setInt(2, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                throw new Exception("Username already exists. Please choose another.");
            }
            ps.close();

            ps = conn.prepareStatement(
                    "UPDATE users SET full_name = ?, username = ?, age = ? WHERE id = ?");
            ps.setString(1, fullName.trim());
            ps.setString(2, username.trim());
            ps.setInt(3, age);
            ps.setInt(4, id);
            ps.executeUpdate();
        } finally {
            close(rs, ps, conn);
        }
    }

    // Preserves the existing account-update entry point for callers that do not edit age.
    public void updateUser(int id, String fullName, String username) throws Exception {
        User user = getUserById(id);
        if (user == null) {
            throw new Exception("Account not found.");
        }
        updateUser(id, fullName, username, user.getAge());
    }

    // Changes a user's password.
    public void changePassword(int id, String newPassword) throws Exception {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new Exception("New password is required.");
        }
        StringBuilder error = new StringBuilder();
        if (!isPasswordValid(newPassword.trim(), error)) {
            throw new Exception(error.toString());
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            String hashedPassword = DatabaseConnection.hashPassword(newPassword.trim());
            ps = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?");
            ps.setString(1, hashedPassword);
            ps.setInt(2, id);
            ps.executeUpdate();
        } finally {
            close(null, ps, conn);
        }
    }

    public void changePassword(int id, String currentPassword, String newPassword,
                               String confirmPassword) throws Exception {
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            throw new Exception("Current password is required.");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new Exception("New password is required.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new Exception("New passwords do not match.");
        }
        User user = getUserById(id);
        if (user == null) {
            throw new Exception("Account not found.");
        }
        if (!DatabaseConnection.hashPassword(currentPassword.trim()).equals(user.getPassword())) {
            throw new Exception("Current password is incorrect.");
        }
        changePassword(id, newPassword);
    }

    public void verifyRecoveryWord(String username, String recoveryWord) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Please enter your username.");
        }
        String normalizedRecoveryWord = normalizeRecoveryWord(recoveryWord);

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "SELECT recovery_word_hash FROM users WHERE username = ?");
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            if (!rs.next()) {
                throw new Exception("Account not found.");
            }
            String recoveryHash = rs.getString("recovery_word_hash");
            if (recoveryHash == null || recoveryHash.trim().isEmpty()) {
                throw new Exception("Password recovery is not set up for this account.");
            }
            if (!DatabaseConnection.hashPassword(normalizedRecoveryWord).equals(recoveryHash)) {
                throw new Exception("Favorite word does not match.");
            }
        } finally {
            close(rs, ps, conn);
        }
    }

    public void resetPassword(String username, String recoveryWord, String newPassword,
                              String confirmPassword) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Please enter your username.");
        }
        String normalizedRecoveryWord = normalizeRecoveryWord(recoveryWord);
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new Exception("New password is required.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new Exception("New passwords do not match.");
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "SELECT id, recovery_word_hash FROM users WHERE username = ?");
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            if (!rs.next()) {
                throw new Exception("Account not found.");
            }
            String recoveryHash = rs.getString("recovery_word_hash");
            int userId = rs.getInt("id");
            if (recoveryHash == null || recoveryHash.trim().isEmpty()) {
                throw new Exception("Password recovery is not set up for this account.");
            }
            if (!DatabaseConnection.hashPassword(normalizedRecoveryWord).equals(recoveryHash)) {
                throw new Exception("Favorite word does not match.");
            }
            rs.close();
            ps.close();
            rs = null;
            ps = null;
            conn.close();
            conn = null;
            changePassword(userId, newPassword);
        } finally {
            close(rs, ps, conn);
        }
    }

    private String normalizeRecoveryWord(String recoveryWord) throws Exception {
        if (recoveryWord == null || recoveryWord.trim().isEmpty()) {
            throw new Exception("Favorite word is required.");
        }
        String normalized = recoveryWord.trim();
        if (normalized.matches(".*\\s+.*")) {
            throw new Exception("Favorite word must be one word only.");
        }
        return normalized.toLowerCase(Locale.ROOT);
    }

    // Resets failed_attempts and lockout_until after successful login or lockout expiry.
    private void resetFailedAttempts(Connection conn, int id) throws Exception {
        PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET failed_attempts = 0, lockout_until = NULL WHERE id = ?");
        ps.setInt(1, id);
        ps.executeUpdate();
        ps.close();
    }

    // Updates only the failed_attempts column.
    private void updateFailedAttempts(Connection conn, int id, int failedAttempts) throws Exception {
        PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET failed_attempts = ? WHERE id = ?");
        ps.setInt(1, failedAttempts);
        ps.setInt(2, id);
        ps.executeUpdate();
        ps.close();
    }

    // Updates failed_attempts and sets the lockout_until timestamp.
    private void updateLockout(Connection conn, int id, int failedAttempts,
                               LocalDateTime lockout) throws Exception {
        PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET failed_attempts = ?, lockout_until = ? WHERE id = ?");
        ps.setInt(1, failedAttempts);
        ps.setString(2, lockout.toString());
        ps.setInt(3, id);
        ps.executeUpdate();
        ps.close();
    }

    // Helper to close JDBC resources.
    private void close(ResultSet rs, PreparedStatement ps, Connection conn) {
        try {
            if (rs != null) rs.close();
        } catch (Exception e) { /* ignore */ }
        try {
            if (ps != null) ps.close();
        } catch (Exception e) { /* ignore */ }
        try {
            if (conn != null) conn.close();
        } catch (Exception e) { /* ignore */ }
    }
}

// =====================================================================
// TaskService
// Handles task CRUD, assignment, sorting by deadline, and invitation codes.
// =====================================================================
class TaskService {

    // Generates a unique invitation code for tasks.
    public String generateInvitationCode() {
        return "TW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Retrieves all tasks assigned to or created by a user, sorted by earliest deadline first.
    public ArrayList<Task> getTasksByUser(int userId) throws Exception {
        ArrayList<Task> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "SELECT * FROM tasks WHERE assigned_user_id = ? OR created_by = ? ORDER BY id DESC");
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapTask(rs));
            }
        } finally {
            close(rs, ps, conn);
        }
        // Sort tasks by earliest deadline first.
        sortTasksByDeadline(list);
        return list;
    }

    // Adds a new task.
    public void addTask(Task task) throws Exception {
        if (task.getTaskName() == null || task.getTaskName().trim().isEmpty()) {
            throw new Exception("Task name is required.");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "INSERT INTO tasks(assigned_user_id, task_name, description, priority, " +
                            "status, deadline, invitation_code, created_by) " +
                            "VALUES(?, ?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, task.getAssignedUserId());
            ps.setString(2, task.getTaskName().trim());
            ps.setString(3, task.getDescription() == null ? "" : task.getDescription().trim());
            ps.setString(4, task.getPriority() == null ? "Medium" : task.getPriority().trim());
            ps.setString(5, task.getStatus() == null ? "Pending" : task.getStatus().trim());
            ps.setString(6, task.getDeadline() == null ? "" : task.getDeadline().trim());
            ps.setString(7, task.getInvitationCode());
            ps.setInt(8, task.getCreatedBy());
            ps.executeUpdate();
        } finally {
            close(null, ps, conn);
        }
    }

    // Updates an existing task.
    public void updateTask(Task task) throws Exception {
        if (task.getTaskName() == null || task.getTaskName().trim().isEmpty()) {
            throw new Exception("Task name is required.");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "UPDATE tasks SET assigned_user_id = ?, task_name = ?, description = ?, " +
                            "priority = ?, status = ?, deadline = ? WHERE id = ?");
            ps.setInt(1, task.getAssignedUserId());
            ps.setString(2, task.getTaskName().trim());
            ps.setString(3, task.getDescription() == null ? "" : task.getDescription().trim());
            ps.setString(4, task.getPriority() == null ? "Medium" : task.getPriority().trim());
            ps.setString(5, task.getStatus() == null ? "Pending" : task.getStatus().trim());
            ps.setString(6, task.getDeadline() == null ? "" : task.getDeadline().trim());
            ps.setInt(7, task.getId());
            ps.executeUpdate();
        } finally {
            close(null, ps, conn);
        }
    }

    // Updates only the task status (used by assigned users).
    public void updateTaskStatus(int taskId, String status) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement("UPDATE tasks SET status = ? WHERE id = ?");
            ps.setString(1, status == null ? "Pending" : status.trim());
            ps.setInt(2, taskId);
            ps.executeUpdate();
        } finally {
            close(null, ps, conn);
        }
    }

    // Deletes a task (only its creator or assigned user).
    public void deleteTask(int taskId, int userId) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            ps = conn.prepareStatement(
                    "SELECT created_by, assigned_user_id FROM tasks WHERE id = ?");
            ps.setInt(1, taskId);
            rs = ps.executeQuery();
            if (!rs.next()) {
                throw new Exception("Task not found.");
            }
            int createdBy = rs.getInt("created_by");
            int assignedUserId = rs.getInt("assigned_user_id");
            ps.close();

            if (createdBy != userId && assignedUserId != userId) {
                throw new Exception("You are not authorized to delete this task.");
            }

            ps = conn.prepareStatement("DELETE FROM tasks WHERE id = ?");
            ps.setInt(1, taskId);
            ps.executeUpdate();
        } finally {
            close(rs, ps, conn);
        }
    }

    // Assigns a task to a user using its invitation code.
    public void joinTask(String invitationCode, int userId) throws Exception {
        if (invitationCode == null || invitationCode.trim().isEmpty()) {
            throw new Exception("Invitation code is required.");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();

            ps = conn.prepareStatement(
                    "SELECT id, assigned_user_id FROM tasks WHERE invitation_code = ?");
            ps.setString(1, invitationCode.trim());
            rs = ps.executeQuery();
            if (!rs.next()) {
                throw new Exception("Invalid invitation code.");
            }
            int taskId = rs.getInt("id");
            int assignedTo = rs.getInt("assigned_user_id");
            ps.close();

            if (assignedTo == userId) {
                throw new Exception("This task is already assigned to you.");
            }

            ps = conn.prepareStatement("UPDATE tasks SET assigned_user_id = ? WHERE id = ?");
            ps.setInt(1, userId);
            ps.setInt(2, taskId);
            ps.executeUpdate();
        } finally {
            close(rs, ps, conn);
        }
    }

    // Counts tasks by status for a user.
    public int getTaskCountByStatus(int userId, String status) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM tasks WHERE (assigned_user_id = ? OR created_by = ?) AND status = ?");
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setString(3, status);
            rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        } finally {
            close(rs, ps, conn);
        }
    }

    // Total task count for a user.
    public int getTaskCount(int userId) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM tasks WHERE assigned_user_id = ? OR created_by = ?");
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        } finally {
            close(rs, ps, conn);
        }
    }

    // Sorts tasks by earliest deadline first using LocalDate for proper date comparison.
    // Tasks without deadline appear after tasks with valid deadlines.
    private void sortTasksByDeadline(ArrayList<Task> tasks) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Collections.sort(tasks, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                String d1 = t1.getDeadline();
                String d2 = t2.getDeadline();

                boolean hasD1 = d1 != null && !d1.isEmpty();
                boolean hasD2 = d2 != null && !d2.isEmpty();

                if (!hasD1 && !hasD2) {
                    return 0;
                }
                if (!hasD1) {
                    return 1; // no deadline goes last
                }
                if (!hasD2) {
                    return -1;
                }

                try {
                    LocalDate date1 = LocalDate.parse(d1.substring(0, 10), formatter);
                    LocalDate date2 = LocalDate.parse(d2.substring(0, 10), formatter);
                    int dateCompare = date1.compareTo(date2);
                    if (dateCompare == 0 && d1.length() >= 16 && d2.length() >= 16) {
                        dateCompare = d1.substring(11, 16).compareTo(d2.substring(11, 16));
                    }
                    if (dateCompare != 0) {
                        return dateCompare;
                    }
                    // Same deadline: sort by priority (High first, then Medium, then Low)
                    return comparePriority(t1.getPriority(), t2.getPriority());
                } catch (Exception e) {
                    return 0;
                }
            }

            private int comparePriority(String p1, String p2) {
                int rank1 = getPriorityRank(p1);
                int rank2 = getPriorityRank(p2);
                return Integer.compare(rank1, rank2);
            }

            private int getPriorityRank(String priority) {
                if (priority == null) return 3;
                switch (priority.toLowerCase()) {
                    case "high": return 0;
                    case "medium": return 1;
                    case "low": return 2;
                    default: return 3;
                }
            }
        });
    }

    // Maps a ResultSet row to a Task object.
    private Task mapTask(ResultSet rs) throws Exception {
        return new Task(
                rs.getInt("id"),
                rs.getInt("assigned_user_id"),
                rs.getString("task_name"),
                rs.getString("description"),
                rs.getString("priority"),
                rs.getString("status"),
                rs.getString("deadline"),
                rs.getString("invitation_code"),
                rs.getInt("created_by"));
    }

    private void close(ResultSet rs, PreparedStatement ps, Connection conn) {
        try {
            if (rs != null) rs.close();
        } catch (Exception e) { /* ignore */ }
        try {
            if (ps != null) ps.close();
        } catch (Exception e) { /* ignore */ }
        try {
            if (conn != null) conn.close();
        } catch (Exception e) { /* ignore */ }
    }
}
