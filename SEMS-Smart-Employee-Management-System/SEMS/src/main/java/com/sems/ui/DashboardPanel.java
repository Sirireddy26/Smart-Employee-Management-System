package com.sems.ui;

import com.sems.service.DashboardService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Landing page for Admin/HR users: at-a-glance KPIs plus a simple headcount-by-department bar chart. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final DashboardService dashboardService = new DashboardService();
    private final JPanel cardsRow = new JPanel(new GridLayout(1, 4, 16, 0));
    private final ChartPanel chartPanel = new ChartPanel();

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 20));
        setOpaque(false);

        JLabel heading = UITheme.heading("Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        cardsRow.setOpaque(false);
        cardsRow.setPreferredSize(new Dimension(100, 120));

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(cardsRow, BorderLayout.NORTH);

        JPanel chartCard = UITheme.card();
        chartCard.setLayout(new BorderLayout());
        JLabel chartTitle = UITheme.sectionLabel("HEADCOUNT BY DEPARTMENT");
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);
        center.add(chartCard, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    @Override
    public void onShow() {
        refreshData();
    }

    private void refreshData() {
        cardsRow.removeAll();
        try {
            int totalEmployees = dashboardService.getTotalEmployees();
            int totalDepartments = dashboardService.getTotalDepartments();
            double attendancePct = dashboardService.getTodaysAttendancePercentage();
            int pendingLeave = dashboardService.getPendingLeaveCount();

            cardsRow.add(statCard("Total Employees", String.valueOf(totalEmployees), UITheme.CYAN));
            cardsRow.add(statCard("Departments", String.valueOf(totalDepartments), UITheme.AMBER));
            cardsRow.add(statCard("Today's Attendance", String.format("%.0f%%", attendancePct), UITheme.GREEN));
            cardsRow.add(statCard("Pending Leave Requests", String.valueOf(pendingLeave), UITheme.RED));

            chartPanel.setData(dashboardService.getHeadcountByDepartment());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load dashboard data: " + ex.getMessage());
        }
        cardsRow.revalidate();
        cardsRow.repaint();
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accent);

        JLabel captionLabel = new JLabel(label);
        captionLabel.setFont(UITheme.FONT_BODY);
        captionLabel.setForeground(UITheme.TEXT_SECONDARY);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(captionLabel, BorderLayout.SOUTH);
        return card;
    }

    /** Minimal hand-rolled bar chart -- no charting library dependency required. */
    private static class ChartPanel extends JPanel {
        private List<Object[]> data;

        void setData(List<Object[]> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 40;
            int chartHeight = height - padding * 2;
            int barCount = data.size();
            int gap = 24;
            int barWidth = Math.max(20, (width - padding * 2 - gap * (barCount - 1)) / Math.max(1, barCount));

            int maxCount = 1;
            for (Object[] row : data) {
                maxCount = Math.max(maxCount, (Integer) row[1]);
            }

            int x = padding;
            for (Object[] row : data) {
                String name = (String) row[0];
                int count = (Integer) row[1];
                int barHeight = (int) ((count / (double) maxCount) * (chartHeight - 20));
                int y = height - padding - barHeight;

                g2.setColor(UITheme.CYAN_DARK);
                g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);
                g2.setColor(UITheme.CYAN);
                g2.drawRoundRect(x, y, barWidth, barHeight, 8, 8);

                g2.setColor(UITheme.TEXT_PRIMARY);
                g2.setFont(UITheme.FONT_BODY_BOLD);
                String countStr = String.valueOf(count);
                int strWidth = g2.getFontMetrics().stringWidth(countStr);
                g2.drawString(countStr, x + barWidth / 2 - strWidth / 2, y - 6);

                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.setFont(UITheme.FONT_BODY);
                drawWrappedLabel(g2, name, x, height - padding + 16, barWidth);

                x += barWidth + gap;
            }
        }

        private void drawWrappedLabel(Graphics2D g2, String text, int x, int y, int width) {
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(text) <= width + 20) {
                g2.drawString(text, x, y);
                return;
            }
            // Simple truncate with ellipsis for long department names.
            String shortened = text;
            while (fm.stringWidth(shortened + "...") > width + 20 && shortened.length() > 3) {
                shortened = shortened.substring(0, shortened.length() - 1);
            }
            g2.drawString(shortened + "...", x, y);
        }
    }
}
