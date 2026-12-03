import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class PasswordRecoveryDialog extends JDialog {

    private static final Color PURPLE = new Color(112, 66, 197);
    private static final Color TEXT = new Color(40, 32, 58);
    private static final Color MUTED = new Color(135, 128, 148);

    private final AuthenticationService authService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JTextField usernameField = new JTextField();
    private final JTextField recoveryWordField = new JTextField();
    private final JPasswordField newPasswordField = new JPasswordField();
    private final JPasswordField confirmPasswordField = new JPasswordField();
    private final JLabel messageLabel = new JLabel(" ");
    private String verifiedUsername;

    public PasswordRecoveryDialog(LoginFrame owner, AuthenticationService authService) {
        super(owner, "Forgot Password", true);
        this.authService = authService;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(440, 410);
        setResizable(false);
        setLocationRelativeTo(owner);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(new Color(247, 246, 251));
        content.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("Reset your password", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(TEXT);
        JLabel description = new JLabel(
                "Verify your favorite word to continue.", SwingConstants.CENTER);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(MUTED);

        JPanel headingPanel = new JPanel(new BorderLayout(0, 5));
        headingPanel.setOpaque(false);
        headingPanel.add(heading, BorderLayout.NORTH);
        headingPanel.add(description, BorderLayout.SOUTH);

        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageLabel.setForeground(new Color(198, 40, 40));
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        cardPanel.setOpaque(false);
        cardPanel.add(createVerificationPanel(), "verify");
        cardPanel.add(createNewPasswordPanel(), "password");

        content.add(headingPanel, BorderLayout.NORTH);
        content.add(cardPanel, BorderLayout.CENTER);
        content.add(messageLabel, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private JPanel createVerificationPanel() {
        JPanel panel = createFormPanel();
        addField(panel, "Username", usernameField, 0);
        addField(panel, "Favorite Word", recoveryWordField, 1);
        JButton verifyButton = createButton("Verify");
        GridBagConstraints buttonConstraints = constraints(4);
        buttonConstraints.insets = new Insets(14, 0, 0, 0);
        panel.add(verifyButton, buttonConstraints);
        verifyButton.addActionListener(e -> verifyRecoveryWord());
        recoveryWordField.addActionListener(e -> verifyRecoveryWord());
        return panel;
    }

    private JPanel createNewPasswordPanel() {
        JPanel panel = createFormPanel();
        addField(panel, "New Password", newPasswordField, 0);
        addField(panel, "Confirm New Password", confirmPasswordField, 1);
        JButton resetButton = createButton("Change Password");
        GridBagConstraints buttonConstraints = constraints(4);
        buttonConstraints.insets = new Insets(14, 0, 0, 0);
        panel.add(resetButton, buttonConstraints);
        resetButton.addActionListener(e -> resetPassword());
        confirmPasswordField.addActionListener(e -> resetPassword());
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        return panel;
    }

    private void addField(JPanel panel, String labelText, JComponent field, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT);
        GridBagConstraints labelConstraints = constraints(row * 2);
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(row == 0 ? 0 : 11, 0, 5, 0);
        panel.add(label, labelConstraints);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(340, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 226, 239)),
                new EmptyBorder(8, 10, 8, 10)));
        GridBagConstraints fieldConstraints = constraints(row * 2 + 1);
        panel.add(field, fieldConstraints);
    }

    private GridBagConstraints constraints(int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.CENTER;
        return constraints;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(PURPLE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(340, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    private void verifyRecoveryWord() {
        messageLabel.setText(" ");
        try {
            verifiedUsername = usernameField.getText().trim();
            authService.verifyRecoveryWord(verifiedUsername, recoveryWordField.getText());
            cardLayout.show(cardPanel, "password");
            newPasswordField.requestFocusInWindow();
        } catch (Exception ex) {
            messageLabel.setText(ex.getMessage() == null
                    ? "Unable to verify your information. Please try again."
                    : ex.getMessage());
        }
    }

    private void resetPassword() {
        messageLabel.setText(" ");
        try {
            authService.resetPassword(
                    verifiedUsername,
                    recoveryWordField.getText(),
                    new String(newPasswordField.getPassword()),
                    new String(confirmPasswordField.getPassword()));
            JOptionPane.showMessageDialog(
                    this,
                    "Your password has been changed. Please sign in.",
                    "Password Changed",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            messageLabel.setText(ex.getMessage() == null
                    ? "Unable to change your password. Please try again."
                    : ex.getMessage());
        }
    }
}
