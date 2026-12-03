// RegisterFrame.java
// Registration screen for TaskWise.
// Collects account credentials and a recovery word.

import javax.swing.BoxLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RegisterFrame extends JFrame {

    private static final Color SLATE_NAVY = new Color(0x24164A);
    private static final Color PURPLE_ACCENT = new Color(0x7042C5);
    private static final Color LIGHT_BG = new Color(0xF7F5FC);
    private static final Color WHITE = new Color(0xFFFFFF);
    private static final Color MUTED_SLATE = new Color(0x746B86);
    private static final Color DANGER_RED = new Color(0xE5484D);

    private AuthenticationService authService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField recoveryWordField;
    private JLabel messageLabel;
    private int formRow = 0;

    private static final Dimension FIELD_SIZE = new Dimension(350, 44);

    public RegisterFrame() {
        authService = new AuthenticationService();

        setTitle("TaskWise - Create Account");
        setSize(480, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        mainPanel.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBackground(LIGHT_BG);
        brandPanel.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel brandLabel = new JLabel("TaskWise", SwingConstants.CENTER);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        brandLabel.setForeground(SLATE_NAVY);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Create your account", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(MUTED_SLATE);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(brandLabel);
        brandPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        brandPanel.add(subLabel);

        // Registration card uses GridBagLayout to keep every field aligned.
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(WHITE);
        card.setBorder(new EmptyBorder(20, 0, 20, 0));
        card.setPreferredSize(new Dimension(398, 680));
        card.setMinimumSize(new Dimension(398, 680));
        card.setMaximumSize(new Dimension(398, 680));

        JLabel title = new JLabel("Create Your Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(SLATE_NAVY);
        addCardComponent(card, title, 0, 14, GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER);

        messageLabel = new JLabel(" ", SwingConstants.LEFT);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        messageLabel.setForeground(DANGER_RED);
        addCardComponent(card, messageLabel, 0, 4, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);

        usernameField = new JTextField();
        addField(card, "Username", usernameField);

        passwordField = new JPasswordField();
        addField(card, "Password", passwordField);

        JLabel requirementsLabel = new JLabel(
                "<html><b style='color:#DC2626;'>Password Requirements:</b><br>" +
                "&bull; At least 4 characters<br>" +
                "&bull; One uppercase and one lowercase letter<br>" +
                "&bull; One number and one special character</html>");
        requirementsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        requirementsLabel.setForeground(MUTED_SLATE);
        addCardComponent(card, requirementsLabel, 0, 8,
                GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);

        recoveryWordField = new JTextField();
        addField(card, "Favorite Word (one word)", recoveryWordField);

        confirmPasswordField = new JPasswordField();
        addField(card, "Confirm Password", confirmPasswordField);

        JButton registerButton = new JButton("Create Account");
        stylePrimaryButton(registerButton);
        addCardComponent(card, registerButton, 2, 8,
                GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER);

        JButton loginLink = new JButton("Already have an account? Sign In");
        styleLinkButton(loginLink);
        addCardComponent(card, loginLink, 0, 0,
                GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER);

        confirmPasswordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegister();
            }
        });

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegister();
            }
        });

        loginLink.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(LIGHT_BG);
        centerWrapper.add(card);

        mainPanel.add(brandPanel, BorderLayout.NORTH);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void addField(JPanel card, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(SLATE_NAVY);
        label.setHorizontalAlignment(SwingConstants.LEFT);

        styleInputField(field);

        addCardComponent(card, label, 0, 5,
                GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
        addCardComponent(card, field, 0, 9,
                GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST);
    }

    private void addCardComponent(JPanel card, Component component,
                                  int top, int bottom, int fill, int anchor) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = formRow++;
        gbc.weightx = 1.0;
        gbc.fill = fill;
        gbc.anchor = anchor;
        gbc.insets = new Insets(top, 24, bottom, 24);
        card.add(component, gbc);
    }

    private void styleInputField(JComponent field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(FIELD_SIZE);
        field.setMinimumSize(FIELD_SIZE);
        field.setMaximumSize(FIELD_SIZE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5DDF8)),
                new EmptyBorder(10, 12, 10, 12)));
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(PURPLE_ACCENT);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(350, 44));
        button.setMinimumSize(new Dimension(350, 44));
        button.setMaximumSize(new Dimension(350, 44));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(0x7042C5));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PURPLE_ACCENT);
            }
        });
    }

    private void styleLinkButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setBackground(WHITE);
        button.setForeground(PURPLE_ACCENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(350, 34));
        button.setMinimumSize(new Dimension(350, 34));
        button.setMaximumSize(new Dimension(350, 34));
    }

    private void performRegister() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String recoveryWord = recoveryWordField.getText();
        messageLabel.setText(" ");

        if (username == null) {
            username = "";
        }
        if (password == null) {
            password = "";
        }
        if (confirmPassword == null) {
            confirmPassword = "";
        }

        username = username.trim();
        password = password.trim();
        confirmPassword = confirmPassword.trim();

        try {
            authService.register("", username, password, confirmPassword, recoveryWord);
            JOptionPane.showMessageDialog(this,
                    "Account created successfully! Please log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            new LoginFrame().setVisible(true);
            dispose();
        } catch (Exception ex) {
            messageLabel.setText(ex.getMessage() == null
                    ? "Please check your information and try again."
                    : ex.getMessage());
        }
    }
}
