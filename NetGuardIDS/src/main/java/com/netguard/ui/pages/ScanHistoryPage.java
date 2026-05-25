package com.netguard.ui.pages;

import com.netguard.db.ScanRepository;
import com.netguard.model.ScanSession;
import com.netguard.ui.components.ThemeManager;
import com.netguard.util.CsvExporter;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class ScanHistoryPage {

    private final ScanRepository scanRepo = new ScanRepository();
    private final VBox root  = new VBox();
    private final TableView<ScanSession> table = new TableView<>();

    private TextField        tfSearch;
    private ComboBox<String> cbLabel;
    private ComboBox<String> cbProtocol;

    private List<ScanSession> allSessions;

    public ScanHistoryPage() { buildUI(); }

    public Node getView() { return root; }

    public void refresh() {
        Thread t = new Thread(() -> {
            allSessions = scanRepo.findAll();
            Platform.runLater(() -> table.getItems().setAll(allSessions));
        });
        t.setDaemon(true);
        t.start();
    }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);

        Label lbTitle = new Label("Scan History");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");
        Label lbSub = new Label("All saved analysis sessions from database");
        lbSub.setStyle(ThemeManager.muted());

        // ── Filter bar ────────────────────────────
        HBox filterBar = new HBox(8);
        filterBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        tfSearch = new TextField();
        tfSearch.setPromptText("Search protocol or service...");
        tfSearch.setStyle(fieldStyle());
        HBox.setHgrow(tfSearch, Priority.ALWAYS);
        tfSearch.textProperty().addListener((o, a, b) -> applyFilter());

        cbLabel = new ComboBox<>();
        cbLabel.getItems().addAll("All Labels", "normal", "anomaly");
        cbLabel.setValue("All Labels");
        cbLabel.setStyle(fieldStyle());
        cbLabel.setOnAction(e -> applyFilter());

        cbProtocol = new ComboBox<>();
        cbProtocol.getItems().addAll("All Protocols", "tcp", "udp", "icmp");
        cbProtocol.setValue("All Protocols");
        cbProtocol.setStyle(fieldStyle());
        cbProtocol.setOnAction(e -> applyFilter());

        Button btnDelete = new Button("Delete Selected");
        btnDelete.setStyle(
            "-fx-background-color:rgba(214,59,59,0.1);" +
            "-fx-border-color:#D63B3B;-fx-border-radius:6;" +
            "-fx-text-fill:#D63B3B;-fx-padding:7 14;" +
            "-fx-font-size:12px;-fx-cursor:hand;"
        );
        btnDelete.setOnAction(e -> deleteSelected());

        Button btnExport = new Button("Export CSV");
        btnExport.setStyle(
            "-fx-background-color:transparent;" +
            "-fx-border-color:" + ThemeManager.getBorder() + ";" +
            "-fx-border-radius:6;-fx-padding:7 14;" +
            "-fx-font-size:12px;-fx-cursor:hand;" +
            "-fx-text-fill:" + ThemeManager.getText() + ";"
        );
        btnExport.setOnAction(e -> exportCsv());

        filterBar.getChildren().addAll(
            tfSearch, cbLabel, cbProtocol, btnDelete, btnExport
        );

        // ── Table ─────────────────────────────────
        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setStyle("-fx-background-color:" + ThemeManager.getCard() + ";");

        VBox card = new VBox(12, filterBar, table);
        card.setStyle(ThemeManager.card("-fx-padding:16;"));
        VBox.setVgrow(card, Priority.ALWAYS);

        root.getChildren().addAll(lbTitle, lbSub, card);
        refresh();
    }

    @SuppressWarnings("unchecked")
    private void buildTable() {
        TableColumn<ScanSession, String> colId =
            col("ID", s -> String.valueOf(s.getId()), 60);
        TableColumn<ScanSession, String> colTime =
            col("Timestamp",
                s -> s.getTimestamp() != null
                    ? s.getTimestamp().toString().substring(0, 19) : "—",
                150);
        TableColumn<ScanSession, String> colProto =
            col("Protocol", ScanSession::getProtocolType, 80);
        TableColumn<ScanSession, String> colSvc =
            col("Service", ScanSession::getService, 100);
        TableColumn<ScanSession, String> colLabel =
            col("Label", ScanSession::getMlLabel, 80);
        TableColumn<ScanSession, String> colThreat =
            col("Threat Type", ScanSession::getThreatType, 120);
        TableColumn<ScanSession, String> colConf =
            col("Confidence",
                s -> String.format("%.1f%%", s.getMlConfidence() * 100),
                90);
        TableColumn<ScanSession, String> colSev =
            col("Severity", ScanSession::getSeverity, 80);

        table.getColumns().addAll(
            colId, colTime, colProto, colSvc,
            colLabel, colThreat, colConf, colSev
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No scan sessions found."));

        // ── Context Menu (Right Click) ─────────────
        ContextMenu contextMenu = new ContextMenu();

        MenuItem deleteItem = new MenuItem("🗑  Delete");
        deleteItem.setStyle("-fx-text-fill:#D63B3B;-fx-font-weight:600;");
        deleteItem.setOnAction(e -> deleteSelected());

        contextMenu.getItems().add(deleteItem);

        table.setRowFactory(tv -> {
            TableRow<ScanSession> row = new TableRow<>();

            row.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.SECONDARY
                        && !row.isEmpty()) {
                    table.getSelectionModel().select(row.getItem());
                    contextMenu.show(row, e.getScreenX(), e.getScreenY());
                } else {
                    contextMenu.hide();
                }
            });

            row.setOnContextMenuRequested(e -> {
                if (!row.isEmpty()) {
                    table.getSelectionModel().select(row.getItem());
                    contextMenu.show(row, e.getScreenX(), e.getScreenY());
                }
            });

            return row;
        });
    }

    private TableColumn<ScanSession, String> col(
            String title,
            java.util.function.Function<ScanSession, String> fn,
            int width) {
        TableColumn<ScanSession, String> col = new TableColumn<>(title);
        col.setCellValueFactory(p ->
            new SimpleStringProperty(
                p.getValue() != null && fn.apply(p.getValue()) != null
                    ? fn.apply(p.getValue()) : "—"
            )
        );
        col.setPrefWidth(width);
        return col;
    }

    // ── Delete ────────────────────────────────────
    private void deleteSelected() {
        ScanSession selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING,
                      "Please select a row to delete.").show();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Scan");
        confirm.setHeaderText("Delete scan #" + selected.getId() + "?");
        confirm.setContentText(
            "Protocol : " + selected.getProtocolType() +
            "\nService  : " + selected.getService() +
            "\nLabel    : " + selected.getMlLabel() +
            "\n\nThis action cannot be undone."
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Thread t = new Thread(() -> {
                    scanRepo.delete(selected.getId());
                    Platform.runLater(() -> {
                        if (allSessions != null)
                            allSessions.remove(selected);
                        table.getItems().remove(selected);
                    });
                });
                t.setDaemon(true);
                t.start();
            }
        });
    }

    // ── Filter ────────────────────────────────────
    private void applyFilter() {
        if (allSessions == null) return;
        String search = tfSearch.getText().toLowerCase();
        String label  = cbLabel.getValue();
        String proto  = cbProtocol.getValue();

        List<ScanSession> filtered = allSessions.stream()
            .filter(s -> {
                boolean matchSearch = search.isEmpty()
                    || (s.getProtocolType() != null &&
                        s.getProtocolType().toLowerCase().contains(search))
                    || (s.getService() != null &&
                        s.getService().toLowerCase().contains(search));
                boolean matchLabel = label.equals("All Labels")
                    || label.equals(s.getMlLabel());
                boolean matchProto = proto.equals("All Protocols")
                    || proto.equals(s.getProtocolType());
                return matchSearch && matchLabel && matchProto;
            })
            .collect(Collectors.toList());

        table.getItems().setAll(filtered);
    }

    // ── Export CSV ────────────────────────────────
    private void exportCsv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save CSV");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fc.setInitialFileName("scan_history.csv");
        File file = fc.showSaveDialog(root.getScene().getWindow());
        if (file != null) {
            try {
                CsvExporter.export(table.getItems(), file.getAbsolutePath());
                new Alert(Alert.AlertType.INFORMATION,
                          "Exported successfully!").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                          "Export failed: " + ex.getMessage()).show();
            }
        }
    }

    // ── Helpers ───────────────────────────────────
    private String fieldStyle() {
        return "-fx-background-color:" + ThemeManager.getCard() + ";" +
               "-fx-border-color:" + ThemeManager.getBorder() + ";" +
               "-fx-border-radius:6;-fx-padding:7 10;-fx-font-size:12px;" +
               "-fx-text-fill:" + ThemeManager.getText() + ";";
    }
}
//jlfgnfdlgjdfgbdfj