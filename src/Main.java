// Main.java
// Entry point of the TaskWise application.
// Initializes the database and launches the login screen.

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Initialize the SQLite database and create tables if they do not exist.
        DatabaseConnection.initDatabase();

        // Launch the login screen on the Event Dispatch Thread.
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
