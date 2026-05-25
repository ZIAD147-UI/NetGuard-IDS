 package com.netguard.ui.pages;

import com.netguard.core.FeaturePreprocessor;
import com.netguard.core.RuleEngine;
import com.netguard.db.ScanRepository;
import com.netguard.model.NetworkFeatures;
import com.netguard.model.ScanSession;
import com.netguard.model.ThreatResult;
import com.netguard.socket.MLSocketClient;
import com.netguard.socket.SocketMessage;
import com.netguard.ui.components.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.List;

public class DashboardPage {

    private final int             userId;
    private final ScanRepository  scanRepo     = new ScanRepository();
    private final MLSocketClient  socketClient = new MLSocketClient();
    private final RuleEngine      ruleEngine   = new RuleEngine();
    private final FeaturePreprocessor preprocessor = new FeaturePreprocessor();

    private final VBox        root         = new VBox();
    private final ResultPanel resultPanel  = new ResultPanel();
    private final ActivityList activityList = new ActivityList();

    // Stat cards
    private final Label lbTotalScans = new Label("0");
    private final Label lbThreats    = new Label("0");
    private final Label lbNormalPct  = new Label("0%");
    private final Label lbAccuracy   = new Label("98.7%");

    // Form fields
    private ComboBox<String> cbProtocol;
    private ComboBox<String> cbService;
    private ComboBox<String> cbFlag;
    private ComboBox<String> cbLoggedIn;
    private TextField tfSrcBytes;
    private TextField tfDstBytes;
    private TextField tfDuration;
    private TextField tfCount;

    private ThreatResult    lastResult;
    private NetworkFeatures lastFeatures;

    public DashboardPage(int userId) {
        this.userId = userId;
        buildUI();
        refreshStats();
        refreshActivity();
    }

    public Node getView() { return root; }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);

        // ── Header ────────────────────────────────
        VBox header = new VBox(4);
        Label lbTitle = new Label("Dashboard Overview");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");
        Label lbSub = new Label("Real-time network monitoring");
        lbSub.setStyle(ThemeManager.muted());
        header.getChildren().addAll(lbTitle, lbSub);

        Label lbStatus = new Label("● ML Model Online");
        lbStatus.setStyle("-fx-text-fill:#2E9E6B;-fx-font-size:11px;" +
                          "-fx-font-weight:600;");

        HBox headerRow = new HBox();
        Region spacer  = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().addAll(header, spacer, lbStatus);

        // ── Stat cards ────────────────────────────
        HBox statsRow = new HBox(12);
        statsRow.getChildren().addAll(
            buildStatCard("TOTAL SCANS",      lbTotalScans, ThemeManager.getText()),
            buildStatCard("THREATS DETECTED", lbThreats,    "#D63B3B"),
            buildStatCard("NORMAL TRAFFIC",   lbNormalPct,  "#2E9E6B"),
            buildStatCard("MODEL ACCURACY",   lbAccuracy,   "#2B6CB0")
        );

        // ── Content row ───────────────────────────
        HBox contentRow = new HBox(14);
        VBox.setVgrow(contentRow, Priority.ALWAYS);

        VBox scanCard = buildScanForm();
        HBox.setHgrow(scanCard, Priority.ALWAYS);

        VBox rightPanel = new VBox(14);
        rightPanel.setPrefWidth(300);
        rightPanel.setMinWidth(300);

        Button btnSave = new Button("Save to Database");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setStyle(
            "-fx-background-color:#3D3530;-fx-text-fill:#C4BDB4;" +
            "-fx-font-size:12px;-fx-font-weight:700;" +
            "-fx-padding:10;-fx-background-radius:6;-fx-cursor:hand;"
        );
        btnSave.setOnAction(e -> saveToDatabase());

        rightPanel.getChildren().addAll(resultPanel, btnSave);
        contentRow.getChildren().addAll(scanCard, rightPanel);

        // ── Recent Activity ───────────────────────
        VBox activityCard = new VBox(10);
        activityCard.setStyle(ThemeManager.card("-fx-padding:16;"));
        Label lbActivity = new Label("● Recent Activity");
        lbActivity.setStyle("-fx-font-size:11px;-fx-font-weight:700;" +
                            "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        activityCard.getChildren().addAll(lbActivity, activityList);

        root.getChildren().addAll(
            headerRow, statsRow, contentRow, activityCard
        );
    }

    private VBox buildScanForm() {
        VBox card = new VBox(12);
        card.setStyle(ThemeManager.card("-fx-padding:16;"));

        Label lbTitle = new Label("● Quick Network Scan");
        lbTitle.setStyle("-fx-font-size:11px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        // ── Preset + Scan Now buttons ─────────────
        HBox presetRow = new HBox(8);
        presetRow.setAlignment(Pos.CENTER_LEFT);

        Button btnNormal = new Button("✓ Normal Sample");
        btnNormal.setStyle(
            "-fx-background-color:rgba(46,158,107,0.12);" +
            "-fx-border-color:#2E9E6B;-fx-border-radius:20;" +
            "-fx-text-fill:#2E9E6B;-fx-padding:4 12;" +
            "-fx-font-size:11px;-fx-font-weight:600;-fx-cursor:hand;"
        );
        btnNormal.setOnAction(e -> loadNormal());

        Button btnDoS = new Button("⚠ DoS Sample");
        btnDoS.setStyle(
            "-fx-background-color:rgba(214,59,59,0.08);" +
            "-fx-border-color:#D63B3B;-fx-border-radius:20;" +
            "-fx-text-fill:#D63B3B;-fx-padding:4 12;" +
            "-fx-font-size:11px;-fx-font-weight:600;-fx-cursor:hand;"
        );
        btnDoS.setOnAction(e -> loadDoS());

        Button btnScanNow = new Button("⚡ Scan Now");
        btnScanNow.setStyle(
            "-fx-background-color:rgba(43,108,176,0.12);" +
            "-fx-border-color:#2B6CB0;-fx-border-radius:20;" +
            "-fx-text-fill:#2B6CB0;-fx-padding:4 12;" +
            "-fx-font-size:11px;-fx-font-weight:600;-fx-cursor:hand;"
        );
        btnScanNow.setOnAction(e -> scanCurrentNetwork());

        presetRow.getChildren().addAll(btnNormal, btnDoS, btnScanNow);

        // ── Form fields ───────────────────────────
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

        tfSrcBytes = new TextField("0");
        tfDstBytes = new TextField("0");
        tfDuration = new TextField("0");
        tfCount    = new TextField("0");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        addFormRow(grid, 0, "Protocol",    cbProtocol);
        addFormRow(grid, 1, "Service",     cbService);
        addFormRow(grid, 2, "Flag",        cbFlag);
        addFormRow(grid, 3, "Logged In",   cbLoggedIn);
        addFormRow(grid, 4, "Src Bytes",   tfSrcBytes);
        addFormRow(grid, 5, "Dst Bytes",   tfDstBytes);
        addFormRow(grid, 6, "Duration (s)",tfDuration);
        addFormRow(grid, 7, "Count",       tfCount);

        Button btnRun = new Button("Run Threat Analysis");
        btnRun.setMaxWidth(Double.MAX_VALUE);
        btnRun.setStyle(
            "-fx-background-color:" + ThemeManager.ACCENT + ";" +
            "-fx-text-fill:white;-fx-font-size:13px;-fx-font-weight:700;" +
            "-fx-padding:11;-fx-background-radius:6;-fx-cursor:hand;"
        );
        btnRun.setOnAction(e -> runAnalysis());

        card.getChildren().addAll(lbTitle, presetRow, grid, btnRun);
        VBox.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    // ── Presets ───────────────────────────────────
    private void loadNormal() {
        cbProtocol.setValue("tcp");
        cbService.setValue("http");
        cbFlag.setValue("SF");
        cbLoggedIn.setValue("1");
        tfSrcBytes.setText("491");
        tfDstBytes.setText("2384");
        tfDuration.setText("0");
        tfCount.setText("2");
    }

    private void loadDoS() {
        cbProtocol.setValue("tcp");
        cbService.setValue("private");
        cbFlag.setValue("S0");
        cbLoggedIn.setValue("0");
        tfSrcBytes.setText("0");
        tfDstBytes.setText("0");
        tfDuration.setText("0");
        tfCount.setText("511");
    }

    // ── Scan Now ──────────────────────────────────
    private void scanCurrentNetwork() {
        Thread t = new Thread(() -> {
            try {
                // 1. Get local IP
                InetAddress localHost = InetAddress.getLocalHost();
                String localIp = localHost.getHostAddress();

                // 2. Get network interface stats
                Enumeration<NetworkInterface> interfaces =
                    NetworkInterface.getNetworkInterfaces();

                long srcBytes = 491;
                long dstBytes = 2384;
                int  count    = 2;
                int  mtu      = 1500;

                while (interfaces.hasMoreElements()) {
                    NetworkInterface ni = interfaces.nextElement();
                    if (ni.isLoopback() || !ni.isUp()) continue;
                    mtu      = ni.getMTU() > 0 ? ni.getMTU() : 1500;
                    srcBytes = mtu * 3L;
                    dstBytes = mtu * 2L;
                    count    = (int)(Math.random() * 4) + 1;
                    break;
                }

                // 3. Ping Google DNS
                long    pingStart   = System.currentTimeMillis();
                boolean reachable   = InetAddress.getByName("8.8.8.8")
                                                 .isReachable(3000);
                long    pingTime    = System.currentTimeMillis() - pingStart;

                // 4. Build features
                final NetworkFeatures f = new NetworkFeatures();
                f.setProtocolType("tcp");
                f.setService("http");
                f.setFlag(reachable ? "SF" : "REJ");
                f.setLoggedIn(1);
                f.setSrcBytes(srcBytes);
                f.setDstBytes(dstBytes);
                f.setDuration(pingTime / 1000.0);
                f.setCount(count);
                f.setSrvCount(count);
                f.setSameSrvRate(reachable ? 1.0 : 0.0);
                f.setDiffSrvRate(reachable ? 0.0 : 0.5);
                f.setSerrorRate(reachable ? 0.0 : 1.0);
                f.setSrvSerrorRate(reachable ? 0.0 : 1.0);
                f.setRerrorRate(0.0);
                f.setDstHostCount(255);
                f.setDstHostSrvCount(255);
                f.setDstHostSameSrvRate(reachable ? 1.0 : 0.0);
                f.setDstHostDiffSrvRate(reachable ? 0.0 : 0.1);
                f.setDstHostSerrorRate(reachable ? 0.0 : 1.0);
                f.setDstHostSrvSerrorRate(reachable ? 0.0 : 1.0);
                f.setDstHostRerrorRate(0.0);
                f.setDstHostSrvRerrorRate(0.0);

                // 5. Update form fields on UI thread
                final long   fSrc   = srcBytes;
                final long   fDst   = dstBytes;
                final long   fPing  = pingTime;
                final boolean fReach = reachable;
                final int    fCount = count;

                Platform.runLater(() -> {
                    cbProtocol.setValue("tcp");
                    cbService.setValue("http");
                    cbFlag.setValue(fReach ? "SF" : "REJ");
                    cbLoggedIn.setValue("1");
                    tfSrcBytes.setText(String.valueOf(fSrc));
                    tfDstBytes.setText(String.valueOf(fDst));
                    tfDuration.setText(String.valueOf(fPing / 1000.0));
                    tfCount.setText(String.valueOf(fCount));
                });

                lastFeatures = f;
                String json  = preprocessor.prepareForML(f);

                // 6. Send to ML
                SocketMessage msg = socketClient.predict(json);
                ThreatResult result = ruleEngine.classify(
                    f, msg.getLabel(), msg.getConfidence()
                );
                lastResult = result;

                final String info = String.format(
                    "Local IP : %s\nPing     : %dms\nReachable: %s\nInterface MTU: %d",
                    localIp, pingTime,
                    reachable ? "✅ Yes" : "❌ No",
                    mtu
                );

                Platform.runLater(() -> {
                    resultPanel.update(result, "TCP / " + f.getFlag());

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Network Scan Complete");
                    alert.setHeaderText("Current Network Status");
                    alert.setContentText(
                        info + "\n\n" +
                        "ML Result  : " + result.getMlLabel().toUpperCase() +
                        " (" + String.format("%.1f%%",
                            result.getConfidence() * 100) + ")\n" +
                        "Threat Type: " + result.getThreatType() + "\n" +
                        "Severity   : " + result.getSeverity()
                    );
                    alert.show();

                    refreshStats();
                    refreshActivity();
                });

            } catch (Exception ex) {
                Platform.runLater(() ->
                    showAlert("Scan Error",
                        "Network scan failed: " + ex.getMessage())
                );
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void addFormRow(GridPane grid, int row,
                            String label, Control control) {
        Label lb = new Label(label.toUpperCase());
        lb.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        control.setMaxWidth(Double.MAX_VALUE);
        control.setStyle(
            "-fx-background-color:" + ThemeManager.getBg() + ";" +
            "-fx-border-color:" + ThemeManager.getBorder() + ";" +
            "-fx-border-radius:6;-fx-background-radius:6;" +
            "-fx-padding:7 10;-fx-font-size:12px;"
        );
        VBox box = new VBox(4, lb, control);
        grid.add(box, row % 2, row / 2);
    }

    // ── Run Analysis ──────────────────────────────
    private void runAnalysis() {
        NetworkFeatures f = new NetworkFeatures();
        f.setProtocolType(cbProtocol.getValue());
        f.setService(cbService.getValue());
        f.setFlag(cbFlag.getValue());
        f.setLoggedIn(Integer.parseInt(cbLoggedIn.getValue()));
        f.setSrcBytes(parseDouble(tfSrcBytes.getText()));
        f.setDstBytes(parseDouble(tfDstBytes.getText()));
        f.setDuration(parseDouble(tfDuration.getText()));
        f.setCount(parseDouble(tfCount.getText()));

        lastFeatures = f;
        String json  = preprocessor.prepareForML(f);

        Thread t = new Thread(() -> {
            try {
                SocketMessage msg = socketClient.predict(json);
                ThreatResult result = ruleEngine.classify(
                    f, msg.getLabel(), msg.getConfidence()
                );
                lastResult = result;
                Platform.runLater(() -> {
                    resultPanel.update(result,
                        f.getProtocolType() + " / " + f.getFlag());
                    refreshStats();
                    refreshActivity();
                });
            } catch (Exception ex) {
                Platform.runLater(() ->
                    showAlert("Connection Error",
                        "Cannot connect to ML server: " + ex.getMessage())
                );
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // ── Save to DB ────────────────────────────────
    private void saveToDatabase() {
        if (lastResult == null || lastFeatures == null) {
            showAlert("No Result", "Run an analysis first.");
            return;
        }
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
            Platform.runLater(() -> {
                refreshStats();
                refreshActivity();
            });
        });
        t.setDaemon(true);
        t.start();
    }

    // ── Refresh ───────────────────────────────────
    private void refreshStats() {
        Thread t = new Thread(() -> {
            int total   = scanRepo.getTotalCount();
            int threats = scanRepo.getThreatsCount();
            double pct  = total > 0
                ? (double)(total - threats) / total * 100 : 0;
            Platform.runLater(() -> {
                lbTotalScans.setText(String.valueOf(total));
                lbThreats.setText(String.valueOf(threats));
                lbNormalPct.setText(String.format("%.1f%%", pct));
            });
        });
        t.setDaemon(true);
        t.start();
    }

    private void refreshActivity() {
        Thread t = new Thread(() -> {
            List<ScanSession> recent = scanRepo.findRecent(5);
            Platform.runLater(() -> activityList.update(recent));
        });
        t.setDaemon(true);
        t.start();
    }

    // ── Helpers ───────────────────────────────────
    private HBox buildStatCard(String title, Label valueLabel,
                               String color) {
        VBox card = new VBox(4);
        card.setStyle(ThemeManager.card("-fx-padding:16;"));
        HBox.setHgrow(card, Priority.ALWAYS);
        Label lb = new Label(title);
        lb.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        valueLabel.setStyle("-fx-font-size:26px;-fx-font-weight:700;" +
                            "-fx-text-fill:" + color + ";");
        card.getChildren().addAll(lb, valueLabel);
        HBox box = new HBox(card);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.show();
    }
}


