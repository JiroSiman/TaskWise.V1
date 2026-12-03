
import javax.swing.BoxLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {

    private static final Color PURPLE = new Color(112, 66, 197);
    private static final Color DARK_PURPLE = new Color(42, 25, 79);
    private static final Color LIGHT_BG = new Color(247, 246, 251);
    private static final Color TEXT = new Color(40, 32, 58);
    private static final Color MUTED = new Color(135, 128, 148);

    private AuthenticationService authService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;

    public LoginFrame() {
        authService = new AuthenticationService();

        setTitle("TaskWise | Sign In");
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
    }

    private void initUI() {

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(LIGHT_BG);

        mainPanel.add(createBrandPanel());
        mainPanel.add(createLoginPanel());

        add(mainPanel);
    }

    private JPanel createBrandPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(40, 45, 35, 45));

        panel.setBackground(DARK_PURPLE);

        JLabel logo = new JLabel("TW");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(new Color(255, 255, 255, 45));
        logo.setPreferredSize(new Dimension(48, 48));
        logo.setMaximumSize(new Dimension(48, 48));

        JLabel brand = new JLabel("TaskWise");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 23));
        brand.setForeground(Color.WHITE);

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(logo);
        brandRow.add(brand);

        JLabel tagline = new JLabel("MAKE SPACE FOR WHAT MATTERS");
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 9));
        tagline.setForeground(new Color(205, 190, 235));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(
                "<html>Make every day<br>count.</html>"
        );
        heading.setFont(new Font("Segoe UI", Font.BOLD, 37));
        heading.setForeground(Color.WHITE);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "<html>Bring your projects, priorities, and daily tasks<br>" +
                "together in one calm, focused workspace.</html>"
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(new Color(218, 208, 237));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(brandRow);
        panel.add(Box.createVerticalStrut(12));
        panel.add(tagline);
        panel.add(Box.createVerticalStrut(65));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(15));
        panel.add(description);

        panel.add(Box.createVerticalStrut(55));

        addFeature(
                panel,
                "01",
                "Stay organized",
                "Keep your work in one place."
        );

        panel.add(Box.createVerticalStrut(30));

        addFeature(
                panel,
                "02",
                "Track your progress",
                "See what is moving forward."
        );

        panel.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
                "PLAN WITH PURPOSE  •  WORK WITH CLARITY"
        );
        footer.setFont(new Font("Segoe UI", Font.BOLD, 9));
        footer.setForeground(new Color(190, 175, 220));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(footer);

        return panel;
    }

    private void addFeature(
            JPanel panel,
            String number,
            String title,
            String description
    ) {

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        numberLabel.setForeground(new Color(205, 185, 245));
        numberLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descriptionLabel.setForeground(new Color(210, 198, 230));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(numberLabel);
        content.add(Box.createVerticalStrut(7));
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(4));
        content.add(descriptionLabel);

        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(content);
    }

    private JPanel createLoginPanel() {

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(LIGHT_BG);
        background.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(38, 40, 32, 40));
        card.setPreferredSize(new Dimension(460, 530));

        JLabel eyebrow = new JLabel("YOUR WORKSPACE, IN SYNC");
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 9));
        eyebrow.setForeground(PURPLE);
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 29));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "Sign in to continue to your workspace."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(MUTED);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = createLabel("Username");

        usernameField = createInput();

        JLabel passLabel = createLabel("Password");

        passwordField = new JPasswordField();
        styleInput(passwordField);

        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        messageLabel.setForeground(new Color(220, 65, 75));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = new JButton("Sign In");
        stylePrimaryButton(loginButton);

        JLabel accountText = new JLabel(
                "New to TaskWise? "
        );
        accountText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        accountText.setForeground(MUTED);

        JButton registerButton = new JButton("Create an account");
        styleLinkButton(registerButton);

        JPanel registerPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 2, 0)
        );
        registerPanel.setOpaque(false);
        registerPanel.add(accountText);
        registerPanel.add(registerButton);

        card.add(eyebrow);
        card.add(Box.createVerticalStrut(12));
        card.add(heading);
        card.add(Box.createVerticalStrut(7));
        card.add(description);

        card.add(Box.createVerticalStrut(27));

        card.add(userLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(usernameField);

        card.add(Box.createVerticalStrut(17));

        card.add(passLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(passwordField);

        JButton forgotPasswordButton = new JButton("Forgot password?");
        styleLinkButton(forgotPasswordButton);
        forgotPasswordButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(messageLabel);
        card.add(forgotPasswordButton);
        card.add(Box.createVerticalStrut(10));

        card.add(loginButton);

        card.add(Box.createVerticalStrut(20));
        card.add(registerPanel);

        background.add(card);

        loginButton.addActionListener(e -> performLogin());

        passwordField.addActionListener(e -> performLogin());

        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        forgotPasswordButton.addActionListener(e ->
                new PasswordRecoveryDialog(this, authService).setVisible(true));

        return background;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    private JTextField createInput() {

        JTextField field = new JTextField();
        styleInput(field);

        return field;
    }

    private void styleInput(JComponent field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(250, 249, 252));
        field.setForeground(TEXT);

        field.setPreferredSize(new Dimension(370, 43));
        field.setMaximumSize(new Dimension(370, 43));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(231, 226, 239)
                ),
                new EmptyBorder(10, 12, 10, 12)
        ));

        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void stylePrimaryButton(JButton button) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(PURPLE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(new Dimension(370, 45));
        button.setMaximumSize(new Dimension(370, 45));

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(91, 49, 173));
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(PURPLE);
            }
        });
    }

    private void styleLinkButton(JButton button) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(PURPLE);
        button.setBackground(Color.WHITE);

        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    }

    private void performLogin() {

        String username = usernameField.getText().trim();
        String password = new String(
                passwordField.getPassword()
        ).trim();

        messageLabel.setText(" ");

        try {

            User user = authService.login(username, password);

            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);

            dispose();

        } catch (Exception ex) {

            String error = ex.getMessage();

            if (error == null) {
                error = "Something went wrong. Please try again.";
            }

            messageLabel.setText(error);

            if (error.toLowerCase().contains("locked")) {

                JOptionPane.showMessageDialog(
                        this,
                        error,
                        "Account Locked",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }
}
