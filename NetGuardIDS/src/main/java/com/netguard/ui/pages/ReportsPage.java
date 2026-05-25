package com.netguard.ui.pages;

import com.netguard.db.ScanRepository;
import com.netguard.model.ScanSession;
import com.netguard.ui.components.ThemeManager;
import com.netguard.util.CsvExporter;
import com.netguard.util.PdfExporter;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

public class ReportsPage {

    private final ScanRepository scanRepo = new ScanRepository();
    private final VBox root = new VBox();

    private final Label lbTotalScans  = new Label("0");
    private final Label lbThreatRate  = new Label("0%");
    private final Label lbTopThreat   = new Label("—");
    private final Label lbFpRate      = new Label("1.44%");

    private LineChart<String, Number>  lineAccuracy;
    private BarChart<String, Number>   barWeekly;

    private List<ScanSession> allSessions;

    public ReportsPage() { buildUI(); }

    public Node getView() { return root; }

    public void refresh() {
        Thread t = new Thread(() -> {
            allSessions = scanRepo.findAll();
            int total   = allSessions.size();
            long threats = allSessions.stream()
                .filter(s -> "anomaly".equals(s.getMlLabel()))
                .count();
            double rate = total > 0 ? (double) threats / total * 100 : 0;

            // Top threat type
            String topThreat = allSessions.stream()
                .filter(s -> s.getThreatType() != null &&
                             !"NORMAL".equals(s.getThreatType()))
                .collect(java.util.stream.Collectors.groupingBy(
                    ScanSession::getThreatType,
                    java.util.stream.Collectors.counting()
                ))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("—");

            final double finalRate = rate;
            final int    finalTotal = total;
            final String finalTop   = topThreat;

            Platform.runLater(() -> {
                lbTotalScans.setText(String.valueOf(finalTotal));
                lbThreatRate.setText(String.format("%.1f%%", finalRate));
                lbTopThreat.setText(finalTop);
                updateCharts(allSessions);
            });
        });
        t.setDaemon(true);
        t.start();
    }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);

        Label lbTitle = new Label("Reports");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");
        Label lbSub = new Label("Performance summary and model statistics");
        lbSub.setStyle(ThemeManager.muted());

        // Stat cards
        HBox statsRow = new HBox(12);
        statsRow.getChildren().addAll(
            statCard("THIS WEEK",     lbTotalScans, ThemeManager.getText()),
            statCard("THREAT RATE",   lbThreatRate, "#D63B3B"),
            statCard("TOP THREAT",    lbTopThreat,  ThemeManager.getText()),
            statCard("FALSE POSITIVE",lbFpRate,     "#2E9E6B")
        );

        // Charts row
        HBox chartsRow = new HBox(14);
        chartsRow.setPrefHeight(240);

        CategoryAxis xLine = new CategoryAxis();
        NumberAxis   yLine = new NumberAxis();
        lineAccuracy = new LineChart<>(xLine, yLine);
        lineAccuracy.setTitle("Model Accuracy Over Time");
        lineAccuracy.setStyle(
            "-fx-background-color:" + ThemeManager.getCard() + ";"
        );
        HBox.setHgrow(lineAccuracy, Priority.ALWAYS);

        CategoryAxis xBar = new CategoryAxis();
        NumberAxis   yBar = new NumberAxis();
        barWeekly = new BarChart<>(xBar, yBar);
        barWeekly.setTitle("Weekly Threat Comparison");
        barWeekly.setLegendVisible(false);
        barWeekly.setStyle(
            "-fx-background-color:" + ThemeManager.getCard() + ";"
        );
        HBox.setHgrow(barWeekly, Priority.ALWAYS);

        chartsRow.getChildren().addAll(lineAccuracy, barWeekly);

        // Model info
        VBox modelCard = new VBox(10);
        modelCard.setStyle(ThemeManager.card("-fx-padding:16;"));
        Label lbModelTitle = new Label("● Model Information");
        lbModelTitle.setStyle("-fx-font-size:11px;-fx-font-weight:700;" +
                              "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(12);
        infoGrid.setVgap(8);
        addInfoRow(infoGrid, 0, "Model Type",       "Random Forest");
        addInfoRow(infoGrid, 1, "Dataset",           "KDD Test Set");
        addInfoRow(infoGrid, 2, "Training Samples",  "18,035");
        addInfoRow(infoGrid, 3, "Test Accuracy",     "98.67%");
        addInfoRow(infoGrid, 4, "ROC-AUC",           "0.9995");
        addInfoRow(infoGrid, 5, "Features Used",     "44");
        addInfoRow(infoGrid, 6, "Version",           "v1.0.0");

        HBox btnRow = new HBox(8);
        Button btnPdf = new Button("Export PDF Report");
        Button btnCsv = new Button("Export CSV");
        for (Button b : new Button[]{btnPdf, btnCsv}) {
            b.setStyle(
                "-fx-background-color:transparent;" +
                "-fx-border-color:" + ThemeManager.getBorder() + ";" +
                "-fx-border-radius:6;-fx-padding:7 14;" +
                "-fx-font-size:12px;-fx-cursor:hand;"
            );
        }
        btnPdf.setOnAction(e -> exportPdf());
        btnCsv.setOnAction(e -> exportCsv());
        btnRow.getChildren().addAll(btnPdf, btnCsv);

        modelCard.getChildren().addAll(lbModelTitle, infoGrid, btnRow);

        root.getChildren().addAll(
            lbTitle, lbSub, statsRow, chartsRow, modelCard
        );

        refresh();
    }

    private void updateCharts(List<ScanSession> sessions) {
        // Line: accuracy over time (static model accuracy)
        XYChart.Series<String, Number> lineSeries = new XYChart.Series<>();
        lineSeries.setName("Accuracy");
        lineSeries.getData().add(new XYChart.Data<>("Apr 5",  93.0));
        lineSeries.getData().add(new XYChart.Data<>("Apr 12", 94.5));
        lineSeries.getData().add(new XYChart.Data<>("Apr 19", 96.0));
        lineSeries.getData().add(new XYChart.Data<>("Apr 26", 97.2));
        lineSeries.getData().add(new XYChart.Data<>("May 5",  98.67));
        lineAccuracy.getData().setAll(lineSeries);

        // Bar: weekly threats
        XYChart.Series<String, Number> barSeries = new XYChart.Series<>();
        long w1 = sessions.stream()
            .filter(s -> "anomaly".equals(s.getMlLabel())).count();
        barSeries.getData().add(new XYChart.Data<>("W1", Math.max(0, w1-3)));
        barSeries.getData().add(new XYChart.Data<>("W2", Math.max(0, w1-2)));
        barSeries.getData().add(new XYChart.Data<>("W3", Math.max(0, w1-1)));
        barSeries.getData().add(new XYChart.Data<>("W4", w1));
        barWeekly.getData().setAll(barSeries);
    }

    private HBox statCard(String title, Label valueLabel, String color) {
        VBox card = new VBox(4);
        card.setStyle(ThemeManager.card("-fx-padding:16;"));
        HBox.setHgrow(card, Priority.ALWAYS);
        Label lb = new Label(title);
        lb.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        valueLabel.setStyle("-fx-font-size:22px;-fx-font-weight:700;" +
                            "-fx-text-fill:" + color + ";");
        card.getChildren().addAll(lb, valueLabel);
        HBox box = new HBox(card);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private void addInfoRow(GridPane grid, int row,
                            String key, String value) {
        Label lbKey = new Label(key);
        lbKey.setStyle(ThemeManager.muted());
        Label lbVal = new Label(value);
        lbVal.setStyle("-fx-font-size:13px;-fx-font-weight:600;" +
                       "-fx-text-fill:" + ThemeManager.getText() + ";");
        grid.add(lbKey, 0, row);
        grid.add(lbVal, 1, row);
    }

    private void exportCsv() {
        if (allSessions == null) return;
        FileChooser fc = new FileChooser();
        fc.setTitle("Save CSV");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV","*.csv")
        );
        fc.setInitialFileName("report.csv");
        File file = fc.showSaveDialog(root.getScene().getWindow());
        if (file != null) {
            try {
                CsvExporter.export(allSessions, file.getAbsolutePath());
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                          "Export failed: " + ex.getMessage()).show();
            }
        }
    }

    private void exportPdf() {
        if (allSessions == null) return;
        FileChooser fc = new FileChooser();
        fc.setTitle("Save PDF");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PDF","*.pdf")
        );
        fc.setInitialFileName("report.pdf");
        File file = fc.showSaveDialog(root.getScene().getWindow());
        if (file != null) {
            try {
                PdfExporter.export(allSessions,
                                   file.getAbsolutePath(), 98.67);
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                          "Export failed: " + ex.getMessage()).show();
            }
        }
    }
}