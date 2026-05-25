/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Reusable stat card component for Dashboard and Reports.
 */
public class StatCard extends VBox {

    public StatCard(String title, String value, String note, String valueColor) {
        setStyle(ThemeManager.card("") +
                 "-fx-padding:16;-fx-pref-width:200;-fx-pref-height:90;");
        setSpacing(4);

        Label lbTitle = new Label(title.toUpperCase());
        lbTitle.setStyle("-fx-font-size:10px;-fx-font-weight:bold;" +
                         "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        Label lbValue = new Label(value);
        lbValue.setStyle("-fx-font-size:26px;-fx-font-weight:bold;" +
                         "-fx-font-family:'JetBrains Mono';" +
                         "-fx-text-fill:" + valueColor + ";");

        Label lbNote = new Label(note);
        lbNote.setStyle("-fx-font-size:11px;" +
                        "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        getChildren().addAll(lbTitle, lbValue, lbNote);
        VBox.setMargin(this, new Insets(0, 8, 0, 0));
    }
}
