package com.studentanalytics.ui.components;

import java.awt.*;

/**
 * Modern medium-light professional UI theme constants and styling rules.
 * Navy blue, pure white, and vibrant blue accents.
 */
public final class UITheme {

    private UITheme() {}

    // Primary Colors
    public static final Color NAVY_DARK = new Color(15, 23, 42);      // #0F172A (Sidebar / brand)
    public static final Color NAVY_SIDEBAR = new Color(30, 41, 59);   // #1E293B (Sidebar background)
    public static final Color NAVY_HOVER = new Color(51, 65, 85);     // #334155 (Sidebar item hover)
    public static final Color NAVY_ACTIVE = new Color(37, 99, 235);   // #2563EB (Sidebar active / Brand Blue)

    // Backgrounds & Surfaces
    public static final Color BG_LIGHT = new Color(248, 250, 252);    // #F8FAFC (Main canvas)
    public static final Color CARD_BG = Color.WHITE;                  // #FFFFFF (Cards & tables)
    public static final Color CARD_BORDER = new Color(226, 232, 240); // #E2E8F0 (Subtle borders)
    public static final Color HEADER_BG = Color.WHITE;

    // Accent Colors
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);  // #2563EB (Primary button / active)
    public static final Color BLUE_HOVER = new Color(29, 78, 216);    // #1D4ED8
    public static final Color BLUE_LIGHT = new Color(239, 246, 255);  // #EFF6FF (Pill badge light blue)
    public static final Color SUCCESS_GREEN = new Color(16, 185, 129);// #10B981 (Pass / A+)
    public static final Color SUCCESS_LIGHT = new Color(236, 253, 245);
    public static final Color WARNING_AMBER = new Color(245, 158, 11);// #F59E0B (Borderline / C, D)
    public static final Color DANGER_RED = new Color(239, 68, 68);    // #EF4444 (Fail / Delete)
    public static final Color DANGER_LIGHT = new Color(254, 242, 242);
    public static final Color PURPLE_ACCENT = new Color(139, 92, 246);// #8B5CF6

    // Text Colors
    public static final Color TEXT_MAIN = new Color(15, 23, 42);      // #0F172A (Headings, primary text)
    public static final Color TEXT_MUTED = new Color(100, 116, 139);  // #64748B (Secondary / captions)
    public static final Color TEXT_LIGHT = new Color(203, 213, 225);  // #CBD5E1 (Sidebar text)

    // Table Colors
    public static final Color TABLE_HEADER_BG = new Color(241, 245, 249);
    public static final Color TABLE_ROW_ALT = new Color(248, 250, 252);
    public static final Color TABLE_SELECTION = new Color(219, 234, 254);
    public static final Color TABLE_GRID = new Color(241, 245, 249);

    // Fonts
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    /**
     * Helper to enable high quality anti-aliasing in Java2D.
     */
    public static void enableAntiAliasing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
