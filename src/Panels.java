// Panels.java
// Contains all main application panels with a modern, professional purple-themed UI.
// Demonstrates: Java Swing GUI, Layout Managers, Tables, Collections (ArrayList),
// Custom Chart Drawing, Event Handling, Input Validation, Exception Handling.

import javax.swing.BoxLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.prefs.Preferences;

// =====================================================================
// RoundedCardPanel
// A white card panel with subtle border and consistent padding.
// Used for dashboard statistic cards and content sections.
// =====================================================================
class RoundedCardPanel extends JPanel {
    public RoundedCardPanel() {
        setBackground(Color.WHITE);
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2E8F0), 1, true),
                new EmptyBorder(16, 16, 16, 16)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}

// =====================================================================
// CircularProgressPanel
// Draws a circular progress indicator showing completion percentage.
// =====================================================================
class CircularProgressPanel extends JPanel {
    private int progress; // 0-100
    private String label;

    public CircularProgressPanel(String label) {
        this.label = label;
        this.progress = 0;
        setPreferredSize(new Dimension(170, 170));
        setBackground(Color.WHITE);
    }

    public void setProgress(int progress) {
        this.progress = progress;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int centerX = width / 2;
        int centerY = height / 2 - 10;
        int radius = Math.min(width, height) / 2 - 24;

        // Background circle (light purple).
        g2.setColor(new Color(0xEDE9FE));
        g2.setStroke(new BasicStroke(8));
        g2.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        // Progress arc: completedPercent / 100 * 360 gives the number of degrees to draw.
        // A negative arc angle makes the ring fill clockwise from the top.
        g2.setColor(new Color(0x7C3AED));
        g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int arcAngle = (int) ((progress / 100.0) * 360);
        g2.drawArc(centerX - radius, centerY - radius, radius * 2, radius * 2, 90, -arcAngle);

        // Center text: percentage.
        g2.setColor(new Color(0x1E293B));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        String pctText = progress + "%";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(pctText, centerX - fm.stringWidth(pctText) / 2, centerY + fm.getAscent() / 2);

        // Label below circle.
        g2.setColor(new Color(0x64748B));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        FontMetrics labelFm = g2.getFontMetrics();
        g2.drawString(label, centerX - labelFm.stringWidth(label) / 2, centerY + radius / 2 + 18);
    }
}

// =====================================================================
// PieChartPanel
// Draws a donut chart for task status distribution.
// HOW IT WORKS: add the three task counts to get the total. Each slice gets
// (that status count / total count) * 360 degrees. For example, 1 of 2
// tasks gets half of the circle (180 degrees). setData() is
// called whenever the dashboard refreshes, then repaint() redraws the chart.
// =====================================================================
class PieChartPanel extends JPanel {
    private int[] values;
    private String[] labels;
    private boolean darkMode;
    private final Color[] colors = {new Color(0xF59E0B), new Color(0x7042C5), new Color(0x16A36A)};

    public PieChartPanel(String[] labels, int[] values) {
        this.labels = labels;
        this.values = values;
        setPreferredSize(new Dimension(390, 270));
        setMinimumSize(new Dimension(280, 220));
        setBackground(Color.WHITE);
        setOpaque(true);
    }

    public void setData(int[] values) {
        this.values = values == null ? new int[]{0, 0, 0} : values.clone();
        repaint();
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int total = 0;
        for (int value : values) total += Math.max(0, value);

        int diameter = Math.max(100, Math.min(170, getHeight() - 42));
        int x = 22;
        int y = (getHeight() - diameter) / 2;
        Color holeColor = getBackground();
        Color primaryText = darkMode ? new Color(0xF4F1FA) : new Color(0x24164A);
        Color secondaryText = darkMode ? new Color(0xC2BBD1) : new Color(0x51476B);
        if (total == 0) {
            g2.setColor(new Color(0xEDE9FE));
            g2.fillOval(x, y, diameter, diameter);
            g2.setColor(holeColor);
            g2.fillOval(x + 25, y + 25, diameter - 50, diameter - 50);
            g2.setColor(secondaryText);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            drawCentered(g2, "No tasks", x + diameter / 2, y + diameter / 2 + 5);
        } else {
            int startAngle = 90;
            for (int i = 0; i < values.length; i++) {
                int value = Math.max(0, values[i]);
                if (value == 0) continue;
                // Convert this status count into its proportional share of the full circle.
                int angle = (int) Math.round(value * 360.0 / total);
                g2.setColor(colors[i]);
                g2.fillArc(x, y, diameter, diameter, startAngle, -angle);
                startAngle -= angle;
            }
            g2.setColor(holeColor);
            int hole = (int)(diameter * 0.58);
            g2.fillOval(x + (diameter-hole)/2, y + (diameter-hole)/2, hole, hole);
            g2.setColor(primaryText);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 25));
            drawCentered(g2, "" + total, x + diameter/2, y + diameter/2 + 1);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(secondaryText);
            drawCentered(g2, "Total tasks", x + diameter/2, y + diameter/2 + 18);
        }

        int legendX = x + diameter + 22;
        int legendY = Math.max(30, (getHeight() - labels.length * 42) / 2 + 8);
        for (int i = 0; i < labels.length; i++) {
            g2.setColor(colors[i]);
            g2.fillRoundRect(legendX, legendY - 10, 11, 11, 4, 4);
            g2.setColor(secondaryText);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(labels[i], legendX + 18, legendY);
            g2.setColor(primaryText);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString(String.valueOf(values[i]), legendX + 18, legendY + 17);
            legendY += 42;
        }
        g2.dispose();
    }

    private void drawCentered(Graphics2D g2, String text, int centerX, int baselineY) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }
}

// =====================================================================
// DashboardPanel
// Modern dashboard with greeting, stat cards, circular progress, pie chart,
// upcoming deadlines, and recent activities.
// =====================================================================
// Shared Swing form and deadline helpers. Deadlines are stored as yyyy-MM-dd HH:mm.
class TaskWiseFormHelpers {
    static JPanel buildFormPanel(String[] labels, Component[] fields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 0, 4, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 0, 7, 12);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0; c.gridy = i; c.weightx = 0;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(new Color(0x51476B));
            panel.add(label, c);
            c.gridx = 1; c.weightx = 1; c.insets = new Insets(7, 0, 7, 0);
            if (fields[i] instanceof JTextField) {
                JTextField field = (JTextField) fields[i];
                field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                field.setPreferredSize(new Dimension(300, 36));
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xE2DCEF)),
                        new EmptyBorder(7, 10, 7, 10)));
            } else if (fields[i] instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) fields[i];
                scrollPane.setPreferredSize(new Dimension(300, 82));
                scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE2DCEF)));
            } else if (fields[i] instanceof JComboBox) {
                fields[i].setFont(new Font("Segoe UI", Font.PLAIN, 13));
                fields[i].setPreferredSize(new Dimension(300, 36));
            }
            panel.add(fields[i], c);
            c.insets = new Insets(7, 0, 7, 12);
        }
        return panel;
    }

    static JPanel buildTaskDialog(String title, String subtitle, JPanel form) {
        JPanel content = new JPanel(new BorderLayout(0, 4));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 22, 18, 22));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(new Color(0x24164A));
        JLabel description = new JLabel(subtitle);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(new Color(0x746B86));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading);
        header.add(Box.createVerticalStrut(4));
        header.add(description);
        content.add(header, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        return content;
    }
    static String combineDeadline(String date, String time) {
        java.time.LocalDate parsedDate = java.time.LocalDate.parse(date.trim());
        java.time.LocalTime parsedTime = java.time.LocalTime.parse(time.trim());
        return parsedDate.toString() + " " + parsedTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
    }
    static String deadlineDatePart(String deadline) {
        if (deadline == null || deadline.trim().isEmpty()) return java.time.LocalDate.now().plusDays(1).toString();
        return deadline.length() >= 10 ? deadline.substring(0, 10) : deadline;
    }
    static String deadlineTimePart(String deadline) {
        if (deadline != null && deadline.length() >= 16) return deadline.substring(11, 16);
        return "17:00";
    }
    static java.time.LocalDateTime parseDeadline(String deadline) {
        if (deadline != null && deadline.length() >= 16) return java.time.LocalDateTime.parse(deadline.substring(0, 16).replace(" ", "T"));
        return java.time.LocalDate.parse(deadline.substring(0, 10)).atTime(23, 59);
    }
}

class DashboardPanel extends JPanel {

    private static final Color LIGHT_BG = new Color(0xF7F5FC);
    private static final Color PURPLE = new Color(0x7042C5);
    private static final Color DARK_PURPLE = new Color(0x24164A);
    private static final Color MUTED = new Color(0x746B86);
    private static final Color GREEN = new Color(0x16A36A);
    private static final Color ORANGE = new Color(0xF2A900);
    private static final Color RED = new Color(0xE5484D);
    private static final Color BLUE = new Color(0x3977D5);
    private static final Color DARK_TEXT = new Color(0xF4F1FA);

    private final User currentUser;
    private final TaskService taskService = new TaskService();

    private JLabel greetingLabel;
    private JLabel dateLabel;
    private JLabel totalTasksLabel;
    private JLabel pendingLabel;
    private JLabel inProgressLabel;
    private JLabel completedLabel;
    private JLabel overdueLabel;
    private JLabel completionPercentLabel;
    private JLabel todayDateLabel;
    private JLabel dueTodayLabel;
    private JLabel nextDeadlineLabel;
    private JPanel dailyTaskList;
    private JLabel dailyProgressLabel;
    private PieChartPanel statusChart;
    private JTable upcomingTable;
    private JScrollPane upcomingTableScroll;
    private DefaultTableCellRenderer upcomingCellRenderer;
    private DefaultTableCellRenderer upcomingHeaderRenderer;
    private boolean darkMode;

    public DashboardPanel(User user) {
        currentUser = user;
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);

        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(LIGHT_BG);
        page.setBorder(new EmptyBorder(26, 28, 28, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_BG);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        greetingLabel = new JLabel();
        greetingLabel.setFont(new Font("Segoe UI", Font.BOLD, 27));
        greetingLabel.setForeground(DARK_PURPLE);
        JLabel subtitle = new JLabel("Your work overview, progress, and deadlines in one place.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        headingText.add(greetingLabel);
        headingText.add(Box.createVerticalStrut(4));
        headingText.add(subtitle);
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dateLabel.setForeground(PURPLE);
        dateLabel.setBorder(new EmptyBorder(10, 14, 10, 14));
        dateLabel.setOpaque(true);
        dateLabel.setBackground(new Color(0xEEE8FA));
        header.add(headingText, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);
        page.add(header);
        page.add(Box.createVerticalStrut(22));

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setBackground(LIGHT_BG);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        totalTasksLabel = addStatCard(stats, "TOTAL TASKS", "0", BLUE, TaskWiseIcon.Type.TOTAL_TASKS);
        pendingLabel = addStatCard(stats, "PENDING", "0", ORANGE, TaskWiseIcon.Type.PENDING);
        inProgressLabel = addStatCard(stats, "IN PROGRESS", "0", PURPLE, TaskWiseIcon.Type.IN_PROGRESS);
        completedLabel = addStatCard(stats, "COMPLETED", "0", GREEN, TaskWiseIcon.Type.COMPLETED);
        overdueLabel = addStatCard(stats, "OVERDUE", "0", RED, TaskWiseIcon.Type.OVERDUE);
        page.add(stats);
        page.add(Box.createVerticalStrut(20));

        JPanel mainRow = new JPanel(new GridLayout(1, 2, 16, 0));
        mainRow.setBackground(LIGHT_BG);
        mainRow.setPreferredSize(new Dimension(1100, 395));
        mainRow.setMinimumSize(new Dimension(700, 370));
        mainRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 410));

        RoundedCardPanel chartCard = createDashboardCard();
        chartCard.setLayout(new BorderLayout(0, 12));
        chartCard.add(sectionTitle("Task Status Overview", "See how your tasks are progressing"), BorderLayout.NORTH);
        statusChart = new PieChartPanel(
                new String[]{"Pending", "In Progress", "Completed"}, new int[]{0, 0, 0});
        chartCard.add(statusChart, BorderLayout.CENTER);
        mainRow.add(chartCard);

        RoundedCardPanel deadlinesCard = createDashboardCard();
        deadlinesCard.setLayout(new BorderLayout(0, 12));
        deadlinesCard.add(sectionTitle("Upcoming Deadlines", "Your next active tasks, earliest first"), BorderLayout.NORTH);
        DefaultTableModel deadlineModel = new DefaultTableModel(
                new String[]{"TASK", "DUE DATE & TIME", "STATUS"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        upcomingTable = new JTable(deadlineModel);
        styleDashboardTable(upcomingTable);
        upcomingTable.setRowHeight(43);
        upcomingTable.setAutoCreateRowSorter(true);
        upcomingTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        upcomingTable.setFillsViewportHeight(true);
        upcomingTableScroll = new JScrollPane(upcomingTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        upcomingTableScroll.setBorder(BorderFactory.createLineBorder(new Color(0xEEEAF5)));
        upcomingTableScroll.getViewport().setBackground(Color.WHITE);
        upcomingTableScroll.getVerticalScrollBar().setUnitIncrement(16);
        upcomingTableScroll.setMinimumSize(new Dimension(260, 190));
        deadlinesCard.add(upcomingTableScroll, BorderLayout.CENTER);
        mainRow.add(deadlinesCard);
        page.add(mainRow);
        page.add(Box.createVerticalStrut(18));

        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomRow.setBackground(LIGHT_BG);
        bottomRow.setPreferredSize(new Dimension(1100, 250));
        bottomRow.setMinimumSize(new Dimension(700, 235));
        bottomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        RoundedCardPanel todayCard = createDashboardCard();
        todayCard.setLayout(new BoxLayout(todayCard, BoxLayout.Y_AXIS));
        todayCard.add(sectionTitle("Today's Focus", "A quick snapshot of what needs your attention"));
        todayCard.add(Box.createVerticalStrut(15));
        todayDateLabel = new JLabel();
        todayDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        todayDateLabel.setForeground(DARK_PURPLE);
        dueTodayLabel = new JLabel("0 tasks due today");
        dueTodayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dueTodayLabel.setForeground(ORANGE);
        nextDeadlineLabel = new JLabel("Next deadline: No active deadlines");
        nextDeadlineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nextDeadlineLabel.setForeground(MUTED);
        todayCard.add(todayDateLabel);
        todayCard.add(Box.createVerticalStrut(8));
        todayCard.add(dueTodayLabel);
        todayCard.add(Box.createVerticalStrut(7));
        todayCard.add(nextDeadlineLabel);
        bottomRow.add(todayCard);

        RoundedCardPanel dailyCard = createDashboardCard();
        dailyCard.setLayout(new BorderLayout(0, 10));
        JPanel dailyHeader = new JPanel(new BorderLayout());
        dailyHeader.setOpaque(false);
        dailyHeader.add(sectionTitle("Daily Tasks", "A fresh routine for today"), BorderLayout.WEST);
        dailyProgressLabel = new JLabel("0 / 5 complete");
        dailyProgressLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dailyProgressLabel.setForeground(PURPLE);
        dailyProgressLabel.setOpaque(true);
        dailyProgressLabel.setBackground(new Color(0xF1ECFB));
        dailyProgressLabel.setBorder(new EmptyBorder(7, 10, 7, 10));
        dailyHeader.add(dailyProgressLabel, BorderLayout.EAST);
        dailyCard.add(dailyHeader, BorderLayout.NORTH);
        dailyTaskList = new JPanel(new GridLayout(5, 1, 0, 5));
        dailyTaskList.setOpaque(false);
        dailyCard.add(dailyTaskList, BorderLayout.CENTER);
        bottomRow.add(dailyCard);
        page.add(bottomRow);
        page.add(Box.createVerticalStrut(10));

        JScrollPane pageScroll = new JScrollPane(page);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getViewport().setBackground(LIGHT_BG);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        add(pageScroll, BorderLayout.CENTER);

        updateHeaderDate();
        refresh();
        // Refresh date and deadline status once per minute without requiring the user to reopen the page.
        Timer clockTimer = new Timer(60000, e -> refresh());
        clockTimer.start();
    }

    private RoundedCardPanel createDashboardCard() {
        RoundedCardPanel card = new RoundedCardPanel();
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5DDF8)),
                new EmptyBorder(17, 18, 17, 18)));
        return card;
    }

    private JPanel sectionTitle(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(DARK_PURPLE);
        JLabel sub = new JLabel(subtitle);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(MUTED);
        panel.add(heading);
        panel.add(Box.createVerticalStrut(3));
        panel.add(sub);
        return panel;
    }

    private JLabel addStatCard(JPanel container, String title, String value, Color accent,
                               TaskWiseIcon.Type iconType) {
        RoundedCardPanel card = new RoundedCardPanel();
        card.setLayout(new BorderLayout(8, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5DDF8)),
                new EmptyBorder(12, 12, 12, 12)));
        card.setPreferredSize(new Dimension(190, 96));
        card.setMinimumSize(new Dimension(135, 90));
        JLabel icon = new JLabel(new TaskWiseIcon(iconType, accent, 20), SwingConstants.CENTER);
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(35, 35));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(MUTED);
        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 25));
        number.setForeground(DARK_PURPLE);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(heading);
        text.add(Box.createVerticalStrut(8));
        text.add(number);
        card.add(icon, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        container.add(card);
        return number;
    }

    private void styleDashboardTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(new Color(0x34245B));
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(0xEEEAF5));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0xEFE8FC));
        table.setSelectionForeground(DARK_PURPLE);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.getTableHeader().setForeground(DARK_PURPLE);
        table.getTableHeader().setBackground(new Color(0xF4F0FB));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setReorderingAllowed(false);

        upcomingCellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(selected ? Color.WHITE
                        : darkMode ? new Color(0xF4F1FA) : new Color(0x34245B));
                setBackground(selected ? (darkMode ? new Color(0x49366B) : new Color(0xEFE8FC))
                        : darkMode ? (row % 2 == 0 ? new Color(0x211D30) : new Color(0x292438))
                        : (row % 2 == 0 ? Color.WHITE : new Color(0xFAF8FD)));
                return this;
            }
        };
        upcomingCellRenderer.setOpaque(true);
        table.setDefaultRenderer(Object.class, upcomingCellRenderer);

        upcomingHeaderRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(source.getTableHeader().getFont());
                setForeground(darkMode ? new Color(0xF4F1FA) : DARK_PURPLE);
                setBackground(darkMode ? new Color(0x302943) : new Color(0xF4F0FB));
                return this;
            }
        };
        upcomingHeaderRenderer.setOpaque(true);
        upcomingHeaderRenderer.setBorder(new EmptyBorder(0, 0, 0, 0));
        table.getTableHeader().setDefaultRenderer(upcomingHeaderRenderer);
    }

    private void updateHeaderDate() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        greetingLabel.setText((now.getHour() < 12 ? "Good morning, " :
                now.getHour() < 17 ? "Good afternoon, " : "Good evening, ")
                + currentUser.getUsername() + "!");
        dateLabel.setText(now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy  •  h:mm a")));
        todayDateLabel.setText(now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
    }

    public void refresh() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::refresh);
            return;
        }

        try {
            int userId = currentUser.getId();
            ArrayList<Task> tasks = taskService.getTasksByUser(userId);
            int total = tasks.size();
            int pending = 0;
            int inProgress = 0;
            int completed = 0;
            int overdue = 0;
            int dueToday = 0;
            java.time.LocalDate today = java.time.LocalDate.now();
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDateTime nextDue = null;
            String nextTaskName = "";

            for (Task task : tasks) {
                String status = task.getStatus() == null ? "Pending" : task.getStatus().trim();
                if (status.equalsIgnoreCase("Completed")) completed++;
                else if (status.equalsIgnoreCase("In Progress")) inProgress++;
                else pending++;

                if (!status.equalsIgnoreCase("Completed") && task.getDeadline() != null
                        && !task.getDeadline().trim().isEmpty()) {
                    try {
                        java.time.LocalDateTime due = TaskWiseFormHelpers.parseDeadline(task.getDeadline());
                        if (due.isBefore(now)) overdue++;
                        if (due.toLocalDate().equals(today) && !due.isBefore(now)) dueToday++;
                        if (!due.isBefore(now) && (nextDue == null || due.isBefore(nextDue))) {
                            nextDue = due;
                            nextTaskName = task.getTaskName();
                        }
                    } catch (Exception ignored) {
                        // A malformed legacy deadline is skipped instead of breaking the whole dashboard.
                    }
                }
            }

            totalTasksLabel.setText(String.valueOf(total));
            pendingLabel.setText(String.valueOf(pending));
            inProgressLabel.setText(String.valueOf(inProgress));
            completedLabel.setText(String.valueOf(completed));
            overdueLabel.setText(String.valueOf(overdue));
            statusChart.setData(new int[]{pending, inProgress, completed});
            loadUpcomingDeadlines(tasks, now);
            loadDailyTasks(today);

            todayDateLabel.setText(now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
            dueTodayLabel.setText(dueToday + (dueToday == 1 ? " task due today" : " tasks due today"));
            overdueLabel.setText(String.valueOf(overdue));
            if (nextDue == null) {
                nextDeadlineLabel.setText("Next deadline: No future active deadlines");
            } else {
                nextDeadlineLabel.setText("Next: " + nextTaskName + "  •  "
                        + nextDue.format(DateTimeFormatter.ofPattern("MMM d, h:mm a")));
            }
            updateHeaderDate();
        } catch (Exception ex) {
            ex.printStackTrace();
            totalTasksLabel.setText("—");
            pendingLabel.setText("—");
            inProgressLabel.setText("—");
            completedLabel.setText("—");
            dailyTaskList.removeAll();
            JLabel error = new JLabel("Dashboard data could not be loaded.");
            error.setForeground(darkMode ? DARK_TEXT : MUTED);
            dailyTaskList.add(error);
            dailyTaskList.revalidate();
            dailyTaskList.repaint();
        }
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        dateLabel.setForeground(darkMode ? new Color(0xF4F1FA) : PURPLE);
        dailyProgressLabel.setForeground(darkMode ? new Color(0xD5C2FF) : PURPLE);
        dailyProgressLabel.setBackground(darkMode
                ? new Color(0x302943)
                : new Color(0xF1ECFB));
        dateLabel.setBackground(darkMode ? new Color(0x302943) : new Color(0xEEE8FA));
        dateLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(darkMode ? new Color(0x40364F) : new Color(0xEEE8FA)),
                new EmptyBorder(9, 13, 9, 13)));
        upcomingTable.setBackground(darkMode ? new Color(0x211D30) : Color.WHITE);
        upcomingTable.setForeground(darkMode ? new Color(0xF4F1FA) : new Color(0x34245B));
        upcomingTable.setGridColor(darkMode ? new Color(0x40364F) : new Color(0xEEEAF5));
        upcomingTable.setSelectionBackground(darkMode ? new Color(0x49366B) : new Color(0xEFE8FC));
        upcomingTable.setSelectionForeground(Color.WHITE);
        upcomingTable.getTableHeader().setBackground(
                darkMode ? new Color(0x302943) : new Color(0xF4F0FB));
        upcomingTable.getTableHeader().setForeground(
                darkMode ? new Color(0xF4F1FA) : DARK_PURPLE);
        upcomingTableScroll.setBackground(darkMode ? new Color(0x211D30) : Color.WHITE);
        upcomingTableScroll.getViewport().setBackground(darkMode ? new Color(0x211D30) : Color.WHITE);
        upcomingTableScroll.getVerticalScrollBar().setBackground(
                darkMode ? new Color(0x211D30) : Color.WHITE);
        upcomingTableScroll.setBorder(BorderFactory.createLineBorder(
                darkMode ? new Color(0x40364F) : new Color(0xEEEAF5)));
        upcomingTable.repaint();
        repaint();
    }

    private void loadDailyTasks(java.time.LocalDate today) {
        dailyTaskList.removeAll();

        String[] routine = {
                "Make your bed",
                "Brush your teeth",
                "Take a bath",
                "Eat breakfast",
                "Wash the dishes",
                "Sweep and mop the floor",
                "Clean your room",
                "Do the laundry",
                "Water the plants",
                "Take out the trash",
                "Prepare lunch",
                "Fold clean clothes",
                "Organize your belongings",
                "Buy groceries",
                "Prepare dinner"
        };

        ArrayList<String> shuffled = new ArrayList<>();
        Collections.addAll(shuffled, routine);
        long seed = today.toEpochDay() * 1009L + currentUser.getId() * 9176L;
        Collections.shuffle(shuffled, new Random(seed));

        Preferences preferences =
                Preferences.userNodeForPackage(DashboardPanel.class);
        String dateKey = today.toString();
        int completedCount = 0;

        for (int i = 0; i < 5; i++) {
            String taskName = shuffled.get(i);
            String preferenceKey = "daily-task-" + currentUser.getId()
                    + "-" + dateKey + "-" + i;
            boolean completed = preferences.getBoolean(preferenceKey, false);
            if (completed) completedCount++;

            JCheckBox item = new JCheckBox(taskName, completed);
            item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            item.setForeground(darkMode
                    ? (completed ? new Color(0xC2BBD1) : DARK_TEXT)
                    : (completed ? MUTED : DARK_PURPLE));
            item.setOpaque(false);
            item.setFocusPainted(false);
            item.setIconTextGap(6);
            item.setBorder(new EmptyBorder(4, 8, 4, 8));

            DailyTaskRow row = new DailyTaskRow(completed);
            row.setLayout(new BorderLayout());
            row.setBorder(new EmptyBorder(2, 8, 2, 8));
            row.add(item, BorderLayout.CENTER);
            item.addActionListener(e -> {
                preferences.putBoolean(preferenceKey, item.isSelected());
                boolean isComplete = item.isSelected();
                item.setForeground(darkMode
                        ? (isComplete ? new Color(0xC2BBD1) : DARK_TEXT)
                        : (isComplete ? MUTED : DARK_PURPLE));
                row.setCompleted(isComplete);
                updateDailyProgress(today, preferences);
            });
            dailyTaskList.add(row);
        }

        dailyProgressLabel.setText(completedCount + " / 5 complete");
        dailyTaskList.revalidate();
        dailyTaskList.repaint();
    }

    private void updateDailyProgress(java.time.LocalDate today, Preferences preferences) {
        int completedCount = 0;
        String dateKey = today.toString();
        for (int i = 0; i < 5; i++) {
            String preferenceKey = "daily-task-" + currentUser.getId()
                    + "-" + dateKey + "-" + i;
            if (preferences.getBoolean(preferenceKey, false)) completedCount++;
        }
        dailyProgressLabel.setText(completedCount + " / 5 complete");
    }

    private class DailyTaskRow extends JPanel {
        private boolean completed;

        DailyTaskRow(boolean completed) {
            this.completed = completed;
            setOpaque(false);
        }

        void setCompleted(boolean completed) {
            this.completed = completed;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(completed
                    ? (darkMode ? new Color(0x302943) : new Color(0xEAE6F7))
                    : (darkMode ? new Color(0x282334) : new Color(0xF7F4FC)));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
        }
    }

    private void loadUpcomingDeadlines(ArrayList<Task> tasks, java.time.LocalDateTime now) {
        DefaultTableModel model = (DefaultTableModel) upcomingTable.getModel();
        model.setRowCount(0);
        ArrayList<Task> active = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() == null || !task.getStatus().equalsIgnoreCase("Completed")) {
                if (task.getDeadline() != null && !task.getDeadline().trim().isEmpty()) active.add(task);
            }
        }
        Collections.sort(active, (a, b) -> {
            try {
                return TaskWiseFormHelpers.parseDeadline(a.getDeadline()).compareTo(
                        TaskWiseFormHelpers.parseDeadline(b.getDeadline()));
            } catch (Exception ex) { return 0; }
        });

        DateTimeFormatter display = DateTimeFormatter.ofPattern("MMM d, h:mm a");
        int shown = 0;
        for (Task task : active) {
            if (shown == 6) break;
            try {
                java.time.LocalDateTime due = TaskWiseFormHelpers.parseDeadline(task.getDeadline());
                String status = task.getStatus() == null ? "Pending" : task.getStatus();
                if (due.isBefore(now)) status = "Overdue";
                model.addRow(new Object[]{task.getTaskName(), due.format(display), status});
                shown++;
            } catch (Exception ignored) { }
        }
        if (shown == 0) {
            model.addRow(new Object[]{"No active deadlines", "Add a task with a due date", "—"});
        }
        resizeUpcomingColumnsToContent();
    }

    private void resizeUpcomingColumnsToContent() {
        for (int columnIndex = 0; columnIndex < upcomingTable.getColumnCount(); columnIndex++) {
            TableColumn column = upcomingTable.getColumnModel().getColumn(columnIndex);
            TableCellRenderer headerRenderer = upcomingTable.getTableHeader().getDefaultRenderer();
            Component header = headerRenderer.getTableCellRendererComponent(
                    upcomingTable, column.getHeaderValue(), false, false, -1, columnIndex);
            int headerWidth = header.getPreferredSize().width
                    + upcomingTable.getIntercellSpacing().width + 20;
            int preferredWidth = headerWidth;

            for (int row = 0; row < upcomingTable.getRowCount(); row++) {
                Component cell = upcomingTable.prepareRenderer(
                        upcomingTable.getCellRenderer(row, columnIndex), row, columnIndex);
                preferredWidth = Math.max(preferredWidth, cell.getPreferredSize().width
                        + upcomingTable.getIntercellSpacing().width + 20);
            }

            column.setMinWidth(headerWidth);
            column.setPreferredWidth(preferredWidth);
        }
    }
}

// =====================================================================
// CalendarPanel
// Monthly calendar with task deadlines and a selected-day task list.
// =====================================================================
class CalendarPanel extends JPanel {

    private static final Color LIGHT_BG = new Color(0xF7F5FC);
    private static final Color DARK_PURPLE = new Color(0x24164A);
    private static final Color PURPLE = new Color(0x7042C5);
    private static final Color MUTED = new Color(0x746B86);
    private static final Color GREEN = new Color(0x16A36A);
    private static final Color ORANGE = new Color(0xF2A900);
    private static final Color RED = new Color(0xE5484D);
    private static final Color DARK_BG = new Color(0x171522);
    private static final Color DARK_CARD = new Color(0x211D30);
    private static final Color DARK_SURFACE = new Color(0x302943);
    private static final Color DARK_BORDER = new Color(0x40364F);
    private static final Color DARK_TEXT = new Color(0xF4F1FA);
    private static final Color DARK_MUTED = new Color(0xC2BBD1);
    private static final Color DARK_ACCENT = new Color(0xD5C2FF);
    private static final Color DARK_GREEN = new Color(0x65D9A6);
    private static final Color DARK_ORANGE = new Color(0xFFD166);
    private static final Color DARK_RED = new Color(0xFF8A91);

    private final User currentUser;
    private final TaskService taskService = new TaskService();
    private final Map<LocalDate, ArrayList<Task>> tasksByDate = new HashMap<>();
    private final JPanel calendarGrid = new JPanel(new GridLayout(7, 7, 6, 6));
    private final JPanel taskListPanel = new JPanel();
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel monthSummaryLabel = new JLabel();
    private final JLabel selectedDateLabel = new JLabel();
    private final JLabel selectedDateSummaryLabel = new JLabel();
    private RoundedCardPanel calendarCard;
    private RoundedCardPanel selectedDayCard;
    private JPanel dayBanner;
    private JScrollPane taskScroll;
    private JButton previousButton;
    private JButton nextButton;
    private JButton todayButton;
    private boolean darkMode;
    private YearMonth displayedMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();

    public CalendarPanel(User user) {
        currentUser = user;
        setLayout(new BorderLayout(0, 18));
        setBackground(LIGHT_BG);
        setBorder(new EmptyBorder(26, 28, 28, 28));

        JPanel pageHeader = new JPanel(new BorderLayout());
        pageHeader.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Calendar");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(DARK_PURPLE);
        JLabel subtitle = new JLabel("Plan ahead and keep every deadline in view.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);
        pageHeader.add(heading, BorderLayout.WEST);
        add(pageHeader, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
        cards.setOpaque(false);
        calendarCard = (RoundedCardPanel) createCalendarCard();
        selectedDayCard = (RoundedCardPanel) createSelectedDayCard();
        cards.add(calendarCard);
        cards.add(selectedDayCard);
        add(cards, BorderLayout.CENTER);

        refresh();
    }

    private JPanel createCalendarCard() {
        RoundedCardPanel card = new RoundedCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5DDF8)),
                new EmptyBorder(18, 18, 16, 18)));

        JPanel cardHeading = new JPanel();
        cardHeading.setOpaque(false);
        cardHeading.setLayout(new BoxLayout(cardHeading, BoxLayout.Y_AXIS));
        JLabel sectionTitle = new JLabel("Your month");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_PURPLE);
        JLabel sectionSubtitle = new JLabel("Highlighted dates have task deadlines.");
        sectionSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sectionSubtitle.setForeground(MUTED);
        cardHeading.add(sectionTitle);
        cardHeading.add(Box.createVerticalStrut(3));
        cardHeading.add(sectionSubtitle);
        card.add(cardHeading, BorderLayout.NORTH);

        previousButton = monthButton("‹");
        nextButton = monthButton("›");
        todayButton = new JButton("Today");
        todayButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        todayButton.setForeground(PURPLE);
        todayButton.setBackground(new Color(0xF4F0FB));
        todayButton.setFocusPainted(false);
        todayButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5DDF8)),
                new EmptyBorder(5, 10, 5, 10)));
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        monthLabel.setForeground(DARK_PURPLE);
        JPanel monthControls = new JPanel(new BorderLayout(6, 0));
        monthControls.setOpaque(false);
        monthControls.add(previousButton, BorderLayout.WEST);
        monthControls.add(monthLabel, BorderLayout.CENTER);
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightControls.setOpaque(false);
        rightControls.add(todayButton);
        rightControls.add(nextButton);
        monthControls.add(rightControls, BorderLayout.EAST);

        calendarGrid.setOpaque(false);
        calendarGrid.setPreferredSize(new Dimension(340, 330));
        monthSummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        monthSummaryLabel.setForeground(MUTED);
        JPanel calendarContent = new JPanel(new BorderLayout(0, 10));
        calendarContent.setOpaque(false);
        calendarContent.add(monthControls, BorderLayout.NORTH);
        calendarContent.add(calendarGrid, BorderLayout.CENTER);
        calendarContent.add(monthSummaryLabel, BorderLayout.SOUTH);
        card.add(calendarContent, BorderLayout.CENTER);

        previousButton.addActionListener(e -> changeMonth(-1));
        nextButton.addActionListener(e -> changeMonth(1));
        todayButton.addActionListener(e -> {
            selectedDate = LocalDate.now();
            displayedMonth = YearMonth.from(selectedDate);
            renderCalendar();
        });
        return card;
    }

    private JPanel createSelectedDayCard() {
        RoundedCardPanel card = new RoundedCardPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5DDF8)),
                new EmptyBorder(18, 18, 16, 18)));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Deadlines on this day");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(DARK_PURPLE);
        JLabel subtitle = new JLabel("Choose a date to see its tasks and due times.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(3));
        titleBlock.add(subtitle);
        card.add(titleBlock, BorderLayout.NORTH);

        dayBanner = new JPanel(new BorderLayout(8, 4));
        dayBanner.setBackground(new Color(0xF4F0FB));
        dayBanner.setBorder(new EmptyBorder(12, 14, 12, 14));
        selectedDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        selectedDateLabel.setForeground(DARK_PURPLE);
        selectedDateSummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        selectedDateSummaryLabel.setForeground(PURPLE);
        dayBanner.add(selectedDateLabel, BorderLayout.NORTH);
        dayBanner.add(selectedDateSummaryLabel, BorderLayout.SOUTH);

        taskListPanel.setOpaque(false);
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskScroll = new JScrollPane(taskListPanel);
        taskScroll.setBorder(BorderFactory.createEmptyBorder());
        taskScroll.setOpaque(false);
        taskScroll.getViewport().setOpaque(false);
        taskScroll.getVerticalScrollBar().setUnitIncrement(14);

        JPanel dayContent = new JPanel(new BorderLayout(0, 12));
        dayContent.setOpaque(false);
        dayContent.add(dayBanner, BorderLayout.NORTH);
        dayContent.add(taskScroll, BorderLayout.CENTER);
        card.add(dayContent, BorderLayout.CENTER);
        return card;
    }

    private JButton monthButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 20));
        button.setForeground(DARK_PURPLE);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(0xE5DDF8)));
        button.setPreferredSize(new Dimension(34, 32));
        return button;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        Color text = darkMode ? DARK_TEXT : DARK_PURPLE;
        Color muted = darkMode ? DARK_MUTED : MUTED;
        monthLabel.setForeground(text);
        monthSummaryLabel.setForeground(muted);
        selectedDateLabel.setForeground(text);
        selectedDateSummaryLabel.setForeground(darkMode ? DARK_ACCENT : PURPLE);
        dayBanner.setBackground(darkMode ? DARK_SURFACE : new Color(0xF4F0FB));
        calendarCard.setBackground(darkMode ? DARK_CARD : Color.WHITE);
        selectedDayCard.setBackground(darkMode ? DARK_CARD : Color.WHITE);
        calendarCard.setBorder(calendarCardBorder(darkMode));
        selectedDayCard.setBorder(calendarCardBorder(darkMode));
        styleMonthButton(previousButton);
        styleMonthButton(nextButton);
        todayButton.setBackground(darkMode ? PURPLE : new Color(0xF4F0FB));
        todayButton.setForeground(darkMode ? Color.WHITE : PURPLE);
        todayButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(darkMode ? DARK_BORDER : new Color(0xE5DDF8)),
                new EmptyBorder(5, 10, 5, 10)));
        taskScroll.setBackground(darkMode ? DARK_CARD : Color.WHITE);
        taskScroll.getVerticalScrollBar().setBackground(darkMode ? DARK_CARD : Color.WHITE);
        setBackground(darkMode ? DARK_BG : LIGHT_BG);
        renderCalendar();
    }

    private javax.swing.border.Border calendarCardBorder(boolean dark) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(dark ? DARK_BORDER : new Color(0xE5DDF8)),
                new EmptyBorder(18, 18, 16, 18));
    }

    private void styleMonthButton(JButton button) {
        button.setBackground(darkMode ? DARK_CARD : Color.WHITE);
        button.setForeground(darkMode ? DARK_TEXT : DARK_PURPLE);
        button.setBorder(BorderFactory.createLineBorder(
                darkMode ? DARK_BORDER : new Color(0xE5DDF8)));
    }

    public void refresh() {
        try {
            tasksByDate.clear();
            for (Task task : taskService.getTasksByUser(currentUser.getId())) {
                LocalDate deadlineDate = deadlineDate(task);
                if (deadlineDate != null) {
                    tasksByDate.computeIfAbsent(deadlineDate, date -> new ArrayList<>()).add(task);
                }
            }
            renderCalendar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading calendar: " + ex.getMessage(),
                    "Calendar Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate deadlineDate(Task task) {
        String deadline = task.getDeadline();
        if (deadline == null || deadline.trim().length() < 10) return null;
        try {
            return LocalDate.parse(deadline.trim().substring(0, 10));
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void changeMonth(int offset) {
        displayedMonth = displayedMonth.plusMonths(offset);
        int dayOfMonth = Math.min(selectedDate.getDayOfMonth(), displayedMonth.lengthOfMonth());
        selectedDate = displayedMonth.atDay(dayOfMonth);
        renderCalendar();
    }

    private void renderCalendar() {
        monthLabel.setText(displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        calendarGrid.removeAll();
        String[] weekdays = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String weekday : weekdays) {
            JLabel label = new JLabel(weekday, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            label.setForeground(darkMode ? DARK_MUTED : MUTED);
            calendarGrid.add(label);
        }

        int firstDayOffset = displayedMonth.atDay(1).getDayOfWeek().getValue() % 7;
        LocalDate firstDate = displayedMonth.atDay(1).minusDays(firstDayOffset);
        int monthlyDeadlines = 0;
        for (int day = 0; day < 42; day++) {
            LocalDate date = firstDate.plusDays(day);
            ArrayList<Task> dueTasks = tasksByDate.get(date);
            int dueCount = dueTasks == null ? 0 : dueTasks.size();
            if (YearMonth.from(date).equals(displayedMonth)) monthlyDeadlines += dueCount;
            calendarGrid.add(createDayButton(date, dueCount));
        }
        monthSummaryLabel.setText(monthlyDeadlines + (monthlyDeadlines == 1
                ? " task deadline this month" : " task deadlines this month"));
        renderSelectedDay();
        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private JButton createDayButton(LocalDate date, int dueCount) {
        boolean selected = date.equals(selectedDate);
        boolean inMonth = YearMonth.from(date).equals(displayedMonth);
        boolean hasDeadlines = dueCount > 0;
        JButton button = new JButton();
        String textColor = selected ? "#FFFFFF" : darkMode
                ? (inMonth ? "#F4F1FA" : "#8F879E")
                : (inMonth ? "#24164A" : "#A8A2B5");
        String detailColor = selected ? "#F0E9FF" : hasDeadlines
                ? (darkMode ? "#D5C2FF" : "#7042C5")
                : (darkMode ? "#8F879E" : "#A8A2B5");
        String detail = hasDeadlines ? "● " + dueCount + " due" : "&nbsp;";
        button.setText("<html><div style='text-align:center;color:" + textColor + ";'>"
                + date.getDayOfMonth() + "<br><span style='font-size:9px;color:" + detailColor + ";'>"
                + detail + "</span></div></html>");
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setBackground(selected ? PURPLE : hasDeadlines
                ? (darkMode ? DARK_SURFACE : new Color(0xF4F0FB))
                : (darkMode ? DARK_CARD : Color.WHITE));
        Color borderColor = selected ? PURPLE
                : date.equals(LocalDate.now()) ? (darkMode ? DARK_ACCENT : PURPLE)
                : hasDeadlines ? (darkMode ? DARK_BORDER : new Color(0xD6C8F3))
                : (darkMode ? DARK_BORDER : new Color(0xEEEAF5));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, date.equals(LocalDate.now()) ? 2 : 1),
                new EmptyBorder(3, 2, 3, 2)));
        button.addActionListener(e -> {
            selectedDate = date;
            if (!YearMonth.from(date).equals(displayedMonth)) displayedMonth = YearMonth.from(date);
            renderCalendar();
        });
        return button;
    }

    private void renderSelectedDay() {
        selectedDateLabel.setText(selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")));
        ArrayList<Task> dueTasks = tasksByDate.get(selectedDate);
        int count = dueTasks == null ? 0 : dueTasks.size();
        selectedDateSummaryLabel.setText(count + (count == 1 ? " task deadline" : " task deadlines"));
        taskListPanel.removeAll();

        if (count == 0) {
            JLabel emptyTitle = new JLabel("Nothing due on this day");
            emptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
            emptyTitle.setForeground(darkMode ? DARK_TEXT : DARK_PURPLE);
            JLabel emptySubtitle = new JLabel("Enjoy a clear day, or select another date.");
            emptySubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            emptySubtitle.setForeground(darkMode ? DARK_MUTED : MUTED);
            emptyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptySubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            taskListPanel.add(Box.createVerticalStrut(18));
            taskListPanel.add(emptyTitle);
            taskListPanel.add(Box.createVerticalStrut(5));
            taskListPanel.add(emptySubtitle);
        } else {
            for (Task task : dueTasks) {
                taskListPanel.add(createDeadlineRow(task));
                taskListPanel.add(Box.createVerticalStrut(9));
            }
        }
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    private JPanel createDeadlineRow(Task task) {
        JPanel row = new JPanel(new BorderLayout(8, 5));
        row.setBackground(darkMode ? DARK_CARD : Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(darkMode ? DARK_BORDER : new Color(0xEEEAF5)),
                new EmptyBorder(10, 11, 10, 11)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        JLabel name = new JLabel(task.getTaskName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(darkMode ? DARK_TEXT : DARK_PURPLE);
        JLabel time = new JLabel(deadlineTime(task), SwingConstants.RIGHT);
        time.setFont(new Font("Segoe UI", Font.BOLD, 12));
        time.setForeground(darkMode ? DARK_ACCENT : PURPLE);
        JLabel details = new JLabel(task.getPriority() + " priority  •  " + task.getStatus());
        details.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        details.setForeground(priorityColor(task.getPriority()));

        row.add(name, BorderLayout.CENTER);
        row.add(time, BorderLayout.EAST);
        row.add(details, BorderLayout.SOUTH);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private String deadlineTime(Task task) {
        String deadline = task.getDeadline();
        if (deadline != null && deadline.trim().length() >= 16) {
            return deadline.trim().substring(11, 16);
        }
        return "All day";
    }

    private Color priorityColor(String priority) {
        if (priority == null) return MUTED;
        switch (priority.trim().toLowerCase()) {
            case "high": return darkMode ? DARK_RED : RED;
            case "medium": return darkMode ? DARK_ORANGE : ORANGE;
            case "low": return darkMode ? DARK_GREEN : GREEN;
            default: return darkMode ? DARK_MUTED : MUTED;
        }
    }
}

// =====================================================================
// TasksPanel
// User manages tasks: create, view, edit, delete, update status.
// Tasks sorted by earliest deadline first.
// =====================================================================
class TasksPanel extends JPanel {

    private static final Color SLATE_NAVY = new Color(0x24164A);
    private static final Color PURPLE_ACCENT = new Color(0x7042C5);
    private static final Color LIGHT_BG = new Color(0xF7F5FC);
    private static final Color WHITE = new Color(0xFFFFFF);
    private static final Color MUTED_SLATE = new Color(0x746B86);
    private static final Color DANGER_RED = new Color(0xE5484D);
    private static final Color SUCCESS_GREEN = new Color(0x16A36A);
    private static final Color LIGHT_SELECTION = new Color(0xE2D6F8);
    private static final Color DARK_BG = new Color(0x171522);
    private static final Color DARK_CARD = new Color(0x211D30);
    private static final Color DARK_SURFACE = new Color(0x302943);
    private static final Color DARK_BORDER = new Color(0x40364F);
    private static final Color DARK_TEXT = new Color(0xF4F1FA);
    private static final Color DARK_MUTED = new Color(0xC2BBD1);
    private static final Color DARK_SELECTION = new Color(0x49366B);

    private User currentUser;
    private TaskService taskService = new TaskService();

    private JTable table;
    private JScrollPane tableScroll;
    private JPanel tableCard;
    private DefaultTableModel model;
    private DefaultTableCellRenderer cellRenderer;
    private DefaultTableCellRenderer headerRenderer;
    private JButton btnAdd, btnEdit, btnDelete, btnStatus, btnRefresh, btnSearch;
    private JTextField searchField;
    private JComboBox<String> prioritySortBox;
    private JButton prioritySortArrow;
    private JLabel priorityLabel, searchLabel;
    private DefaultListCellRenderer priorityRenderer;
    private ArrayList<Task> currentTasks = new ArrayList<>();
    private boolean darkMode;

    public TasksPanel(User user) {
        this.currentUser = user;
        setBackground(LIGHT_BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header.
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_BG);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("My Tasks");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(SLATE_NAVY);

        JLabel subtitle = new JLabel("Plan, organize, and track your work");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED_SLATE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(LIGHT_BG);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        header.add(titlePanel, BorderLayout.WEST);
        JPanel sortControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortControls.setBackground(LIGHT_BG);
        priorityLabel = new JLabel("Priority:");
        priorityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        prioritySortBox = new JComboBox<>(new String[]{"High to Low", "Low to High"});
        prioritySortBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        prioritySortBox.setPreferredSize(new Dimension(130, 34));
        prioritySortBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                prioritySortArrow = new BasicArrowButton(SwingConstants.SOUTH);
                return prioritySortArrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds,
                    boolean hasFocus) {
                graphics.setColor(darkMode ? DARK_SURFACE : WHITE);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        priorityRenderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setText(value == null ? "" : value.toString());
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setOpaque(true);
                setForeground(darkMode ? Color.WHITE : SLATE_NAVY);
                setBackground(selected
                        ? (darkMode ? DARK_SELECTION : new Color(0xEFE8FC))
                        : (darkMode ? DARK_CARD : WHITE));
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        };
        prioritySortBox.setRenderer(priorityRenderer);
        sortControls.add(priorityLabel);
        sortControls.add(prioritySortBox);
        header.add(sortControls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Toolbar.
        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(LIGHT_BG);
        toolbar.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(LIGHT_BG);

        btnAdd = styleButton("Add Task", PURPLE_ACCENT);
        btnEdit = styleButton("Edit Task", new Color(0x334155));
        btnDelete = styleButton("Delete Task", DANGER_RED);
        btnStatus = styleButton("Update Status", SUCCESS_GREEN);
        btnRefresh = styleButton("Refresh", new Color(0x334155));

        left.add(btnAdd);
        left.add(btnEdit);
        left.add(btnDelete);
        left.add(btnStatus);
        left.add(btnRefresh);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(LIGHT_BG);
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(200, 34));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCBD5E1)),
                new EmptyBorder(6, 10, 6, 10)));
        btnSearch = styleButton("Search", new Color(0x334155));
        searchLabel = new JLabel("   Search:");
        right.add(searchLabel);
        right.add(searchField);
        right.add(btnSearch);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        JPanel contentArea = new JPanel(new BorderLayout(0, 12));
        contentArea.setBackground(LIGHT_BG);
        contentArea.add(toolbar, BorderLayout.NORTH);
        add(contentArea, BorderLayout.CENTER);

        // Table card.
        tableCard = new RoundedCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID", "Task Name", "Priority", "Status", "Deadline"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(46);
        table.setBackground(Color.WHITE);
        table.setForeground(new Color(0x24164A));
        table.setSelectionBackground(LIGHT_SELECTION);
        table.setSelectionForeground(new Color(0x24164A));
        table.setGridColor(new Color(0xEAE5F3));
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(0xF1ECFA));
        table.getTableHeader().setForeground(new Color(0x34245B));
        table.getTableHeader().setBorder(new EmptyBorder(0, 0, 0, 0));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setReorderingAllowed(false);
        cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(selected ? (darkMode ? Color.WHITE : SLATE_NAVY)
                        : darkMode ? DARK_TEXT : SLATE_NAVY);
                setBackground(selected ? (darkMode ? DARK_SELECTION : LIGHT_SELECTION)
                        : darkMode ? (row % 2 == 0 ? DARK_CARD : new Color(0x262136))
                        : (row % 2 == 0 ? WHITE : new Color(0xFAF8FD)));
                return this;
            }
        };
        cellRenderer.setOpaque(true);
        table.setDefaultRenderer(Object.class, cellRenderer);
        headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(source.getTableHeader().getFont());
                setForeground(darkMode ? DARK_TEXT : new Color(0x34245B));
                setBackground(darkMode ? DARK_SURFACE : new Color(0xF1ECFA));
                return this;
            }
        };
        headerRenderer.setOpaque(true);
        headerRenderer.setBorder(new EmptyBorder(0, 0, 0, 0));
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        tableScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        tableScroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));

        tableCard.add(tableScroll, BorderLayout.CENTER);
        contentArea.add(tableCard, BorderLayout.CENTER);

        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { refresh(); }
        });
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { addTask(); }
        });
        btnEdit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { editTask(); }
        });
        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { deleteTask(); }
        });
        btnStatus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { updateStatus(); }
        });
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { refresh(); }
        });
        prioritySortBox.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateStatusButton();
        });

        refresh();
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        Color background = darkMode ? DARK_BG : LIGHT_BG;
        Color card = darkMode ? DARK_CARD : WHITE;
        Color text = darkMode ? DARK_TEXT : SLATE_NAVY;
        Color border = darkMode ? DARK_BORDER : new Color(0xE2E8F0);

        setBackground(background);
        tableCard.setBackground(card);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                new EmptyBorder(16, 16, 16, 16)));
        table.setBackground(card);
        table.setForeground(text);
        table.setGridColor(darkMode ? DARK_BORDER : new Color(0xEAE5F3));
        table.setSelectionBackground(darkMode ? DARK_SELECTION : LIGHT_SELECTION);
        table.setSelectionForeground(darkMode ? Color.WHITE : SLATE_NAVY);
        table.getTableHeader().setBackground(darkMode ? DARK_SURFACE : new Color(0xF1ECFA));
        table.getTableHeader().setForeground(text);
        tableScroll.setBackground(card);
        tableScroll.getViewport().setBackground(card);
        tableScroll.getVerticalScrollBar().setBackground(card);
        tableScroll.getHorizontalScrollBar().setBackground(card);
        searchField.setBackground(darkMode ? DARK_SURFACE : WHITE);
        searchField.setForeground(text);
        searchField.setCaretColor(text);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(darkMode ? DARK_BORDER : new Color(0xCBD5E1)),
                new EmptyBorder(6, 10, 6, 10)));
        prioritySortBox.setBackground(darkMode ? DARK_SURFACE : WHITE);
        prioritySortBox.setForeground(text);
        prioritySortBox.setOpaque(true);
        prioritySortBox.setBorder(BorderFactory.createLineBorder(
                darkMode ? DARK_BORDER : new Color(0xE5DDF8)));
        prioritySortBox.setRenderer(priorityRenderer);
        prioritySortArrow.setBackground(darkMode ? DARK_SURFACE : WHITE);
        prioritySortArrow.setForeground(text);
        prioritySortArrow.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

        styleTaskButton(btnAdd, PURPLE_ACCENT);
        styleTaskButton(btnEdit, new Color(0x334155));
        styleTaskButton(btnDelete, DANGER_RED);
        styleTaskButton(btnStatus, SUCCESS_GREEN);
        styleTaskButton(btnRefresh, new Color(0x334155));
        styleTaskButton(btnSearch, new Color(0x334155));
        priorityLabel.setForeground(darkMode ? DARK_MUTED : MUTED_SLATE);
        searchLabel.setForeground(darkMode ? DARK_MUTED : MUTED_SLATE);
        repaint();
    }

    private void styleTaskButton(JButton button, Color lightColor) {
        button.setBackground(darkMode && lightColor.equals(new Color(0x334155))
                ? DARK_SURFACE : lightColor);
    }

    public void refresh() {
        try {
            ArrayList<Task> allTasks = taskService.getTasksByUser(currentUser.getId());
            sortTasksByPriority(allTasks);
            currentTasks = new ArrayList<>();
            model.setRowCount(0);
            String query = searchField == null ? "" : searchField.getText().trim().toLowerCase();
            for (Task t : allTasks) {
                if (!query.isEmpty() && !(t.getTaskName().toLowerCase().contains(query) || t.getDescription().toLowerCase().contains(query) || t.getStatus().toLowerCase().contains(query) || t.getPriority().toLowerCase().contains(query))) continue;
                currentTasks.add(t);
                model.addRow(new Object[]{
                        t.getId(), t.getTaskName(),
                        t.getPriority(), t.getStatus(),
                        t.getDeadline()
                });
            }
            updateStatusButton();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatusButton() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentTasks.size()
                && "In Progress".equalsIgnoreCase(currentTasks.get(row).getStatus())) {
            btnStatus.setText("Complete Task");
        } else {
            btnStatus.setText("Update Status");
        }
    }

    private void sortTasksByPriority(ArrayList<Task> tasks) {
        boolean highToLow = "High to Low".equals(prioritySortBox.getSelectedItem());
        Collections.sort(tasks, (first, second) -> {
            int firstRank = getPriorityRank(first.getPriority());
            int secondRank = getPriorityRank(second.getPriority());
            if (firstRank == 0 || secondRank == 0) {
                return firstRank == secondRank ? 0 : firstRank == 0 ? 1 : -1;
            }
            int comparison = Integer.compare(firstRank, secondRank);
            return highToLow ? -comparison : comparison;
        });
    }

    private int getPriorityRank(String priority) {
        if (priority == null) return 0;
        switch (priority.trim().toLowerCase()) {
            case "low": return 1;
            case "medium": return 2;
            case "high": return 3;
            default: return 0;
        }
    }

    private void addTask() {
        try {
            JTextField nameField = new JTextField(22);
            JTextArea descField = new JTextArea(3, 22);
            JComboBox<String> priorityBox = new JComboBox<>(new String[]{"Low", "Medium", "High"});
            JTextField dateField = new JTextField(java.time.LocalDate.now().plusDays(1).toString(), 12);
            JTextField timeField = new JTextField("17:00", 8);
            JPanel form = TaskWiseFormHelpers.buildFormPanel(
                    new String[]{"Task Name", "Description", "Priority", "Deadline Date (yyyy-MM-dd)", "Deadline Time (HH:mm)"},
                    new Component[]{nameField, new JScrollPane(descField), priorityBox, dateField, timeField});
            JPanel dialog = TaskWiseFormHelpers.buildTaskDialog(
                    "Create a task", "Add the details and choose when you want it done.", form);
            if (JOptionPane.showConfirmDialog(this, dialog, "Create New Task",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            String taskName = nameField.getText().trim();
            if (taskName.isEmpty()) throw new Exception("Task name is required.");
            String deadline = TaskWiseFormHelpers.combineDeadline(dateField.getText(), timeField.getText());
            String inviteCode = taskService.generateInvitationCode();
            taskService.addTask(new Task(currentUser.getId(), taskName, descField.getText().trim(),
                    (String) priorityBox.getSelectedItem(), "Pending", deadline,
                    inviteCode, currentUser.getId()));
            refresh();
            JOptionPane.showMessageDialog(this, "Task created successfully.",
                    "Task Added", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please check the task details.\n" + ex.getMessage(),
                    "Invalid Details", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editTask() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task to edit.");
            return;
        }
        Task task = currentTasks.get(row);
        if (task.getCreatedBy() != currentUser.getId()) {
            JOptionPane.showMessageDialog(this, "Only the task creator can edit task details.");
            return;
        }
        JTextField nameField = new JTextField(task.getTaskName(), 22);
        JTextArea descField = new JTextArea(task.getDescription(), 3, 22);
        JComboBox<String> priorityBox = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        priorityBox.setSelectedItem(task.getPriority());
        JTextField dateField = new JTextField(TaskWiseFormHelpers.deadlineDatePart(task.getDeadline()), 12);
        JTextField timeField = new JTextField(TaskWiseFormHelpers.deadlineTimePart(task.getDeadline()), 8);
        JPanel form = TaskWiseFormHelpers.buildFormPanel(
                new String[]{"Task Name", "Description", "Priority", "Deadline Date (yyyy-MM-dd)", "Deadline Time (HH:mm)"},
                new Component[]{nameField, new JScrollPane(descField), priorityBox, dateField, timeField});
        JPanel dialog = TaskWiseFormHelpers.buildTaskDialog(
                "Edit task", "Update the task details below.", form);
        if (JOptionPane.showConfirmDialog(this, dialog, "Edit Task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) throw new Exception("Task name is required.");
            String deadline = TaskWiseFormHelpers.combineDeadline(dateField.getText(), timeField.getText());
            taskService.updateTask(new Task(task.getId(), task.getAssignedUserId(), name,
                    descField.getText().trim(), (String) priorityBox.getSelectedItem(), task.getStatus(),
                    deadline, task.getInvitationCode(), task.getCreatedBy()));
            refresh();
            JOptionPane.showMessageDialog(this, "Task updated successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid date (yyyy-MM-dd) and time (HH:mm).\n" + ex.getMessage(),
                    "Invalid Details", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTask() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete task \"" + name + "\"?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            taskService.deleteTask(id, currentUser.getId());
            refresh();
            JOptionPane.showMessageDialog(this, "Task deleted successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task.");
            return;
        }
        Task task = currentTasks.get(row);
        if (task.getCreatedBy() != currentUser.getId() && task.getAssignedUserId() != currentUser.getId()) {
            JOptionPane.showMessageDialog(this, "You are not authorized to update this task.");
            return;
        }

        String status = task.getStatus() == null ? "Pending" : task.getStatus().trim();
        String newStatus;
        if ("Pending".equalsIgnoreCase(status)) {
            newStatus = "In Progress";
        } else if ("In Progress".equalsIgnoreCase(status)) {
            newStatus = "Completed";
        } else {
            newStatus = "Pending";
        }

        try {
            taskService.updateTaskStatus(task.getId(), newStatus);
            refresh();
            JOptionPane.showMessageDialog(this, "Task status updated.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton styleButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(brighter(taskButtonColor(bg)));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(taskButtonColor(bg));
            }
        });
        return b;
    }

    private Color taskButtonColor(Color lightColor) {
        return darkMode && lightColor.equals(new Color(0x334155)) ? DARK_SURFACE : lightColor;
    }

    private Color brighter(Color c) {
        return new Color(
                Math.min(255, c.getRed() + 30),
                Math.min(255, c.getGreen() + 30),
                Math.min(255, c.getBlue() + 30));
    }
}
