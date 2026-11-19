package com.studentanalytics.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Custom lightweight Java2D anti-aliased Bar Chart.
 * Demonstrates:
 * - Java2D Graphics: Graphics2D, RenderingHints, GradientPaint, RoundRectangle2D.
 * - Dynamic data visualization updating automatically with academic calculations.
 */
public class BarChartComponent extends JComponent {

    private final Map<String, Double> data = new LinkedHashMap<>();
    private String title = "Chart";
    private double maxScale = 100.0;
    private Color barColorStart = new Color(37, 99, 235);
    private Color barColorEnd = new Color(96, 165, 250);

    public BarChartComponent() {
        setPreferredSize(new Dimension(380, 240));
        setMinimumSize(new Dimension(250, 180));
    }

    public void setData(String title, Map<String, Double> dataset, double maxScale) {
        this.title = title;
        this.data.clear();
        if (dataset != null) {
            this.data.putAll(dataset);
        }
        this.maxScale = maxScale > 0 ? maxScale : 100.0;
        repaint();
    }

    public void setBarGradient(Color start, Color end) {
        this.barColorStart = start;
        this.barColorEnd = end;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        int width = getWidth();
        int height = getHeight();

        // Background
        g2.setColor(UITheme.CARD_BG);
        g2.fillRoundRect(0, 0, width, height, 12, 12);
        g2.setColor(UITheme.CARD_BORDER);
        g2.drawRoundRect(0, 0, width - 1, height - 1, 12, 12);

        // Chart Title
        g2.setColor(UITheme.TEXT_MAIN);
        g2.setFont(UITheme.FONT_SUBTITLE);
        g2.drawString(title, 16, 24);

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_REGULAR);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("No analytical data available to plot.", 20, height / 2);
            g2.dispose();
            return;
        }

        // Layout bounds
        int topPadding = 45;
        int bottomPadding = 35;
        int leftPadding = 30;
        int rightPadding = 20;

        int plotWidth = width - leftPadding - rightPadding;
        int plotHeight = height - topPadding - bottomPadding;

        // Draw horizontal grid lines
        g2.setColor(UITheme.TABLE_GRID);
        g2.setStroke(new BasicStroke(1.0f));
        for (int i = 0; i <= 4; i++) {
            int y = topPadding + (plotHeight * i / 4);
            g2.drawLine(leftPadding, y, width - rightPadding, y);

            // Scale label
            double val = maxScale * (4 - i) / 4.0;
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(String.format("%.0f", val), 4, y + 4);
        }

        int count = data.size();
        int availableBarSpace = plotWidth / count;
        int barWidth = Math.max(16, Math.min(48, availableBarSpace - 16));

        int index = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String label = entry.getKey();
            double value = Math.max(0.0, Math.min(entry.getValue(), maxScale));

            int barHeight = (int) Math.round((value / maxScale) * plotHeight);
            int x = leftPadding + (index * availableBarSpace) + (availableBarSpace - barWidth) / 2;
            int y = topPadding + plotHeight - barHeight;

            // Draw bar with gradient
            GradientPaint gp = new GradientPaint(x, y, barColorStart, x, y + barHeight, barColorEnd);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Double(x, y, barWidth, barHeight, 6, 6));

            // Draw value text above bar
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_MAIN);
            String valStr = String.format("%.1f", entry.getValue());
            FontMetrics fm = g2.getFontMetrics();
            int strW = fm.stringWidth(valStr);
            g2.drawString(valStr, x + (barWidth - strW) / 2, Math.max(topPadding - 4, y - 4));

            // Draw category label below axis
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_MUTED);
            String shortLabel = label.length() > 9 ? label.substring(0, 7) + ".." : label;
            int labelW = fm.stringWidth(shortLabel);
            g2.drawString(shortLabel, x + (barWidth - labelW) / 2, height - 12);

            index++;
        }

        g2.dispose();
    }
}
