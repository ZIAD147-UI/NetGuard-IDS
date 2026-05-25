/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */package com.netguard.ui.components;

import com.netguard.model.ThreatResult;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Displays ML result: label, confidence, threat type, severity.
 */
public class ResultPanel extends VBox {

    private final Label  lbThreatName;
    private final Label  lbThreatDesc;
    private final ProgressBar pbConfidence;
    private final Label  lbConfidencePct;
    private final ProgressBar pbSeverity;
    private final Label  lbSeverityVal;
    private final Label  lbAttackVector;
    private final Label  lbProtocol;
    private final Label  lbStatus;

    public ResultPanel() {
        setStyle(ThemeManager.card("-fx-padding:16;"));
        setSpacing(10);

        Label title = new Label("● Analysis Result");
        title.setStyle("-fx-font-size:11px;-fx-font-weight:700;" +
                       "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        // Threat badge
        HBox badge = new HBox(10);
        badge.setStyle("-fx-background-color:rgba(214,59,59,0.08);" +
                       "-fx-border-color:rgba(214,59,59,0.2);" +
                       "-fx-border-radius:6;-fx-background-radius:6;" +
                       "-fx-padding:10;");

        VBox badgeText = new VBox(2);
        lbThreatName = new Label("—");
        lbThreatName.setStyle("-fx-font-size:13px;-fx-font-weight:700;" +
                              "-fx-text-fill:#D63B3B;");
        lbThreatDesc = new Label("Run a scan to see results");
        lbThreatDesc.setStyle("-fx-font-size:11px;" +
                              "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        badgeText.getChildren().addAll(lbThreatName, lbThreatDesc);
        badge.getChildren().add(badgeText);

        // Confidence bar
        VBox confBox = new VBox(4);
        HBox confLabel = new HBox();
        Label lbConfTitle = new Label("ML Confidence");
        lbConfTitle.setStyle(ThemeManager.muted());
        lbConfidencePct = new Label("—");
        lbConfidencePct.setStyle("-fx-font-weight:600;" +
                                 "-fx-text-fill:" + ThemeManager.getText() + ";");
        javafx.scene.layout.Region spacer1 = new javafx.scene.layout.Region();
        javafx.scene.layout.HBox.setHgrow(spacer1,
            javafx.scene.layout.Priority.ALWAYS);
        confLabel.getChildren().addAll(lbConfTitle, spacer1, lbConfidencePct);
        pbConfidence = new ProgressBar(0);
        pbConfidence.setMaxWidth(Double.MAX_VALUE);
        pbConfidence.setStyle("-fx-accent:#D63B3B;-fx-pref-height:5;");
        confBox.getChildren().addAll(confLabel, pbConfidence);

        // Severity bar
        VBox sevBox = new VBox(4);
        HBox sevLabel = new HBox();
        Label lbSevTitle = new Label("Threat Severity");
        lbSevTitle.setStyle(ThemeManager.muted());
        lbSeverityVal = new Label("—");
        lbSeverityVal.setStyle("-fx-font-weight:600;" +
                               "-fx-text-fill:#C97B1A;");
        javafx.scene.layout.Region spacer2 = new javafx.scene.layout.Region();
        javafx.scene.layout.HBox.setHgrow(spacer2,
            javafx.scene.layout.Priority.ALWAYS);
        sevLabel.getChildren().addAll(lbSevTitle, spacer2, lbSeverityVal);
        pbSeverity = new ProgressBar(0);
        pbSeverity.setMaxWidth(Double.MAX_VALUE);
        pbSeverity.setStyle("-fx-accent:#C97B1A;-fx-pref-height:5;");
        sevBox.getChildren().addAll(sevLabel, pbSeverity);

        // Details
        lbAttackVector = new Label("—");
        lbProtocol     = new Label("—");
        lbStatus       = new Label("—");

        VBox details = new VBox(4);
        details.getChildren().addAll(
            buildRow("Attack Vector", lbAttackVector),
            buildRow("Threat Type",   lbProtocol),
            buildRow("Status",        lbStatus)
        );

        getChildren().addAll(
            title, badge, confBox, sevBox, details
        );
    }

    public void update(ThreatResult result, String protocol) {
        boolean isAnomaly = result.isAnomaly();

        lbThreatName.setText(isAnomaly
            ? result.getThreatType().name() + " Detected"
            : "Normal Traffic");
        lbThreatName.setStyle("-fx-font-size:13px;-fx-font-weight:700;" +
            "-fx-text-fill:" + (isAnomaly ? "#D63B3B" : "#2E9E6B") + ";");

        lbThreatDesc.setText(result.getReason());

        double conf = result.getConfidence();
        pbConfidence.setProgress(conf);
        lbConfidencePct.setText(String.format("%.1f%%", conf * 100));

        double sevPct = switch (result.getSeverity()) {
            case CRITICAL -> 1.0;
            case HIGH     -> 0.8;
            case MEDIUM   -> 0.5;
            case LOW      -> 0.3;
            default       -> 0.0;
        };
        pbSeverity.setProgress(sevPct);
        lbSeverityVal.setText(result.getSeverity().name());

        lbAttackVector.setText(result.getReason());
        lbProtocol.setText(protocol);
        lbStatus.setText(isAnomaly ? "Block Recommended" : "Allow");
        lbStatus.setStyle("-fx-font-weight:600;-fx-text-fill:" +
            (isAnomaly ? "#D63B3B" : "#2E9E6B") + ";");
    }

    private HBox buildRow(String key, Label valueLabel) {
        HBox row = new HBox();
        row.setStyle("-fx-border-color: transparent transparent " +
                     ThemeManager.getBorder() + " transparent;" +
                     "-fx-border-width:0 0 1 0;-fx-padding:6 0;");
        Label lbKey = new Label(key);
        lbKey.setStyle(ThemeManager.muted());
        valueLabel.setStyle("-fx-font-size:12px;-fx-font-family:'JetBrains Mono';" +
                            "-fx-font-weight:500;-fx-text-fill:" +
                            ThemeManager.getText() + ";");
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        javafx.scene.layout.HBox.setHgrow(spacer,
            javafx.scene.layout.Priority.ALWAYS);
        row.getChildren().addAll(lbKey, spacer, valueLabel);
        return row;
    }
}
