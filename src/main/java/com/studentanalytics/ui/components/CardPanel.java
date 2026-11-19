package com.studentanalytics.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Modern rounded card container with crisp borders and clean background.
 */
public class CardPanel extends JPanel {

    private final int cornerRadius;
    private Color backgroundColor = UITheme.CARD_BG;
    private Color borderColor = UITheme.CARD_BORDER;

    public CardPanel() {
        this(12);
    }

    public CardPanel(int radius) {
        this.cornerRadius = radius;
        setOpaque(false);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public void setCardBackground(Color color) {
        this.backgroundColor = color;
        repaint();
    }

    public void setCardBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        int width = getWidth();
        int height = getHeight();

        // Draw card background
        g2.setColor(backgroundColor);
        g2.fillRoundRect(1, 1, width - 2, height - 2, cornerRadius, cornerRadius);

        // Draw crisp border
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawRoundRect(1, 1, width - 3, height - 3, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
