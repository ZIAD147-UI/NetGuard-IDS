package com.netguard.ui.pages;

import com.netguard.ui.components.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class AboutPage {

    private final VBox root = new VBox();

    public AboutPage() { buildUI(); }

    public Node getView() { return root; }

    private void buildUI() {
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
        root.setPadding(new Insets(20, 24, 24, 24));
        root.setSpacing(14);
        root.setAlignment(Pos.TOP_LEFT);

        Label lbTitle = new Label("About");
        lbTitle.setStyle("-fx-font-size:20px;-fx-font-weight:700;" +
                         "-fx-text-fill:" + ThemeManager.getText() + ";");

        // ── System info card ──────────────────────
        VBox sysCard = new VBox(12);
        sysCard.setStyle(ThemeManager.card("-fx-padding:24;"));

        VBox iconBox = new VBox();
        iconBox.setStyle(
            "-fx-background-color:" + ThemeManager.ACCENT + ";" +
            "-fx-background-radius:10;" +
            "-fx-pref-width:56;-fx-pref-height:56;"
        );

        Label lbAppName = new Label("NetGuard IDS");
        lbAppName.setStyle("-fx-font-size:24px;-fx-font-weight:700;" +
                           "-fx-text-fill:" + ThemeManager.getText() + ";");

        Label lbVersion = new Label("Version 1.0.0");
        lbVersion.setStyle(ThemeManager.muted());

        Label lbDesc = new Label(
            "A Network Intrusion Detection System that uses Machine Learning\n" +
            "to classify network traffic as normal or anomalous.\n" +
            "Built with Java 21, JavaFX, Python FastAPI, and PostgreSQL."
        );
        lbDesc.setStyle("-fx-font-size:13px;-fx-text-fill:" +
                        ThemeManager.getText() + ";-fx-wrap-text:true;");

        sysCard.getChildren().addAll(iconBox, lbAppName, lbVersion, lbDesc);

        // ── Tech stack card ───────────────────────
        VBox techCard = new VBox(10);
        techCard.setStyle(ThemeManager.card("-fx-padding:20;"));

        Label lbTech = new Label("TECH STACK");
        lbTech.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                        "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        String[][] tech = {
            {"UI",       "JavaFX 21 (programmatic — no FXML)"},
            {"Language", "Java 21, Python 3.12"},
            {"ML",       "Random Forest — scikit-learn"},
            {"API",      "FastAPI + TCP Socket (port 9090)"},
            {"Database", "PostgreSQL 16"},
            {"Dataset",  "KDD Test Set — 22,544 samples"},
            {"Accuracy", "98.67% — AUC 0.9995"}
        };

        GridPane techGrid = new GridPane();
        techGrid.setHgap(16);
        techGrid.setVgap(8);
        for (int i = 0; i < tech.length; i++) {
            Label lbKey = new Label(tech[i][0]);
            lbKey.setStyle(ThemeManager.muted());
            Label lbVal = new Label(tech[i][1]);
            lbVal.setStyle("-fx-font-size:13px;-fx-font-weight:500;" +
                           "-fx-text-fill:" + ThemeManager.getText() + ";");
            techGrid.add(lbKey, 0, i);
            techGrid.add(lbVal, 1, i);
        }
        techCard.getChildren().addAll(lbTech, techGrid);

        // ── Team card ─────────────────────────────
        VBox teamCard = new VBox(12);
        teamCard.setStyle(ThemeManager.card("-fx-padding:20;"));

        Label lbTeamTitle = new Label("TEAM");
        lbTeamTitle.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                             "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        Label lbSupervisor = new Label(
            "Supervisor: Dr. Shady Zahran  |  Dr. Mostafa Mohammed"
        );
        lbSupervisor.setStyle(
            "-fx-font-size:13px;-fx-font-weight:600;" +
            "-fx-text-fill:" + ThemeManager.getText() + ";"
        );

        Label lbMembersTitle = new Label("MEMBERS");
        lbMembersTitle.setStyle("-fx-font-size:10px;-fx-font-weight:700;" +
                                "-fx-text-fill:" + ThemeManager.getMuted() + ";");

        String[][] members = {
            {"Ziad Ali Mahmoud",        "241008647"},
            {"Mahmoud Mohamed Hussein", "241008566"},
            {"Amaar Ahmed Mohamed",     "241009170"},
            {"Yusuf Ayman Abdelsamea",  "241008809"},
            {"Kenzy Adnan Salah",       "241009106"},
            {"Sara Mostafa Abdallah",   "241009165"},
        };

        GridPane membersGrid = new GridPane();
        membersGrid.setHgap(40);
        membersGrid.setVgap(10);

        for (int i = 0; i < members.length; i++) {
            Label lbName = new Label(members[i][0]);
            lbName.setStyle(
                "-fx-font-size:13px;-fx-font-weight:500;" +
                "-fx-text-fill:" + ThemeManager.getText() + ";"
            );
            Label lbId = new Label(members[i][1]);
            lbId.setStyle(
                "-fx-font-size:12px;-fx-font-family:'JetBrains Mono';" +
                "-fx-text-fill:" + ThemeManager.ACCENT + ";"
            );
            membersGrid.add(lbName, 0, i);
            membersGrid.add(lbId,   1, i);
        }

        teamCard.getChildren().addAll(
            lbTeamTitle, lbSupervisor,
            lbMembersTitle, membersGrid
        );

        root.getChildren().addAll(lbTitle, sysCard, techCard, teamCard);
    }
}