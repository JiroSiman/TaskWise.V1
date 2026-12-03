
import javax.swing.BoxLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
public class MainFrame extends JFrame {

    // ===== SIDEBAR DIMENSIONS =====

    private static final int SIDEBAR_WIDTH = 260;
    private static final int SIDEBAR_LEFT_INSET = 16;
    private static final int SIDEBAR_RIGHT_INSET = 16;

    private static final int SIDEBAR_CONTENT_WIDTH =
            SIDEBAR_WIDTH - SIDEBAR_LEFT_INSET - SIDEBAR_RIGHT_INSET;

    private static final int NAVIGATION_GROUP_HORIZONTAL_INSET = 8;

    private static final int GENERAL_BUTTON_WIDTH =
            SIDEBAR_CONTENT_WIDTH - NAVIGATION_GROUP_HORIZONTAL_INSET * 2;

    private static final int NAVIGATION_BUTTON_HEIGHT = 58;

    // ===== COLOR PALETTE =====

    private static final Color SIDEBAR_PURPLE = new Color(0x24164A);
    private static final Color SIDEBAR_HOVER = new Color(0x382568);
    private static final Color SIDEBAR_ACTIVE = new Color(0x7042C5);
    private static final Color PURPLE_ACCENT = new Color(0x7042C5);
    private static final Color LIGHT_BG = new Color(0xF7F5FC);
    private static final Color WHITE = new Color(0xFFFFFF);
    private static final Color MUTED_SLATE = new Color(0x746B86);
    private static final Color SLATE_NAVY = new Color(0x24164A);

    // ===== VARIABLES =====

    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private boolean darkMode = false;
    private JPanel rootPanel;
    private JTextField accountNameField;
    private JTextField accountAgeField;
    private JTextField accountUsernameField;
    private JLabel accountSaveMessage;
    private JPanel accountCard;
    private JPanel accountForm;
    private JButton saveAccountButton;
    private JPanel passwordCard;
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmNewPasswordField;
    private JLabel passwordChangeMessage;
    private JButton changePasswordButton;
    private final AuthenticationService authenticationService = new AuthenticationService();

    // ===== CONSTRUCTOR =====

    public MainFrame(User user) {

        this.currentUser = user;

        setTitle("TaskWise - Smart Task Management");

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        setSize(
                Math.min(1500, screen.width - 40),
                Math.min(850, screen.height - 70)
        );

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));

        initUI();
    }

    // ===== INITIALIZE UI =====

    private void initUI() {

        JPanel root = new JPanel(new BorderLayout());

        rootPanel = root;
        root.setBackground(LIGHT_BG);

        // =====================================
        // SIDEBAR
        // =====================================

        JPanel sidebar = new JPanel();

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBackground(SIDEBAR_PURPLE);

        sidebar.setPreferredSize(
                new Dimension(SIDEBAR_WIDTH, 0)
        );

        sidebar.setMinimumSize(
                new Dimension(SIDEBAR_WIDTH, 0)
        );

        sidebar.setBorder(
                new EmptyBorder(
                        22,
                        SIDEBAR_LEFT_INSET,
                        20,
                        SIDEBAR_RIGHT_INSET
                )
        );

        // =====================================
        // SIDEBAR BRAND
        // =====================================

        JPanel sidebarBrand = new JPanel();

        sidebarBrand.setLayout(
                new BoxLayout(sidebarBrand, BoxLayout.Y_AXIS)
        );

        sidebarBrand.setBackground(SIDEBAR_PURPLE);
        sidebarBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebarBrand.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 65)
        );

        sidebarBrand.setBorder(
                new EmptyBorder(8, 8, 22, 0)
        );

        JLabel sidebarName = new JLabel("TaskWise");

        sidebarName.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );

        sidebarName.setForeground(WHITE);

        sidebarBrand.add(sidebarName);

        // =====================================
        // NAVIGATION BUTTONS
        // =====================================

        JButton btnDashboard =
                createNavButton("Dashboard", true, GENERAL_BUTTON_WIDTH);

        JButton btnTasks =
                createNavButton("My Task", false, GENERAL_BUTTON_WIDTH);

        JButton btnCalendar =
                createNavButton("Calendar", false, GENERAL_BUTTON_WIDTH);

        JButton btnSettings =
                createNavButton("Settings", false, GENERAL_BUTTON_WIDTH);

        JButton logoutButton = createLogoutButton();

        logoutButton.setPreferredSize(
                new Dimension(GENERAL_BUTTON_WIDTH, NAVIGATION_BUTTON_HEIGHT)
        );

        logoutButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, NAVIGATION_BUTTON_HEIGHT)
        );

        logoutButton.setMinimumSize(
                new Dimension(0, NAVIGATION_BUTTON_HEIGHT)
        );

        // =====================================
        // NAVIGATION GROUP
        // =====================================

        JPanel navigationGroup = new JPanel();

        navigationGroup.setLayout(
                new BoxLayout(navigationGroup, BoxLayout.Y_AXIS)
        );

        navigationGroup.setBackground(SIDEBAR_PURPLE);

        navigationGroup.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigationGroup.setPreferredSize(
                new Dimension(SIDEBAR_CONTENT_WIDTH, 410)
        );

        navigationGroup.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        navigationGroup.setBorder(
                new EmptyBorder(
                        0,
                        NAVIGATION_GROUP_HORIZONTAL_INSET,
                        0,
                        NAVIGATION_GROUP_HORIZONTAL_INSET
                )
        );

        // MENU LABEL

        JLabel menuLabel = new JLabel("MENU");

        menuLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        menuLabel.setForeground(new Color(0xC39BD3));

        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigationGroup.add(menuLabel);
        navigationGroup.add(Box.createVerticalStrut(12));

        // DASHBOARD

        navigationGroup.add(btnDashboard);
        navigationGroup.add(Box.createVerticalStrut(8));

        // TASK

        navigationGroup.add(btnTasks);
        navigationGroup.add(Box.createVerticalStrut(8));

        // CALENDAR

        navigationGroup.add(btnCalendar);
        navigationGroup.add(Box.createVerticalStrut(25));

        // GENERAL LABEL

        JLabel generalLabel = new JLabel("GENERAL");

        generalLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        generalLabel.setForeground(new Color(0xC39BD3));

        generalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigationGroup.add(generalLabel);
        navigationGroup.add(Box.createVerticalStrut(12));

        // SETTINGS

        navigationGroup.add(btnSettings);

        // LOGOUT PUSHED TO BOTTOM

        navigationGroup.add(Box.createVerticalGlue());
        navigationGroup.add(logoutButton);

        // ADD SIDEBAR COMPONENTS

        sidebar.add(sidebarBrand);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(navigationGroup);

        // =====================================
        // CONTENT AREA
        // =====================================

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        contentPanel.setBackground(LIGHT_BG);

        DashboardPanel dashboardPanel =
                new DashboardPanel(currentUser);

        TasksPanel tasksPanel =
                new TasksPanel(currentUser);

        CalendarPanel calendarPanel =
                new CalendarPanel(currentUser);

        JPanel settingsPanel = createSettingsPanel();

        contentPanel.add(dashboardPanel, "Dashboard");
        contentPanel.add(tasksPanel, "Tasks");
        contentPanel.add(calendarPanel, "Calendar");
        contentPanel.add(settingsPanel, "Settings");

        // =====================================
        // NAVIGATION ACTIONS
        // =====================================

        btnDashboard.addActionListener(e -> {

            setActiveButton(
                    btnDashboard,
                    btnTasks,
                    btnCalendar,
                    btnSettings
            );

            cardLayout.show(contentPanel, "Dashboard");

            dashboardPanel.refresh();

        });

        btnTasks.addActionListener(e -> {

            setActiveButton(
                    btnTasks,
                    btnDashboard,
                    btnCalendar,
                    btnSettings
            );

            cardLayout.show(contentPanel, "Tasks");

            tasksPanel.refresh();

        });

        btnCalendar.addActionListener(e -> {

            setActiveButton(
                    btnCalendar,
                    btnDashboard,
                    btnTasks,
                    btnSettings
            );

            cardLayout.show(contentPanel, "Calendar");

            calendarPanel.refresh();

        });

        btnSettings.addActionListener(e -> {

            setActiveButton(
                    btnSettings,
                    btnDashboard,
                    btnTasks,
                    btnCalendar
            );

            cardLayout.show(contentPanel, "Settings");

        });

        // =====================================
        // ADD COMPONENTS TO MAIN WINDOW
        // =====================================

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        add(root);

        // SHOW DASHBOARD BY DEFAULT

        cardLayout.show(contentPanel, "Dashboard");

        dashboardPanel.refresh();
    }

    // =====================================
    // SETTINGS PANEL
    // =====================================

    private JPanel createSettingsPanel() {

        JPanel page = new JPanel(
                new BorderLayout(0, 18)
        );

        page.setBackground(LIGHT_BG);

        page.setBorder(
                new EmptyBorder(20, 24, 20, 24)
        );

        JLabel heading = new JLabel("Settings");

        heading.setFont(
                new Font("Segoe UI", Font.BOLD, 26)
        );

        heading.setForeground(SLATE_NAVY);

        JLabel subtitle = new JLabel(
                "Manage your account and appearance preferences."
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        subtitle.setForeground(MUTED_SLATE);

        JPanel title = new JPanel(
                new GridLayout(2, 1, 0, 5)
        );

        title.setOpaque(false);

        title.add(heading);
        title.add(subtitle);

        page.add(title, BorderLayout.NORTH);

        // SETTINGS CARDS

        JPanel cards = new JPanel();

        cards.setLayout(new GridBagLayout());

        cards.setBackground(LIGHT_BG);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ACCOUNT CARD

        accountCard = new RoundedCardPanel();

        accountCard.setLayout(new BoxLayout(accountCard, BoxLayout.Y_AXIS));
        accountCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel accountTitle = new JLabel("Account");

        accountTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 18)
        );

        accountTitle.setForeground(SLATE_NAVY);

        accountTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountCard.add(accountTitle);
        accountCard.add(Box.createVerticalStrut(14));

        accountNameField = new JTextField(currentUser.getFullName(), 28);
        accountAgeField = new JTextField(
                currentUser.getAge() > 0 ? String.valueOf(currentUser.getAge()) : "", 8);
        accountUsernameField = new JTextField(currentUser.getUsername(), 28);
        for (JTextField field : new JTextField[]{
                accountNameField, accountAgeField, accountUsernameField}) {
            field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            field.setPreferredSize(new Dimension(320, 38));
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xD6D0E2)),
                    new EmptyBorder(7, 10, 7, 10)));
        }
        accountAgeField.setPreferredSize(new Dimension(120, 38));

        accountForm = new JPanel(new GridBagLayout());
        accountForm.setOpaque(false);
        addAccountField("Full name", accountNameField, 0);
        addAccountField("Age", accountAgeField, 1);
        addAccountField("Username", accountUsernameField, 2);
        accountForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountCard.add(accountForm);
        accountCard.add(Box.createVerticalStrut(12));

        JPanel accountActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        accountActions.setOpaque(false);
        accountActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveAccountButton = new JButton("Save Changes");
        saveAccountButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveAccountButton.setForeground(Color.WHITE);
        saveAccountButton.setBackground(PURPLE_ACCENT);
        saveAccountButton.setFocusPainted(false);
        saveAccountButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x5B2EAA)),
                new EmptyBorder(9, 16, 9, 16)));
        saveAccountButton.addActionListener(e -> saveAccountChanges());
        accountActions.add(saveAccountButton);
        accountSaveMessage = new JLabel(" ");
        accountSaveMessage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        accountSaveMessage.setBorder(new EmptyBorder(8, 0, 0, 0));

        accountCard.add(accountActions);
        accountCard.add(Box.createVerticalStrut(6));
        accountCard.add(accountSaveMessage);
        accountCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        // CHANGE PASSWORD CARD

        passwordCard = new RoundedCardPanel();
        passwordCard.setLayout(new BoxLayout(passwordCard, BoxLayout.Y_AXIS));
        passwordCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passwordTitle = new JLabel("Change Password");
        passwordTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        passwordTitle.setForeground(SLATE_NAVY);
        passwordTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordCard.add(passwordTitle);
        passwordCard.add(Box.createVerticalStrut(10));

        currentPasswordField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmNewPasswordField = new JPasswordField();
        for (JPasswordField field : new JPasswordField[]{
                currentPasswordField, newPasswordField, confirmNewPasswordField}) {
            field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            field.setPreferredSize(new Dimension(320, 38));
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xD6D0E2)),
                    new EmptyBorder(7, 10, 7, 10)));
        }

        JPanel passwordForm = new JPanel(new GridBagLayout());
        passwordForm.setOpaque(false);
        addPasswordField(passwordForm, "Current password", currentPasswordField, 0);
        addPasswordField(passwordForm, "New password", newPasswordField, 1);
        addPasswordField(passwordForm, "Confirm new password", confirmNewPasswordField, 2);
        passwordForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordCard.add(passwordForm);
        passwordCard.add(Box.createVerticalStrut(8));

        JPanel passwordActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        passwordActions.setOpaque(false);
        passwordActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        changePasswordButton = new JButton("Change Password");
        changePasswordButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        changePasswordButton.setForeground(Color.WHITE);
        changePasswordButton.setBackground(PURPLE_ACCENT);
        changePasswordButton.setFocusPainted(false);
        changePasswordButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x5B2EAA)),
                new EmptyBorder(9, 16, 9, 16)));
        changePasswordButton.addActionListener(e -> savePasswordChange());
        passwordActions.add(changePasswordButton);

        passwordChangeMessage = new JLabel(" ");
        passwordChangeMessage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordChangeMessage.setBorder(new EmptyBorder(8, 0, 0, 0));
        passwordCard.add(passwordActions);
        passwordCard.add(Box.createVerticalStrut(4));
        passwordCard.add(passwordChangeMessage);
        passwordCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // APPEARANCE CARD

        JPanel appearance = new RoundedCardPanel();
        appearance.setAlignmentX(Component.LEFT_ALIGNMENT);

        appearance.setLayout(
                new BorderLayout(12, 8)
        );

        JLabel appearanceTitle = new JLabel("Appearance");

        appearanceTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 18)
        );

        appearanceTitle.setForeground(SLATE_NAVY);

        JLabel description = new JLabel(
                "Switch between light and dark themes."
        );

        description.setForeground(MUTED_SLATE);

        JPanel words = new JPanel(
                new GridLayout(2, 1, 0, 4)
        );

        words.setOpaque(false);

        words.add(appearanceTitle);
        words.add(description);

        // DARK MODE TOGGLE

        JToggleButton darkToggle = new JToggleButton("Dark mode");

        darkToggle.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        darkToggle.setFocusPainted(false);
        darkToggle.setOpaque(true);

        darkToggle.setBackground(new Color(0x7042C5));
        darkToggle.setForeground(Color.WHITE);

        darkToggle.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(0x5B2EAA), 1
                        ),
                        new EmptyBorder(10, 18, 10, 18)
                )
        );

        darkToggle.addActionListener(e -> {

            darkMode = darkToggle.isSelected();

            darkToggle.setText(
                    darkMode ? "Dark mode: ON" : "Dark mode: OFF"
            );

            darkToggle.setBackground(
                    darkMode
                            ? new Color(0x16A36A)
                            : new Color(0x7042C5)
            );

            darkToggle.setForeground(Color.WHITE);

            applyTheme(rootPanel, darkMode);
        });

        appearance.add(words, BorderLayout.NORTH);
        appearance.add(darkToggle, BorderLayout.EAST);

        appearance.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 125)
        );

        GridBagConstraints settingsCardConstraints = new GridBagConstraints();
        settingsCardConstraints.gridy = 0;
        settingsCardConstraints.weightx = 1;
        settingsCardConstraints.anchor = GridBagConstraints.NORTHWEST;
        settingsCardConstraints.fill = GridBagConstraints.HORIZONTAL;
        settingsCardConstraints.insets = new Insets(0, 0, 12, 8);
        cards.add(accountCard, settingsCardConstraints);

        settingsCardConstraints.gridx = 1;
        settingsCardConstraints.insets = new Insets(0, 8, 12, 0);
        cards.add(passwordCard, settingsCardConstraints);

        settingsCardConstraints.gridx = 0;
        settingsCardConstraints.gridy = 1;
        settingsCardConstraints.gridwidth = 2;
        settingsCardConstraints.weightx = 1;
        settingsCardConstraints.insets = new Insets(0, 0, 0, 0);
        cards.add(appearance, settingsCardConstraints);

        page.add(cards, BorderLayout.CENTER);

        return page;
    }

    private void addAccountField(String labelText, JTextField field, int row) {
        addLabeledField(accountForm, labelText, field, row);
    }

    private void addPasswordField(JPanel form, String labelText,
                                  JPasswordField field, int row) {
        addLabeledField(form, labelText, field, row);
    }

    private void addLabeledField(JPanel form, String labelText,
                                 JComponent field, int row) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row * 2;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(3, 0, 2, 0);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(MUTED_SLATE);
        form.add(label, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 0;
        fieldConstraints.gridy = row * 2 + 1;
        fieldConstraints.gridwidth = 2;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 5, 0);
        form.add(field, fieldConstraints);
    }

    private void saveAccountChanges() {
        String fullName = accountNameField.getText().trim();
        String username = accountUsernameField.getText().trim();
        String ageText = accountAgeField.getText().trim();
        try {
            if (fullName.isEmpty()) {
                throw new Exception("Full name is required.");
            }
            if (username.isEmpty()) {
                throw new Exception("Username is required.");
            }
            if (ageText.isEmpty()) {
                throw new Exception("Age is required.");
            }
            int age;
            try {
                age = Integer.parseInt(ageText);
            } catch (NumberFormatException ex) {
                throw new Exception("Age must be a whole number between 1 and 120.");
            }
            authenticationService.updateUser(currentUser.getId(), fullName, username, age);
            currentUser.setFullName(fullName);
            currentUser.setUsername(username);
            currentUser.setAge(age);
            accountSaveMessage.setForeground(darkMode
                    ? new Color(0x65D9A6) : new Color(0x16804A));
            accountSaveMessage.setText("Changes saved successfully.");
        } catch (Exception ex) {
            accountSaveMessage.setForeground(darkMode
                    ? new Color(0xFF8A91) : new Color(0xC62828));
            accountSaveMessage.setText(ex.getMessage());
        }
    }

    private void savePasswordChange() {
        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmNewPasswordField.getPassword());
        try {
            authenticationService.changePassword(
                    currentUser.getId(), currentPassword, newPassword, confirmPassword);
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmNewPasswordField.setText("");
            passwordChangeMessage.setForeground(darkMode
                    ? new Color(0x65D9A6) : new Color(0x16804A));
            passwordChangeMessage.setText("Password changed successfully.");
        } catch (Exception ex) {
            passwordChangeMessage.setForeground(darkMode
                    ? new Color(0xFF8A91) : new Color(0xC62828));
            passwordChangeMessage.setText(ex.getMessage());
        }
    }

    // =====================================
    // DARK MODE THEME
    // =====================================

    private void applyTheme(Component component, boolean dark) {

        Color bg = dark
                ? new Color(0x171522)
                : LIGHT_BG;

        Color panelBg = dark
                ? new Color(0x211D30)
                : Color.WHITE;

        Color fg = dark
                ? new Color(0xF4F1FA)
                : SLATE_NAVY;

        Color muted = dark
                ? new Color(0xC2BBD1)
                : MUTED_SLATE;

        if (component instanceof JPanel) {

            JPanel panel = (JPanel) component;

            Color old = panel.getBackground();

            if (old.equals(LIGHT_BG)
                    || old.equals(Color.WHITE)
                    || old.equals(new Color(0xF7F5FC))
                    || old.equals(new Color(0x171522))
                    || old.equals(new Color(0x211D30))) {

                panel.setBackground(
                        dark
                                ? (old.equals(Color.WHITE)
                                        || old.equals(new Color(0x211D30))
                                        ? panelBg : bg)
                                : (old.equals(new Color(0x211D30))
                                        ? Color.WHITE : LIGHT_BG)
                );
            }
        }

        if (component instanceof JLabel) {

            JLabel label = (JLabel) component;

            Color old = label.getForeground();

            boolean mutedText =
                    old.equals(MUTED_SLATE)
                    || old.equals(new Color(0xC2BBD1));

            if (old.equals(SLATE_NAVY)
                    || mutedText
                    || old.equals(new Color(0xF4F1FA))
                    || old.equals(new Color(0xC2BBD1))) {

                label.setForeground(
                        dark
                                ? (mutedText ? muted : fg)
                                : (mutedText ? MUTED_SLATE : SLATE_NAVY)
                );
            }
        }

        if (component instanceof JTable) {

            JTable table = (JTable) component;

            table.setBackground(panelBg);
            table.setForeground(fg);

            table.setSelectionBackground(new Color(0x49366B));
            table.setSelectionForeground(Color.WHITE);

            table.getTableHeader().setBackground(
                    new Color(0x302943)
            );

            table.getTableHeader().setForeground(Color.WHITE);
        }

        if (component instanceof JTextField
                || component instanceof JTextArea) {

            component.setBackground(panelBg);
            component.setForeground(fg);

            if (component instanceof JTextField) {

                ((JTextField) component).setCaretColor(fg);
            }
        }

        if (component instanceof AbstractButton) {

            AbstractButton button = (AbstractButton) component;

            if (button.getBackground().equals(new Color(0x7042C5))
                    || button.getBackground().equals(new Color(0x16A36A))) {

                button.setForeground(Color.WHITE);
            }
        }

        if (component instanceof Container) {

            for (Component child :
                    ((Container) component).getComponents()) {

                applyTheme(child, dark);
            }
        }

        if (component instanceof PieChartPanel) {

            ((PieChartPanel) component).setDarkMode(dark);
        }

        if (component instanceof DashboardPanel) {

            ((DashboardPanel) component).setDarkMode(dark);
        }

        if (component instanceof CalendarPanel) {

            ((CalendarPanel) component).setDarkMode(dark);
        }

        if (component instanceof TasksPanel) {
            ((TasksPanel) component).setDarkMode(dark);
        }
        if (component == rootPanel) {
            applyAccountTheme(dark);
        }

        component.repaint();
    }

    private void applyAccountTheme(boolean dark) {
        Color fieldBackground = dark ? new Color(0x302943) : WHITE;
        Color fieldForeground = dark ? new Color(0xF4F1FA) : SLATE_NAVY;
        Color border = dark ? new Color(0x40364F) : new Color(0xD6D0E2);
        accountCard.setBackground(dark ? new Color(0x211D30) : WHITE);
        accountCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(dark ? border : new Color(0xE2E8F0)),
                new EmptyBorder(16, 16, 16, 16)));
        for (JTextField field : new JTextField[]{
                accountNameField, accountAgeField, accountUsernameField}) {
            field.setBackground(fieldBackground);
            field.setForeground(fieldForeground);
            field.setCaretColor(fieldForeground);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(border),
                    new EmptyBorder(7, 10, 7, 10)));
        }
        saveAccountButton.setForeground(Color.WHITE);
        if (accountSaveMessage.getText().trim().isEmpty()) {
            accountSaveMessage.setForeground(dark
                    ? new Color(0xC2BBD1) : MUTED_SLATE);
        } else if (accountSaveMessage.getText().startsWith("Changes saved")) {
            accountSaveMessage.setForeground(dark
                    ? new Color(0x65D9A6) : new Color(0x16804A));
        } else {
            accountSaveMessage.setForeground(dark
                    ? new Color(0xFF8A91) : new Color(0xC62828));
        }
        passwordCard.setBackground(dark ? new Color(0x211D30) : WHITE);
        passwordCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(dark ? border : new Color(0xE2E8F0), 1, true),
                new EmptyBorder(16, 16, 16, 16)));
        Color passwordFieldBackground = dark ? new Color(0x302943) : WHITE;
        Color passwordFieldForeground = dark ? new Color(0xF4F1FA) : SLATE_NAVY;
        for (JPasswordField field : new JPasswordField[]{
                currentPasswordField, newPasswordField, confirmNewPasswordField}) {
            field.setBackground(passwordFieldBackground);
            field.setForeground(passwordFieldForeground);
            field.setCaretColor(passwordFieldForeground);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(border),
                    new EmptyBorder(7, 10, 7, 10)));
        }
        changePasswordButton.setForeground(Color.WHITE);
        String passwordMessage = passwordChangeMessage.getText();
        passwordChangeMessage.setForeground(passwordMessage.startsWith("Password changed")
                ? (dark ? new Color(0x65D9A6) : new Color(0x16804A))
                : passwordMessage.trim().isEmpty()
                        ? (dark ? new Color(0xC2BBD1) : MUTED_SLATE)
                        : (dark ? new Color(0xFF8A91) : new Color(0xC62828)));
    }



    // =====================================
    // ACTIVE NAVIGATION BUTTON
    // =====================================

    private void setActiveButton(
            JButton active,
            JButton... others
    ) {

        active.setBackground(SIDEBAR_ACTIVE);
        active.setForeground(WHITE);

        setNavIconColor(active, WHITE);

        for (JButton button : others) {

            button.setBackground(new Color(0x382568));
            button.setForeground(new Color(0xE2D9F3));

            setNavIconColor(
                    button,
                    new Color(0xE2D9F3)
            );
        }
    }

    // =====================================
    // LOGOUT BUTTON
    // =====================================

    private JButton createLogoutButton() {

        JButton button = new JButton("Logout");

        Color normal = new Color(0x24164A);
        Color hover = new Color(0x7F1D3A);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        button.setIcon(
                new TaskWiseIcon(
                        TaskWiseIcon.Type.LOGOUT,
                        new Color(0xFECACA),
                        20
                )
        );

        button.setIconTextGap(10);

        button.setForeground(new Color(0xFECACA));
        button.setBackground(normal);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
                new EmptyBorder(12, 18, 12, 18)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setPreferredSize(
                new Dimension(
                        GENERAL_BUTTON_WIDTH,
                        NAVIGATION_BUTTON_HEIGHT
                )
        );

        button.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        NAVIGATION_BUTTON_HEIGHT
                )
        );

        button.setMinimumSize(
                new Dimension(0, NAVIGATION_BUTTON_HEIGHT)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {

                button.setBackground(normal);
            }
        });

        button.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    MainFrame.this,
                    "Are you sure you want to log out?\nYour saved tasks will remain in TaskWise.",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (choice == JOptionPane.YES_OPTION) {

                new LoginFrame().setVisible(true);

                dispose();
            }
        });

        return button;
    }

    // =====================================
    // NAVIGATION BUTTON CREATOR
    // =====================================

    private JButton createNavButton(
            String text,
            boolean active,
            int buttonWidth
    ) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
                new EmptyBorder(12, 18, 12, 16)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
                new Dimension(buttonWidth, NAVIGATION_BUTTON_HEIGHT)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, NAVIGATION_BUTTON_HEIGHT)
        );

        button.setMinimumSize(
                new Dimension(0, NAVIGATION_BUTTON_HEIGHT)
        );

        // ICON SELECTION

        TaskWiseIcon.Type iconType =
                text.equals("Dashboard")
                        ? TaskWiseIcon.Type.DASHBOARD
                        : text.equals("My Task")
                                ? TaskWiseIcon.Type.TASK
                                : text.equals("Calendar")
                                        ? TaskWiseIcon.Type.CALENDAR
                                        : TaskWiseIcon.Type.SETTINGS;

        button.setIcon(
                new TaskWiseIcon(
                        iconType,
                        new Color(0xE2D9F3),
                        20
                )
        );

        button.setIconTextGap(10);

        button.putClientProperty(
                "taskWiseIconType",
                iconType
        );

        // BUTTON COLORS

        if (active) {

            button.setBackground(SIDEBAR_ACTIVE);
            button.setForeground(WHITE);

            setNavIconColor(button, WHITE);

        } else {

            button.setBackground(new Color(0x382568));
            button.setForeground(new Color(0xE2D9F3));
        }

        // HOVER EFFECT

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (!button.getBackground().equals(SIDEBAR_ACTIVE)) {

                    button.setBackground(SIDEBAR_HOVER);

                    setNavIconColor(button, WHITE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (!button.getBackground().equals(SIDEBAR_ACTIVE)) {

                    button.setBackground(new Color(0x382568));

                    setNavIconColor(
                            button,
                            new Color(0xE2D9F3)
                    );
                }
            }
        });

        return button;
    }

    // =====================================
    // NAVIGATION ICON COLOR
    // =====================================

    private void setNavIconColor(
            JButton button,
            Color color
    ) {

        Object iconType =
                button.getClientProperty("taskWiseIconType");

        if (iconType instanceof TaskWiseIcon.Type) {

            button.setIcon(
                    new TaskWiseIcon(
                            (TaskWiseIcon.Type) iconType,
                            color,
                            18
                    )
            );
        }
    }
}
