 package com.netguard.ui.pages;

import com.netguard.ui.MainLayout;
import com.netguard.ui.components.ThemeManager;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SettingsPage {

    private final MainLayout mainLayout;
    private final VBox root = new VBox();

    public SettingsPage(MainLayout mainLayout) {
        this.mainLayout = mainLayout;
        buildUI();
    }

    public Node getView() { return root; }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);

        Label lbTitle = new Label("Settings");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");
        Label lbSub = new Label("System configuration and preferences");
        lbSub.setStyle(ThemeManager.muted());

        HBox contentRow = new HBox(14);

        // ── Left column ───────────────────────────
        VBox left = new VBox(14);
        HBox.setHgrow(left, Priority.ALWAYS);

        // API Config
        VBox apiCard = buildCard("Python API Connection");
        TextField tfApiUrl     = field("http://localhost:8000");
        TextField tfSocketPort = field("9090");
        Button btnTest = new Button("Test Connection");
        btnTest.setStyle(outlineBtn());
        btnTest.setOnAction(e -> testConnection());
        apiCard.getChildren().addAll(
            label("API Endpoint"), tfApiUrl,
            label("Socket Port"),  tfSocketPort,
            btnTest
        );

        // DB Config
        VBox dbCard = buildCard("Database");
        TextField tfDbHost = field("localhost:5432");
        TextField tfDbName = field("netguard_db");
        TextField tfDbUser = field("netguard_user");
        PasswordField pfDbPass = new PasswordField();
        pfDbPass.setText("1234");
        pfDbPass.setStyle(fieldStyle());
        Button btnSaveDb = new Button("Save & Reconnect");
        btnSaveDb.setStyle(outlineBtn());
        dbCard.getChildren().addAll(
            label("Host"),     tfDbHost,
            label("Database"), tfDbName,
            label("Username"), tfDbUser,
            label("Password"), pfDbPass,
            btnSaveDb
        );

        left.getChildren().addAll(apiCard, dbCard);

        // ── Right column ──────────────────────────
        VBox right = new VBox(14);
        HBox.setHgrow(right, Priority.ALWAYS);

        // Alert Thresholds
        VBox alertCard = buildCard("Alert Thresholds");
        alertCard.getChildren().addAll(
            settingRow("High Alert Threshold",     "confidence > 85%"),
            settingRow("Critical Alert Threshold", "confidence > 95%"),
            toggleRow("Auto-save to Database",     true)
        );

        // Preferences
        VBox prefCard = buildCard("Preferences");

        // ── Dark mode toggle ──────────────────────
        HBox darkRow = new HBox(10);
        darkRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        darkRow.setStyle(
            "-fx-border-color: transparent transparent " +
            ThemeManager.getBorder() + " transparent;" +
            "-fx-border-width:0 0 1 0;-fx-padding:8 0;"
        );

        Label lbDark = new Label("Dark Mode");
        lbDark.setStyle("-fx-font-size:13px;-fx-font-weight:500;" +
                        "-fx-text-fill:" + ThemeManager.getText() + ";");

        javafx.scene.layout.Region sp = new javafx.scene.layout.Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        ToggleButton tbDark = new ToggleButton(
            ThemeManager.isDarkMode() ? "ON" : "OFF"
        );
        tbDark.setSelected(ThemeManager.isDarkMode());
        tbDark.setStyle(
            "-fx-background-color:" +
            (ThemeManager.isDarkMode() ? ThemeManager.ACCENT
                                       : ThemeManager.getBorder()) +
            ";-fx-text-fill:white;-fx-background-radius:10;-fx-cursor:hand;"
        );

        tbDark.setOnAction(e -> {
            ThemeManager.setDarkMode(tbDark.isSelected());
            tbDark.setText(ThemeManager.isDarkMode() ? "ON" : "OFF");
            tbDark.setStyle(
                "-fx-background-color:" +
                (ThemeManager.isDarkMode() ? ThemeManager.ACCENT
                                           : ThemeManager.getBorder()) +
                ";-fx-text-fill:white;-fx-background-radius:10;-fx-cursor:hand;"
            );
            mainLayout.applyTheme();
        });

        darkRow.getChildren().addAll(lbDark, sp, tbDark);

        prefCard.getChildren().addAll(
            darkRow,
            toggleRow("Show Feature Importance", true),
            toggleRow("Real-time Alerts",        true)
        );

        right.getChildren().addAll(alertCard, prefCard);

        contentRow.getChildren().addAll(left, right);
        root.getChildren().addAll(lbTitle, lbSub, contentRow);
    }

    // ── Helpers ───────────────────────────────────
    private VBox buildCard(String title) {
        VBox card = new VBox(10);
        card.setStyle(ThemeManager.card("-fx-padding:16;"));
        Label lb = new Label("● " + title);
        lb.setStyle("-fx-font-size:11px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        card.getChildren().add(lb);
        return card;
    }

    private Label label(String text) {
        Label lb = new Label(text.toUpperCase());
        lb.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                    "-fx-text-fill:" + ThemeManager.getMuted() + ";");
        return lb;
    }

    private TextField field(String value) {
        TextField tf = new TextField(value);
        tf.setStyle(fieldStyle());
        return tf;
    }

    private HBox settingRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.setStyle(
            "-fx-border-color: transparent transparent " +
            ThemeManager.getBorder() + " transparent;" +
            "-fx-border-width:0 0 1 0;-fx-padding:8 0;"
        );
        Label lbKey = new Label(key);
        lbKey.setStyle("-fx-font-size:13px;-fx-font-weight:500;" +
                       "-fx-text-fill:" + ThemeManager.getText() + ";");
        javafx.scene.layout.Region sp = new javafx.scene.layout.Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label lbVal = new Label(value);
        lbVal.setStyle("-fx-font-size:12px;-fx-font-weight:600;" +
                       "-fx-text-fill:" + ThemeManager.ACCENT + ";");
        row.getChildren().addAll(lbKey, sp, lbVal);
        return row;
    }

    private HBox toggleRow(String key, boolean on) {
        HBox row = new HBox(10);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.setStyle(
            "-fx-border-color: transparent transparent " +
            ThemeManager.getBorder() + " transparent;" +
            "-fx-border-width:0 0 1 0;-fx-padding:8 0;"
        );
        Label lbKey = new Label(key);
        lbKey.setStyle("-fx-font-size:13px;-fx-font-weight:500;" +
                       "-fx-text-fill:" + ThemeManager.getText() + ";");
        javafx.scene.layout.Region sp = new javafx.scene.layout.Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        ToggleButton tb = new ToggleButton(on ? "ON" : "OFF");
        tb.setSelected(on);
        tb.setStyle(
            "-fx-background-color:" +
            (on ? ThemeManager.ACCENT : ThemeManager.getBorder()) +
            ";-fx-text-fill:white;-fx-background-radius:10;" +
            "-fx-cursor:hand;-fx-font-size:11px;"
        );
        row.getChildren().addAll(lbKey, sp, tb);
        return row;
    }

    private void testConnection() {
        com.netguard.socket.MLSocketClient client =
            new com.netguard.socket.MLSocketClient();
        boolean online = client.isOnline();
        new Alert(
            online ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR,
            online ? "✅ ML Server is online (port 9090)"
                   : "❌ Cannot connect to ML Server"
        ).show();
    }

    private String fieldStyle() {
        return "-fx-background-color:" + ThemeManager.getBg() + ";" +
               "-fx-border-color:" + ThemeManager.getBorder() + ";" +
               "-fx-border-radius:6;-fx-background-radius:6;" +
               "-fx-padding:7 10;-fx-font-size:12px;" +
               "-fx-text-fill:" + ThemeManager.getText() + ";";
    }

    private String outlineBtn() {
        return "-fx-background-color:transparent;" +
               "-fx-border-color:" + ThemeManager.getBorder() + ";" +
               "-fx-border-radius:6;-fx-padding:7 14;" +
               "-fx-font-size:12px;-fx-cursor:hand;" +
               "-fx-text-fill:" + ThemeManager.getText() + ";";
    }
}