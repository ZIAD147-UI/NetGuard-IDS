package com.netguard.ui.pages;

import com.netguard.core.FeaturePreprocessor;
import com.netguard.core.RuleEngine;
import com.netguard.db.ScanRepository;
import com.netguard.model.NetworkFeatures;
import com.netguard.model.ScanSession;
import com.netguard.model.ThreatResult;
import com.netguard.socket.MLSocketClient;
import com.netguard.socket.SocketMessage;
import com.netguard.ui.components.ResultPanel;
import com.netguard.ui.components.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class NetworkScanPage {

    private final int              userId;
    private final ScanRepository   scanRepo     = new ScanRepository();
    private final MLSocketClient   socketClient = new MLSocketClient();
    private final RuleEngine       ruleEngine   = new RuleEngine();
    private final FeaturePreprocessor preprocessor = new FeaturePreprocessor();

    private final VBox        root       = new VBox();
    private final ResultPanel resultPanel = new ResultPanel();
    private BarChart<String, Number> featChart;

    // Section 1
    private ComboBox<String> cbProtocol, cbService, cbFlag, cbLoggedIn;
    private TextField tfDuration, tfSrcBytes, tfDstBytes, tfCount;

    // Section 2
    private TextField tfSrvCount, tfSerrorRate, tfSrvSerrorRate;
    private TextField tfRerrorRate, tfSrvRerrorRate;
    private TextField tfSameSrvRate, tfDiffSrvRate, tfSrvDiffHostRate;

    // Section 3
    private TextField tfDstHostCount, tfDstHostSrvCount;
    private TextField tfDstHostSameSrvRate, tfDstHostDiffSrvRate;
    private TextField tfDstHostSameSrcPortRate, tfDstHostSrvDiffHostRate;
    private TextField tfDstHostSerrorRate, tfDstHostSrvSerrorRate;
    private TextField tfDstHostRerrorRate, tfDstHostSrvRerrorRate;

    // Section 4
    private TextField tfNumFailedLogins, tfNumCompromised;
    private ComboBox<String> cbIsGuestLogin;
    private TextField tfHot, tfWrongFragment, tfNumAccessFiles;

    private ThreatResult    lastResult;
    private NetworkFeatures lastFeatures;

    public NetworkScanPage(int userId) {
        this.userId = userId;
        buildUI();
    }

    public Node getView() { return root; }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);

        Label lbTitle = new Label("Network Scan");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");
        Label lbSub = new Label("Advanced feature input — full KDD feature set");
        lbSub.setStyle(ThemeManager.muted());

        // Preset buttons
        HBox presets = buildPresets();

        // Main content
        HBox contentRow = new HBox(14);
        VBox.setVgrow(contentRow, Priority.ALWAYS);

        // Form (scrollable)
        ScrollPane scroll = new ScrollPane(buildForm());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;" +
                        "-fx-background:transparent;");
        HBox.setHgrow(scroll, Priority.ALWAYS);

        // Right panel
        VBox rightPanel = new VBox(14);
        rightPanel.setPrefWidth(320);
        rightPanel.setMinWidth(320);

        // Feature importance chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis   yAxis = new NumberAxis();
        featChart = new BarChart<>(xAxis, yAxis);
        featChart.setTitle("Feature Importance");
        featChart.setPrefHeight(220);
        featChart.setLegendVisible(false);
        featChart.setStyle("-fx-background-color:" +
                           ThemeManager.getCard() + ";");

        Button btnSave = new Button("Save to Database");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setStyle(
            "-fx-background-color:#3D3530;-fx-text-fill:#C4BDB4;" +
            "-fx-font-size:12px;-fx-font-weight:700;" +
            "-fx-padding:10;-fx-background-radius:6;-fx-cursor:hand;"
        );
        btnSave.setOnAction(e -> saveToDatabase());

        rightPanel.getChildren().addAll(resultPanel, featChart, btnSave);
        contentRow.getChildren().addAll(scroll, rightPanel);

        root.getChildren().addAll(lbTitle, lbSub, presets, contentRow);
    }

    private HBox buildPresets() {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);

        Label lb = new Label("Quick Presets:");
        lb.setStyle(ThemeManager.muted());

        String[] names = {"DoS Sample","Port Scan","Normal Traffic",
                          "R2L Sample","U2R Sample"};
        box.getChildren().add(lb);

        for (String name : names) {
            Button btn = new Button(name);
            btn.setStyle(
                "-fx-background-color:transparent;" +
                "-fx-border-color:" + ThemeManager.getBorder() + ";" +
                "-fx-border-radius:20;-fx-padding:4 12;" +
                "-fx-font-size:11px;-fx-font-weight:600;-fx-cursor:hand;"
            );
            btn.setOnAction(e -> applyPreset(name));
            box.getChildren().add(btn);
        }
        return box;
    }

    private VBox buildForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(0, 4, 0, 0));

        cbProtocol = new ComboBox<>();
        cbProtocol.getItems().addAll("tcp","udp","icmp");
        cbProtocol.setValue("tcp");

        cbService = new ComboBox<>();
        cbService.getItems().addAll("http","ftp","smtp","telnet",
                                     "ssh","private","domain_u","other");
        cbService.setValue("http");

        cbFlag = new ComboBox<>();
        cbFlag.getItems().addAll("SF","S0","REJ","RSTO","RSTR","SH");
        cbFlag.setValue("SF");

        cbLoggedIn = new ComboBox<>();
        cbLoggedIn.getItems().addAll("0","1");
        cbLoggedIn.setValue("0");

        cbIsGuestLogin = new ComboBox<>();
        cbIsGuestLogin.getItems().addAll("0","1");
        cbIsGuestLogin.setValue("0");

        tfDuration   = tf("0"); tfSrcBytes   = tf("0");
        tfDstBytes   = tf("0"); tfCount      = tf("0");
        tfSrvCount   = tf("0"); tfSerrorRate  = tf("0.0");
        tfSrvSerrorRate = tf("0.0"); tfRerrorRate = tf("0.0");
        tfSrvRerrorRate = tf("0.0"); tfSameSrvRate = tf("0.0");
        tfDiffSrvRate = tf("0.0"); tfSrvDiffHostRate = tf("0.0");
        tfDstHostCount = tf("0"); tfDstHostSrvCount = tf("0");
        tfDstHostSameSrvRate = tf("0.0"); tfDstHostDiffSrvRate = tf("0.0");
        tfDstHostSameSrcPortRate = tf("0.0");
        tfDstHostSrvDiffHostRate = tf("0.0");
        tfDstHostSerrorRate = tf("0.0"); tfDstHostSrvSerrorRate = tf("0.0");
        tfDstHostRerrorRate = tf("0.0"); tfDstHostSrvRerrorRate = tf("0.0");
        tfNumFailedLogins = tf("0"); tfNumCompromised = tf("0");
        tfHot = tf("0"); tfWrongFragment = tf("0");
        tfNumAccessFiles = tf("0");

        // Section 1
        form.getChildren().add(buildSection("Basic Traffic",
            row("Protocol Type", cbProtocol),
            row("Service",       cbService),
            row("Flag",          cbFlag),
            row("Duration (s)",  tfDuration),
            row("Src Bytes",     tfSrcBytes),
            row("Dst Bytes",     tfDstBytes),
            row("Logged In",     cbLoggedIn),
            row("Count",         tfCount)
        ));

        // Section 2
        form.getChildren().add(buildSection("Connection Rates",
            row("Srv Count",        tfSrvCount),
            row("Serror Rate",      tfSerrorRate),
            row("Srv Serror Rate",  tfSrvSerrorRate),
            row("Rerror Rate",      tfRerrorRate),
            row("Srv Rerror Rate",  tfSrvRerrorRate),
            row("Same Srv Rate",    tfSameSrvRate),
            row("Diff Srv Rate",    tfDiffSrvRate),
            row("Srv Diff Host Rate", tfSrvDiffHostRate)
        ));

        // Section 3
        form.getChildren().add(buildSection("Destination Host",
            row("Dst Host Count",           tfDstHostCount),
            row("Dst Host Srv Count",        tfDstHostSrvCount),
            row("Same Srv Rate",             tfDstHostSameSrvRate),
            row("Diff Srv Rate",             tfDstHostDiffSrvRate),
            row("Same Src Port Rate",        tfDstHostSameSrcPortRate),
            row("Srv Diff Host Rate",        tfDstHostSrvDiffHostRate),
            row("Serror Rate",               tfDstHostSerrorRate),
            row("Srv Serror Rate",           tfDstHostSrvSerrorRate),
            row("Rerror Rate",               tfDstHostRerrorRate),
            row("Srv Rerror Rate",           tfDstHostSrvRerrorRate)
        ));

        // Section 4
        form.getChildren().add(buildSection("Auth & Misc",
            row("Failed Logins",   tfNumFailedLogins),
            row("Num Compromised", tfNumCompromised),
            row("Guest Login",     cbIsGuestLogin),
            row("Hot",             tfHot),
            row("Wrong Fragment",  tfWrongFragment),
            row("Access Files",    tfNumAccessFiles)
        ));

        Button btnRun = new Button("Run Threat Analysis");
        btnRun.setMaxWidth(Double.MAX_VALUE);
        btnRun.setStyle(
            "-fx-background-color:" + ThemeManager.ACCENT + ";" +
            "-fx-text-fill:white;-fx-font-size:13px;-fx-font-weight:700;" +
            "-fx-padding:11;-fx-background-radius:6;-fx-cursor:hand;"
        );
        btnRun.setOnAction(e -> runAnalysis());
        form.getChildren().add(btnRun);

        return form;
    }

    private VBox buildSection(String title, HBox... rows) {
        VBox section = new VBox(8);
        section.setStyle(ThemeManager.card("-fx-padding:14;"));

        Label lb = new Label(title.toUpperCase());
        lb.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        section.getChildren().add(lb);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        for (int i = 0; i < rows.length; i++) {
            grid.add(rows[i], i % 2, i / 2);
        }
        section.getChildren().add(grid);
        return section;
    }

    private HBox row(String label, Control ctrl) {
        Label lb = new Label(label.toUpperCase());
        lb.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        ctrl.setMaxWidth(Double.MAX_VALUE);
        ctrl.setStyle(
            "-fx-background-color:" + ThemeManager.getBg() + ";" +
            "-fx-border-color:" + ThemeManager.getBorder() + ";" +
            "-fx-border-radius:6;-fx-background-radius:6;" +
            "-fx-padding:7 10;-fx-font-size:11px;"
        );
        VBox box = new VBox(4, lb, ctrl);
        HBox hbox = new HBox(box);
        HBox.setHgrow(box, Priority.ALWAYS);
        return hbox;
    }

    private TextField tf(String def) { return new TextField(def); }

    private void applyPreset(String name) {
        resetForm();
        switch (name) {
            case "DoS Sample" -> {
                cbFlag.setValue("S0");
                tfCount.setText("511");
                tfSerrorRate.setText("1.0");
                cbProtocol.setValue("tcp");
                tfSrcBytes.setText("0");
            }
            case "Port Scan" -> {
                tfDiffSrvRate.setText("0.5");
                tfSrvCount.setText("200");
                cbProtocol.setValue("tcp");
            }
            case "Normal Traffic" -> {
                cbFlag.setValue("SF");
                cbLoggedIn.setValue("1");
                cbProtocol.setValue("tcp");
                cbService.setValue("http");
                tfSrcBytes.setText("491");
                tfDstBytes.setText("2384");
            }
            case "R2L Sample" -> {
                tfNumFailedLogins.setText("3");
                cbIsGuestLogin.setValue("1");
            }
            case "U2R Sample" -> {
                tfNumCompromised.setText("1");
                tfHot.setText("2");
                cbLoggedIn.setValue("1");
            }
        }
    }

    private void resetForm() {
        cbProtocol.setValue("tcp");
        cbService.setValue("http");
        cbFlag.setValue("SF");
        cbLoggedIn.setValue("0");
        cbIsGuestLogin.setValue("0");
        for (TextField tf : new TextField[]{
            tfDuration,tfSrcBytes,tfDstBytes,tfCount,
            tfSrvCount,tfSerrorRate,tfSrvSerrorRate,
            tfRerrorRate,tfSrvRerrorRate,tfSameSrvRate,
            tfDiffSrvRate,tfSrvDiffHostRate,tfDstHostCount,
            tfDstHostSrvCount,tfDstHostSameSrvRate,
            tfDstHostDiffSrvRate,tfDstHostSameSrcPortRate,
            tfDstHostSrvDiffHostRate,tfDstHostSerrorRate,
            tfDstHostSrvSerrorRate,tfDstHostRerrorRate,
            tfDstHostSrvRerrorRate,tfNumFailedLogins,
            tfNumCompromised,tfHot,tfWrongFragment,
            tfNumAccessFiles
        }) tf.setText("0");
    }

    private NetworkFeatures buildFeatures() {
        NetworkFeatures f = new NetworkFeatures();
        f.setProtocolType(cbProtocol.getValue());
        f.setService(cbService.getValue());
        f.setFlag(cbFlag.getValue());
        f.setLoggedIn(Integer.parseInt(cbLoggedIn.getValue()));
        f.setIsGuestLogin(Integer.parseInt(cbIsGuestLogin.getValue()));
        f.setDuration(d(tfDuration));
        f.setSrcBytes(d(tfSrcBytes));
        f.setDstBytes(d(tfDstBytes));
        f.setCount(d(tfCount));
        f.setSrvCount(d(tfSrvCount));
        f.setSerrorRate(d(tfSerrorRate));
        f.setSrvSerrorRate(d(tfSrvSerrorRate));
        f.setRerrorRate(d(tfRerrorRate));
        f.setSrvRerrorRate(d(tfSrvRerrorRate));
        f.setSameSrvRate(d(tfSameSrvRate));
        f.setDiffSrvRate(d(tfDiffSrvRate));
        f.setSrvDiffHostRate(d(tfSrvDiffHostRate));
        f.setDstHostCount(d(tfDstHostCount));
        f.setDstHostSrvCount(d(tfDstHostSrvCount));
        f.setDstHostSameSrvRate(d(tfDstHostSameSrvRate));
        f.setDstHostDiffSrvRate(d(tfDstHostDiffSrvRate));
        f.setDstHostSameSrcPortRate(d(tfDstHostSameSrcPortRate));
        f.setDstHostSrvDiffHostRate(d(tfDstHostSrvDiffHostRate));
        f.setDstHostSerrorRate(d(tfDstHostSerrorRate));
        f.setDstHostSrvSerrorRate(d(tfDstHostSrvSerrorRate));
        f.setDstHostRerrorRate(d(tfDstHostRerrorRate));
        f.setDstHostSrvRerrorRate(d(tfDstHostSrvRerrorRate));
        f.setNumFailedLogins(d(tfNumFailedLogins));
        f.setNumCompromised(d(tfNumCompromised));
        f.setHot(d(tfHot));
        f.setWrongFragment(d(tfWrongFragment));
        f.setNumAccessFiles(d(tfNumAccessFiles));
        return f;
    }

    private void runAnalysis() {
        lastFeatures = buildFeatures();
      String json = preprocessor.prepareForMLRaw(lastFeatures);

        Thread t = new Thread(() -> {
            try {
                SocketMessage msg = socketClient.predict(json);
                ThreatResult result = ruleEngine.classify(
                    lastFeatures, msg.getLabel(), msg.getConfidence()
                );
                lastResult = result;
                Platform.runLater(() -> {
                    resultPanel.update(result,
                        lastFeatures.getProtocolType() + "/" +
                        lastFeatures.getFlag());
                    updateChart(msg);
                });
            } catch (Exception ex) {
                Platform.runLater(() ->
                    new Alert(Alert.AlertType.ERROR,
                              "ML Server Error: " + ex.getMessage()).show()
                );
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void updateChart(SocketMessage msg) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        if (msg.getFeatureImportance() != null) {
            msg.getFeatureImportance().forEach(fi ->
                series.getData().add(new XYChart.Data<>(
                    fi.getFeature(), fi.getImportance()
                ))
            );
        }
        featChart.getData().setAll(series);
    }

    private void saveToDatabase() {
        if (lastResult == null || lastFeatures == null) return;
        Thread t = new Thread(() -> {
            ScanSession s = new ScanSession();
            s.setUserId(userId);
            s.setProtocolType(lastFeatures.getProtocolType());
            s.setService(lastFeatures.getService());
            s.setFlag(lastFeatures.getFlag());
            s.setSrcBytes((long) lastFeatures.getSrcBytes());
            s.setDstBytes((long) lastFeatures.getDstBytes());
            s.setDuration((int) lastFeatures.getDuration());
            s.setLoggedIn(lastFeatures.getLoggedIn());
            s.setCount((int) lastFeatures.getCount());
            s.setMlLabel(lastResult.getMlLabel());
            s.setMlConfidence(lastResult.getConfidence());
            s.setThreatType(lastResult.getThreatType().name());
            s.setSeverity(lastResult.getSeverity().name());
            scanRepo.insert(s);
        });
        t.setDaemon(true);
        t.start();
    }

    private double d(TextField tf) {
        try { return Double.parseDouble(tf.getText().trim()); }
        catch (NumberFormatException e) { return 0; }
    }
}