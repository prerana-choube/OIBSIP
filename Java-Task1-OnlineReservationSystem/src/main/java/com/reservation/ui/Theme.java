package com.reservation.ui;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

/**
 * Centralizes all colors, fonts, and FlatLaf styling constants.
 */
public final class Theme {
    // Palette: navy sidebar, soft light background, white cards, one blue accent
    public static final Color NAVY = new Color(0x0F, 0x1E, 0x36);
    public static final Color NAVY_HOVER = new Color(0x1B, 0x31, 0x56);
    public static final Color NAVY_ACTIVE = new Color(0x25, 0x42, 0x70);
    public static final Color SIDEBAR_TEXT = new Color(0xE8, 0xEE, 0xF7);
    public static final Color SIDEBAR_MUTED = new Color(0x9A, 0xAC, 0xC6);

    public static final Color BACKGROUND = new Color(0xF3, 0xF6, 0xFB);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xD8, 0xE0, 0xEC);

    public static final Color ACCENT = new Color(0x25, 0x63, 0xEB);
    public static final Color ACCENT_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color ACCENT_TEXT = Color.WHITE;

    public static final Color TEXT_PRIMARY = new Color(0x17, 0x20, 0x33);
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color ERROR = new Color(0xDC, 0x26, 0x26);
    public static final Color SUCCESS = new Color(0x15, 0x80, 0x3D);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_HOVER = new Color(0xB9, 0x1C, 0x1C);
    public static final Color FIELD_READONLY_BG = new Color(0xF1, 0xF5, 0xF9);

    // Typography (14 px base font)
    public static final int BASE_FONT_SIZE = 14;
    public static final Font FONT_BASE = new Font("Segoe UI", Font.PLAIN, BASE_FONT_SIZE);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, BASE_FONT_SIZE);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 18);

    // Rounded corners
    public static final int CORNER_ARC = 12;

    private Theme() {
    }

    /**
     * Installs FlatLaf Light and configures shared rounded corners, font, and accent colors.
     */
    public static void apply() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", FONT_BASE);
        UIManager.put("Component.arc", CORNER_ARC);
        UIManager.put("Button.arc", CORNER_ARC);
        UIManager.put("TextComponent.arc", CORNER_ARC);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ScrollPane.border", javax.swing.BorderFactory.createEmptyBorder());
    }
}
