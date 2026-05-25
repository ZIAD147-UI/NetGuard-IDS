/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Left navigation sidebar.
 */
public class Sidebar extends VBox {

    private final List<Label> navItems = new ArrayList<>();
    private int activeIndex = 0;
    private Consumer<Integer> onNavigate;

    private static final String[] PAGES = {
        "Dashboard", "Network Scan", "Threat Analysis",
        "Scan History", "Reports", "About", "Settings"
    };

    public Sidebar(Consumer<Integer> onNavigate) {
        this.onNavigate = onNavigate;
        setStyle("-fx-background-color:" + ThemeManager.getSidebar() + ";" +
                 "-fx-pref-width:200;-fx-min-width:200;");
        setPrefHeight(Double.MAX_VALUE);

        // Brand
        VBox brand = buildBrand();
        getChildren().add(brand);

        // Nav items
        VBox nav = new VBox();
        nav.setPadding(new Insets(12, 0, 0, 0));
        VBox.setVgrow(nav, javafx.scene.layout.Priority.ALWAYS);

        for (int i = 0; i < PAGES.length; i++) {
            Label item = buildNavItem(PAGES[i], i);
            navItems.add(item);
            nav.getChildren().add(item);
        }
        getChildren().add(nav);

        setActive(0);
    }
    

    private VBox buildBrand() {
        VBox brand = new VBox(6);
        brand.setPadding(new Insets(20, 18, 16, 18));
        brand.setStyle("-fx-border-color: transparent transparent " +
                       "rgba(255,255,255,0.06) transparent;" +
                       "-fx-border-width:0 0 1 0;");

        // Icon
        VBox icon = new VBox();
        icon.setStyle("-fx-background-color:" + ThemeManager.ACCENT + ";" +
                      "-fx-background-radius:6;" +
                      "-fx-pref-width:32;-fx-pref-height:32;");

        Label lbName = new Label("NetGuard IDS");
        lbName.setStyle("-fx-text-fill:white;-fx-font-size:14px;" +
                        "-fx-font-weight:700;");

        Label lbSub = new Label("Intrusion Detection System");
        lbSub.setStyle("-fx-text-fill:#8A8278;-fx-font-size:10px;");

        brand.getChildren().addAll(icon, lbName, lbSub);
        return brand;
    }

    private Label buildNavItem(String text, int index) {
        Label item = new Label("● " + text);
        item.setPadding(new Insets(9, 18, 9, 18));
        item.setMaxWidth(Double.MAX_VALUE);
        item.setStyle("-fx-text-fill:#C4BDB4;-fx-font-size:13px;" +
                      "-fx-font-weight:500;-fx-cursor:hand;");

        item.setOnMouseClicked(e -> {
            setActive(index);
            if (onNavigate != null) onNavigate.accept(index);
        });

        item.setOnMouseEntered(e -> {
            if (index != activeIndex) {
                item.setStyle("-fx-text-fill:white;-fx-font-size:13px;" +
                              "-fx-font-weight:500;-fx-cursor:hand;" +
                              "-fx-background-color:rgba(255,255,255,0.05);");
            }
        });

        item.setOnMouseExited(e -> {
            if (index != activeIndex) {
                item.setStyle("-fx-text-fill:#C4BDB4;-fx-font-size:13px;" +
                              "-fx-font-weight:500;-fx-cursor:hand;");
            }
        });

        return item;
    }

    public void setActive(int index) {
        if (activeIndex < navItems.size()) {
            navItems.get(activeIndex).setStyle(
                "-fx-text-fill:#C4BDB4;-fx-font-size:13px;" +
                "-fx-font-weight:500;-fx-cursor:hand;");
        }
        activeIndex = index;
        navItems.get(index).setStyle(
            "-fx-text-fill:white;-fx-font-size:13px;" +
            "-fx-font-weight:500;-fx-cursor:hand;" +
            "-fx-background-color:rgba(232,80,58,0.12);" +
            "-fx-border-color: " + ThemeManager.ACCENT +
            " transparent transparent transparent;" +
            "-fx-border-width:0 0 0 2;");
    }
    public void setActiveSettings() {
    setActive(6);
}
}