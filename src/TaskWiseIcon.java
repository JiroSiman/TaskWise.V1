import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class TaskWiseIcon implements Icon {

    public enum Type {
        DASHBOARD,
        TASK,
        CALENDAR,
        SETTINGS,
        LOGOUT,
        TOTAL_TASKS,
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        OVERDUE
    }

    private final Type type;
    private final Color color;
    private final int size;

    public TaskWiseIcon(Type type, Color color, int size) {
        this.type = type;
        this.color = color;
        this.size = size;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.translate(x, y);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.4f, size / 12.0f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        switch (type) {
            case DASHBOARD:
                drawDashboard(g2);
                break;
            case TASK:
            case TOTAL_TASKS:
                drawTasks(g2);
                break;
            case CALENDAR:
                drawCalendar(g2);
                break;
            case SETTINGS:
                drawSettings(g2);
                break;
            case LOGOUT:
                drawLogout(g2);
                break;
            case PENDING:
                drawClock(g2);
                break;
            case IN_PROGRESS:
                drawProgress(g2);
                break;
            case COMPLETED:
                drawCompleted(g2);
                break;
            case OVERDUE:
                drawOverdue(g2);
                break;
            default:
                break;
        }

        g2.dispose();
    }

    private void drawDashboard(Graphics2D g2) {
        int cell = size / 3;
        int offset = size / 5;
        g2.drawRoundRect(offset, offset, cell, cell, 3, 3);
        g2.drawRoundRect(size - offset - cell, offset, cell, cell, 3, 3);
        g2.drawRoundRect(offset, size - offset - cell, cell, cell, 3, 3);
        g2.drawRoundRect(size - offset - cell, size - offset - cell, cell, cell, 3, 3);
    }

    private void drawTasks(Graphics2D g2) {
        int left = size / 4;
        int top = size / 5;
        int width = size / 2;
        int height = size * 3 / 4;
        g2.drawRoundRect(left, top, width, height, 3, 3);
        g2.drawRoundRect(size / 3, size / 10, size / 3, size / 5, 3, 3);
        g2.drawLine(size / 3, size / 2, size * 2 / 3, size / 2);
        g2.drawLine(size / 3, size * 2 / 3, size * 2 / 3, size * 2 / 3);
    }

    private void drawCalendar(Graphics2D g2) {
        int left = size / 6;
        int top = size / 5;
        int width = size * 2 / 3;
        int height = size * 3 / 4;
        g2.drawRoundRect(left, top, width, height, 3, 3);
        g2.drawLine(left, size / 2, left + width, size / 2);
        g2.drawLine(size / 3, size / 10, size / 3, size / 3);
        g2.drawLine(size * 2 / 3, size / 10, size * 2 / 3, size / 3);
        g2.fillOval(size / 3, size * 3 / 5, 2, 2);
        g2.fillOval(size * 3 / 5, size * 3 / 5, 2, 2);
        g2.fillOval(size / 3, size * 3 / 4, 2, 2);
        g2.fillOval(size * 3 / 5, size * 3 / 4, 2, 2);
    }

    private void drawSettings(Graphics2D g2) {
        int center = size / 2;
        int innerRadius = size / 5;
        int outerRadius = size / 2 - 2;
        for (int spoke = 0; spoke < 8; spoke++) {
            double angle = Math.PI * spoke / 4;
            int x1 = center + (int) (Math.cos(angle) * innerRadius);
            int y1 = center + (int) (Math.sin(angle) * innerRadius);
            int x2 = center + (int) (Math.cos(angle) * outerRadius);
            int y2 = center + (int) (Math.sin(angle) * outerRadius);
            g2.drawLine(x1, y1, x2, y2);
        }
        int hole = size / 3;
        g2.drawOval(center - hole / 2, center - hole / 2, hole, hole);
    }

    private void drawLogout(Graphics2D g2) {
        int left = size / 7;
        int top = size / 6;
        int doorWidth = size / 2;
        int height = size * 2 / 3;
        g2.drawRoundRect(left, top, doorWidth, height, 2, 2);
        g2.drawLine(left + doorWidth / 2, top + 2, left + doorWidth / 2, top + height - 2);
        int centerY = size / 2;
        g2.drawLine(size / 2, centerY, size - 2, centerY);
        g2.drawLine(size * 2 / 3, size / 3, size - 2, centerY);
        g2.drawLine(size * 2 / 3, size * 2 / 3, size - 2, centerY);
    }

    private void drawClock(Graphics2D g2) {
        int inset = size / 6;
        g2.drawOval(inset, inset, size - inset * 2, size - inset * 2);
        g2.drawLine(size / 2, size / 3, size / 2, size / 2);
        g2.drawLine(size / 2, size / 2, size * 2 / 3, size * 3 / 5);
    }

    private void drawProgress(Graphics2D g2) {
        int inset = size / 6;
        g2.drawArc(inset, inset, size - inset * 2, size - inset * 2, 45, 270);
        int[] xPoints = {size * 3 / 4, size * 4 / 5, size * 2 / 3};
        int[] yPoints = {size / 4, size / 3, size / 3};
        g2.fillPolygon(xPoints, yPoints, 3);
    }

    private void drawCompleted(Graphics2D g2) {
        int inset = size / 6;
        g2.drawOval(inset, inset, size - inset * 2, size - inset * 2);
        g2.drawLine(size / 3, size / 2, size * 2 / 5, size * 2 / 3);
        g2.drawLine(size * 2 / 5, size * 2 / 3, size * 3 / 4, size / 3);
    }

    private void drawOverdue(Graphics2D g2) {
        int inset = size / 6;
        int[] xPoints = {size / 2, size - inset, inset};
        int[] yPoints = {inset, size - inset, size - inset};
        g2.drawPolygon(xPoints, yPoints, 3);
        g2.drawLine(size / 2, size / 3, size / 2, size * 3 / 5);
        g2.fillOval(size / 2 - 1, size * 2 / 3, 2, 2);
    }
}
