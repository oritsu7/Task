package com.example.task;

import android.content.Context;
import android.content.SharedPreferences;

public class ThemeManager {
    private static final String PREFS_NAME = "task_theme_prefs";
    private static final String PREFIX = "color_";
    private static final String ICON_COLOR_KEY = "icon_color";

    private SharedPreferences prefs;
    private Context context;

    // Color keys
    private static final String TITLE_BG = "title_bg";
    private static final String APP_BG = "app_bg";
    private static final String TEXT_PRIMARY = "text_primary";
    private static final String TEXT_SECONDARY = "text_secondary";
    private static final String SURFACE_COLOR = "surface_color";
    private static final String SURFACE_LIGHT = "surface_light";
    private static final String PRIMARY_COLOR = "primary_color";
    private static final String SECONDARY_COLOR = "secondary_color";
    private static final String SVG_ICON_COLOR = "svg_icon_color";
    private static final String STATUS_BAR_COLOR = "status_bar_color";

    // Default colors (ARGB format as 0xAARRGGBB)
    private static final int DEFAULT_PRIMARY_COLOR = 0xFF6366F1;
    private static final int DEFAULT_SECONDARY_COLOR = 0xFF26C6DA;
    private static final int DEFAULT_BACKGROUND_COLOR = 0xFF0F0F1E;
    private static final int DEFAULT_SURFACE_COLOR = 0xFF1A1A2E;
    private static final int DEFAULT_SURFACE_LIGHT = 0xFF252545;
    private static final int DEFAULT_TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int DEFAULT_TEXT_SECONDARY = 0xFFB0B0C0;
    private static final int DEFAULT_SVG_ICON_COLOR = 0xFFFFFFFF; // White
    private static final int DEFAULT_STATUS_BAR_COLOR = 0xFF252545; // Same as surface light

    public ThemeManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Get colors with defaults
    public int getTitleBackgroundColor() {
        return getColor(PRIMARY_COLOR, DEFAULT_PRIMARY_COLOR);
    }

    public int getAppBackgroundColor() {
        return getColor(APP_BG, DEFAULT_BACKGROUND_COLOR);
    }

    public int getTextPrimaryColor() {
        return getColor(TEXT_PRIMARY, DEFAULT_TEXT_PRIMARY);
    }

    public int getTextSecondaryColor() {
        return getColor(TEXT_SECONDARY, DEFAULT_TEXT_SECONDARY);
    }

    public int getSurfaceColor() {
        return getColor(SURFACE_COLOR, DEFAULT_SURFACE_COLOR);
    }

    public int getSurfaceLightColor() {
        return getColor(SURFACE_LIGHT, DEFAULT_SURFACE_LIGHT);
    }

    public int getSecondaryColor() {
        return getColor(SECONDARY_COLOR, DEFAULT_SECONDARY_COLOR);
    }

    // Set colors from hex string (without #)
    public boolean setTitleBackgroundColor(String hexColor) {
        return setColorFromHex(PRIMARY_COLOR, hexColor);
    }

    public boolean setAppBackgroundColor(String hexColor) {
        return setColorFromHex(APP_BG, hexColor);
    }

    public boolean setTextPrimaryColor(String hexColor) {
        return setColorFromHex(TEXT_PRIMARY, hexColor);
    }

    public boolean setTextSecondaryColor(String hexColor) {
        return setColorFromHex(TEXT_SECONDARY, hexColor);
    }

    public boolean setSurfaceColor(String hexColor) {
        return setColorFromHex(SURFACE_COLOR, hexColor);
    }

    public boolean setSurfaceLightColor(String hexColor) {
        return setColorFromHex(SURFACE_LIGHT, hexColor);
    }

    public boolean setSecondaryColor(String hexColor) {
        return setColorFromHex(SECONDARY_COLOR, hexColor);
    }

    public int getSvgIconColor() {
        return getColor(SVG_ICON_COLOR, DEFAULT_SVG_ICON_COLOR);
    }

    public boolean setSvgIconColor(String hexColor) {
        return setColorFromHex(SVG_ICON_COLOR, hexColor);
    }

    public int getStatusBarColor() {
        return getColor(STATUS_BAR_COLOR, DEFAULT_STATUS_BAR_COLOR);
    }

    public boolean setStatusBarColor(String hexColor) {
        return setColorFromHex(STATUS_BAR_COLOR, hexColor);
    }

    // Helper to get color from preferences
    private int getColor(String key, int defaultValue) {
        return prefs.getInt(PREFIX + key, defaultValue);
    }

    // Helper to set color from hex string (without #)
    private boolean setColorFromHex(String key, String hexColor) {
        try {
            if (hexColor == null || hexColor.trim().isEmpty()) {
                return false;
            }

            String cleanHex = hexColor.trim();
            // Add alpha channel if not present
            if (cleanHex.length() == 6) {
                cleanHex = "FF" + cleanHex;
            } else if (cleanHex.length() != 8) {
                return false;
            }

            int color = (int) Long.parseLong(cleanHex, 16);
            prefs.edit().putInt(PREFIX + key, color).apply();
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Convert int color to hex string (6 chars, no #)
    public static String colorToHex(int color) {
        return String.format("%06X", color & 0xFFFFFF);
    }

    // Reset to defaults
    public void resetToDefaults() {
        prefs.edit().clear().apply();
    }

    // Get all current colors as Theme object
    public Theme getCurrentTheme() {
        return new Theme(
            getTitleBackgroundColor(),
            getAppBackgroundColor(),
            getTextPrimaryColor(),
            getTextSecondaryColor(),
            getSurfaceColor(),
            getSurfaceLightColor(),
            getSecondaryColor(),
            getSvgIconColor(),
            getStatusBarColor()
        );
    }

    // Theme data class
    public static class Theme {
        public int titleBg;
        public int appBg;
        public int textPrimary;
        public int textSecondary;
        public int surfaceColor;
        public int surfaceLight;
        public int secondaryColor;
        public int svgIconColor;
        public int statusBarColor;

        public Theme(int titleBg, int appBg, int textPrimary, int textSecondary,
                     int surfaceColor, int surfaceLight, int secondaryColor,
                     int svgIconColor, int statusBarColor) {
            this.titleBg = titleBg;
            this.appBg = appBg;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.surfaceColor = surfaceColor;
            this.surfaceLight = surfaceLight;
            this.secondaryColor = secondaryColor;
            this.svgIconColor = svgIconColor;
            this.statusBarColor = statusBarColor;
        }
    }
}
