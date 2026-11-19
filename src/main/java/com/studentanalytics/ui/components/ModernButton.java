package com.studentanalytics.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Custom modern styled button with hover and pressed visual feedback.
 */
public class ModernButton extends JButton {

    public enum ButtonType {
        PRIMARY(UITheme.PRIMARY_BLUE, UITheme.BLUE_HOVER, Color.WHITE),
        SECONDARY(new Color(241, 245, 249), new Color(226, 232, 240), UITheme.TEXT_MAIN),
        DANGER(UITheme.DANGER_RED, new Color(220, 38, 38), Color.WHITE),
        SUCCESS(UITheme.SUCCESS_GREEN, new Color(5, 150, 105), Color.WHITE);

        final Color baseColor;
        final Color hoverColor;
        final Color textColor;

        ButtonType(Color base, Color hover, Color text) {
            this.baseColor = base;
            this.hoverColor = hover;
            this.textColor = text;
        }
    }

    private final ButtonType type;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 8;

    public ModernButton(String text) {
        this(text, ButtonType.PRIMARY);
    }

    public ModernButton(String text, ButtonType type) {
        super(text);
        this.type = type;

        setFont(UITheme.FONT_BOLD);
        setForeground(type.textColor);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    isHovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        Color bg;
        if (!isEnabled()) {
            bg = new Color(226, 232, 240);
        } else if (isPressed) {
            bg = type.hoverColor.darker();
        } else if (isHovered) {
            bg = type.hoverColor;
        } else {
            bg = type.baseColor;
        }

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        // Border for secondary
        if (type == ButtonType.SECONDARY && isEnabled()) {
            g2.setColor(UITheme.CARD_BORDER);
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
