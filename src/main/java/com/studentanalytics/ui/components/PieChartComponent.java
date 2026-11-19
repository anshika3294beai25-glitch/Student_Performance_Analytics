package com.studentanalytics.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Custom lightweight Java2D anti-aliased Donut / Pie Chart.
 * Demonstrates:
 * - Java2D arc drawing, anti-aliased geometry, legend rendering.
 */
public class PieChartComponent extends JComponent {

    private final Map<String, Long> data = new LinkedHashMap<>();
    private String title = "Distribution";

    // Standard palette for slices
    private final Color[] sliceColors = {
            new Color(16, 185, 129), // Emerald Green (A+)
            new Color(59, 130, 246), // Vibrant Blue (A)
            new Color(99, 102, 241), // Indigo (B)
            new Color(245, 158, 11), // Amber (C)
            new Color(249, 115, 22), // Orange (D)
            new Color(239, 68, 68),  // Crimson Red (F)
            new Color(139, 92, 246), // Purple
            new Color(20, 184, 166)  // Teal
    };

    public PieChartComponent() {
        setPreferredSize(new Dimension(380, 240));
        setMinimumSize(new Dimension(250, 180));
    }

    public void setData(String title, Map<String, Long> dataset) {
        this.title = title;
        this.data.clear();
        if (dataset != null) {
            this.data.putAll(dataset);
        }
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

        // Title
        g2.setColor(UITheme.TEXT_MAIN);
        g2.setFont(UITheme.FONT_SUBTITLE);
        g2.drawString(title, 16, 24);

        long total = data.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) {
            g2.setFont(UITheme.FONT_REGULAR);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("No analytical records to plot.", 20, height / 2);
            g2.dispose();
            return;
        }

        // Layout: Pie on left, Legend on right
        int pieDiameter = Math.min(width / 2, height - 60);
        int pieX = 20;
        int pieY = 35 + (height - 35 - pieDiameter) / 2;

        double curAngle = 90.0;
        int colorIdx = 0;

        for (Map.Entry<String, Long> entry : data.entrySet()) {
            long count = entry.getValue();
            if (count <= 0) continue;

            double arcAngle = (count / (double) total) * 360.0;
            Color sliceColor = sliceColors[colorIdx % sliceColors.length];

            g2.setColor(sliceColor);
            g2.fillArc(pieX, pieY, pieDiameter, pieDiameter, (int) Math.round(curAngle), (int) Math.round(-arcAngle));

            curAngle -= arcAngle;
            colorIdx++;
        }

        // Donut center hole
        int holeDiameter = (int) (pieDiameter * 0.55);
        int holeX = pieX + (pieDiameter - holeDiameter) / 2;
        int holeY = pieY + (pieDiameter - holeDiameter) / 2;
        g2.setColor(UITheme.CARD_BG);
        g2.fillOval(holeX, holeY, holeDiameter, holeDiameter);

        // Center total text
        g2.setColor(UITheme.TEXT_MAIN);
        g2.setFont(UITheme.FONT_BOLD);
        String totalText = String.valueOf(total);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(totalText, holeX + (holeDiameter - fm.stringWidth(totalText)) / 2, holeY + holeDiameter / 2 + 4);
        g2.setFont(UITheme.FONT_SMALL);
        g2.setColor(UITheme.TEXT_MUTED);
        String label = "Total";
        g2.drawString(label, holeX + (holeDiameter - g2.getFontMetrics().stringWidth(label)) / 2, holeY + holeDiameter / 2 + 18);

        // Legend on Right side
        int legendX = pieX + pieDiameter + 24;
        int legendY = 45;
        colorIdx = 0;

        g2.setFont(UITheme.FONT_SMALL);
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            if (legendY + 18 > height - 10) break; // Don't overflow

            Color sliceColor = sliceColors[colorIdx % sliceColors.length];
            g2.setColor(sliceColor);
            g2.fillRoundRect(legendX, legendY, 12, 12, 3, 3);

            g2.setColor(UITheme.TEXT_MAIN);
            double pct = (entry.getValue() / (double) total) * 100.0;
            String text = String.format("%s: %d (%.0f%%)", entry.getKey(), entry.getValue(), pct);
            g2.drawString(text, legendX + 18, legendY + 10);

            legendY += 20;
            colorIdx++;
        }

        g2.dispose();
    }
}
