package com.netguard.ui.pages;

import com.netguard.db.ScanRepository;
import com.netguard.model.ScanSession;
import com.netguard.ui.components.ThemeManager;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ThreatAnalysisPage {

    private final ScanRepository scanRepo = new ScanRepository();
    private final VBox root = new VBox();

    private PieChart                    pieChart;
    private LineChart<String, Number>   lineChart;
    private BarChart<String, Number>    barProtocol;
    private BarChart<String, Number>    barServices;

    public ThreatAnalysisPage() { buildUI(); }

    public Node getView() { return root; }

    public void refresh() {
        Thread t = new Thread(() -> {
            List<ScanSession> all = scanRepo.findAll();
            javafx.application.Platform.runLater(() -> updateCharts(all));
        });
        t.setDaemon(true);
        t.start();
    }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);

        Label lbTitle = new Label("Threat Analysis");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");
        Label lbSub = new Label("Historical analytics and attack distribution");
        lbSub.setStyle(ThemeManager.muted());

        // Time filter
        HBox filterRow = new HBox(4);
        ToggleGroup tg = new ToggleGroup();
        for (String label : new String[]{"24 Hours","7 Days","30 Days"}) {
            ToggleButton tb = new ToggleButton(label);
            tb.setToggleGroup(tg);
            tb.setStyle(
                "-fx-background-color:" + ThemeManager.getCard() + ";" +
                "-fx-border-color:" + ThemeManager.getBorder() + ";" +
                "-fx-border-radius:6;-fx-padding:5 14;" +
                "-fx-font-size:12px;-fx-cursor:hand;"
            );
            if (label.equals("24 Hours")) tb.setSelected(true);
            filterRow.getChildren().add(tb);
        }

        // Row 1: Pie + Line
        HBox row1 = new HBox(14);
        row1.setPrefHeight(240);

        pieChart = new PieChart();
        pieChart.setTitle("Threat Distribution");
        pieChart.setStyle("-fx-background-color:" + ThemeManager.getCard() + ";");
        pieChart.setPrefWidth(300);

        CategoryAxis xLine = new CategoryAxis();
        NumberAxis   yLine = new NumberAxis();
        lineChart = new LineChart<>(xLine, yLine);
        lineChart.setTitle("Threat Trend");
        lineChart.setStyle("-fx-background-color:" + ThemeManager.getCard() + ";");
        HBox.setHgrow(lineChart, Priority.ALWAYS);

        row1.getChildren().addAll(pieChart, lineChart);

        // Row 2: Bar charts
        HBox row2 = new HBox(14);
        row2.setPrefHeight(220);

        CategoryAxis xProto = new CategoryAxis();
        NumberAxis   yProto = new NumberAxis();
        barProtocol = new BarChart<>(xProto, yProto);
        barProtocol.setTitle("Attacks by Protocol");
        barProtocol.setLegendVisible(false);
        barProtocol.setStyle("-fx-background-color:" + ThemeManager.getCard() + ";");
        HBox.setHgrow(barProtocol, Priority.ALWAYS);

        CategoryAxis xSvc = new CategoryAxis();
        NumberAxis   ySvc = new NumberAxis();
        barServices = new BarChart<>(xSvc, ySvc);
        barServices.setTitle("Top Targeted Services");
        barServices.setLegendVisible(false);
        barServices.setStyle("-fx-background-color:" + ThemeManager.getCard() + ";");
        HBox.setHgrow(barServices, Priority.ALWAYS);

        row2.getChildren().addAll(barProtocol, barServices);

        root.getChildren().addAll(lbTitle, lbSub, filterRow, row1, row2);
        refresh();
    }

    private void updateCharts(List<ScanSession> all) {
        // Pie chart
        Map<String, Long> byType = all.stream()
            .filter(s -> s.getThreatType() != null)
            .collect(Collectors.groupingBy(
                ScanSession::getThreatType, Collectors.counting()
            ));

        pieChart.getData().clear();
        byType.forEach((type, count) ->
            pieChart.getData().add(new PieChart.Data(type, count))
        );
        if (byType.isEmpty()) {
            pieChart.getData().add(new PieChart.Data("No Data", 1));
        }

        // Bar: Protocol
        Map<String, Long> byProto = all.stream()
            .filter(s -> "anomaly".equals(s.getMlLabel()))
            .collect(Collectors.groupingBy(
                ScanSession::getProtocolType, Collectors.counting()
            ));

        XYChart.Series<String, Number> protoSeries = new XYChart.Series<>();
        byProto.forEach((proto, count) ->
            protoSeries.getData().add(new XYChart.Data<>(proto, count))
        );
        barProtocol.getData().setAll(protoSeries);

        // Bar: Services
        Map<String, Long> byService = all.stream()
            .filter(s -> "anomaly".equals(s.getMlLabel()))
            .collect(Collectors.groupingBy(
                ScanSession::getService, Collectors.counting()
            ));

        XYChart.Series<String, Number> svcSeries = new XYChart.Series<>();
        byService.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(8)
            .forEach(e -> svcSeries.getData().add(
                new XYChart.Data<>(e.getKey(), e.getValue())
            ));
        barServices.getData().setAll(svcSeries);

        // Line: Trend (last 10 scans grouped)
        XYChart.Series<String, Number> lineSeries = new XYChart.Series<>();
        lineSeries.setName("Threats");
        all.stream()
            .filter(s -> "anomaly".equals(s.getMlLabel()))
            .limit(10)
            .forEach(s -> lineSeries.getData().add(new XYChart.Data<>(
                s.getTimestamp() != null
                    ? s.getTimestamp().toLocalTime().toString().substring(0,5)
                    : "—",
                1
            )));
        lineChart.getData().setAll(lineSeries);
    }
}