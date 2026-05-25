/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.ui.components;

import com.netguard.model.ScanSession;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.util.List;

/**
 * Shows recent scan activity list.
 */
public class ActivityList extends VBox {

    public ActivityList() {
        setSpacing(0);
    }

    public void update(List<ScanSession> sessions) {
        getChildren().clear();
        for (ScanSession s : sessions) {
            getChildren().add(buildRow(s));
        }
    }

    private HBox buildRow(ScanSession s) {
        HBox row = new HBox(10);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));
        row.setStyle("-fx-border-color: transparent transparent " +
                     ThemeManager.getBorder() + " transparent;" +
                     "-fx-border-width:0 0 1 0;");

        boolean isAnomaly = "anomaly".equals(s.getMlLabel());
        String color = isAnomaly ? "#D63B3B" : "#2E9E6B";
        if ("PROBE".equals(s.getThreatType()) ||
            "R2L".equals(s.getThreatType())) {
            color = "#C97B1A";
        }

        Circle dot = new Circle(4);
        dot.setStyle("-fx-fill:" + color + ";");

        Label lbIp = new Label(s.getProtocolType() + " / " + s.getService());
        lbIp.setStyle("-fx-font-family:'JetBrains Mono';-fx-font-size:12px;" +
                      "-fx-font-weight:500;-fx-text-fill:" +
                      ThemeManager.getText() + ";");
        javafx.scene.layout.HBox.setHgrow(lbIp,
            javafx.scene.layout.Priority.ALWAYS);

        String typeText = isAnomaly
            ? (s.getThreatType() != null ? s.getThreatType() : "Anomaly")
            : "Normal";
        Label lbType = new Label(typeText);
        lbType.setStyle("-fx-font-size:11px;-fx-font-weight:600;" +
                        "-fx-text-fill:" + color + ";");

        Label lbTime = new Label(
            s.getTimestamp() != null
                ? s.getTimestamp().toLocalTime().toString().substring(0, 5)
                : "—");
        lbTime.setStyle("-fx-font-size:11px;-fx-text-fill:" +
                        ThemeManager.getMuted() + ";");

        row.getChildren().addAll(dot, lbIp, lbType, lbTime);
        return row;
    }
}
