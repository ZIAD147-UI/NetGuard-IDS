/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.ui.components;

import javafx.scene.Scene;

/**
 * Manages Light/Dark mode across all pages.
 */
public class ThemeManager {

    private static boolean darkMode = false;

    // ── Colors ────────────────────────────────────
    public static final String ACCENT       = "#E8503A";
    public static final String SIDEBAR_BG   = "#1C1410";
    public static final String SIDEBAR_DARK = "#0F0C09";

    // Light
    public static final String BG_LIGHT     = "#F5F0E8";
    public static final String CARD_LIGHT   = "#FFFFFF";
    public static final String TEXT_LIGHT   = "#1C1410";
    public static final String MUTED_LIGHT  = "#8A8278";
    public static final String BORDER_LIGHT = "#E2DDD4";

    // Dark
    public static final String BG_DARK      = "#1C1410";
    public static final String CARD_DARK    = "#2A2420";
    public static final String TEXT_DARK    = "#F5F0E8";
    public static final String MUTED_DARK   = "#8A8278";
    public static final String BORDER_DARK  = "#3D3530";

    public static boolean isDarkMode() { return darkMode; }

    public static void setDarkMode(boolean dark) { darkMode = dark; }

    public static String getBg()     { return darkMode ? BG_DARK     : BG_LIGHT; }
    public static String getCard()   { return darkMode ? CARD_DARK   : CARD_LIGHT; }
    public static String getText()   { return darkMode ? TEXT_DARK   : TEXT_LIGHT; }
    public static String getMuted()  { return darkMode ? MUTED_DARK  : MUTED_LIGHT; }
    public static String getBorder() { return darkMode ? BORDER_DARK : BORDER_LIGHT; }
    public static String getSidebar(){ return darkMode ? SIDEBAR_DARK: SIDEBAR_BG; }

    public static String card(String extra) {
        return "-fx-background-color:" + getCard() + ";" +
               "-fx-border-color:" + getBorder() + ";" +
               "-fx-border-radius:10;" +
               "-fx-background-radius:10;" + extra;
    }

    public static String label() {
        return "-fx-text-fill:" + getText() + ";";
    }

    public static String muted() {
        return "-fx-text-fill:" + getMuted() + ";-fx-font-size:11px;";
    }
}