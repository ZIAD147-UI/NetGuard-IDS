/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.ui;

import com.netguard.ui.components.Sidebar;
import com.netguard.ui.components.ThemeManager;
import com.netguard.ui.pages.*;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Main application layout — Sidebar + content area.
 * Switches between pages based on navigation.
 */
public class MainLayout {

    private final Stage stage;
    private final int   userId;

    private final BorderPane root    = new BorderPane();
    private final StackPane  content = new StackPane();

    // Pages
    private DashboardPage      dashboardPage;
    private NetworkScanPage    networkScanPage;
    private ThreatAnalysisPage threatAnalysisPage;
    private ScanHistoryPage    scanHistoryPage;
    private ReportsPage        reportsPage;
    private AboutPage          aboutPage;
    private SettingsPage       settingsPage;

    public MainLayout(Stage stage, int userId) {
        this.stage  = stage;
        this.userId = userId;
    }

    public void show() {
        stage.setTitle("NetGuard IDS");
        stage.setMaximized(true);

        // Sidebar
        Sidebar sidebar = new Sidebar(this::navigate);

        // Content area
        content.setStyle(
            "-fx-background-color:" + ThemeManager.getBg() + ";"
        );

        // Init pages
        dashboardPage      = new DashboardPage(userId);
        networkScanPage    = new NetworkScanPage(userId);
        threatAnalysisPage = new ThreatAnalysisPage();
        scanHistoryPage    = new ScanHistoryPage();
        reportsPage        = new ReportsPage();
        aboutPage          = new AboutPage();
        settingsPage       = new SettingsPage(this);

        // Default page
        showPage(dashboardPage.getView());

        root.setLeft(sidebar);
        root.setCenter(content);
        root.setStyle(
            "-fx-background-color:" + ThemeManager.getBg() + ";"
        );

        Scene scene = new Scene(root, 1280, 800);
        stage.setScene(scene);
        stage.show();
    }

    public void navigate(int index) {
        switch (index) {
            case 0 -> showPage(dashboardPage.getView());
            case 1 -> showPage(networkScanPage.getView());
            case 2 -> {
                threatAnalysisPage.refresh();
                showPage(threatAnalysisPage.getView());
            }
            case 3 -> {
                scanHistoryPage.refresh();
                showPage(scanHistoryPage.getView());
            }
            case 4 -> {
                reportsPage.refresh();
                showPage(reportsPage.getView());
            }
            case 5 -> showPage(aboutPage.getView());
            case 6 -> showPage(settingsPage.getView());
        }
    }

    private void showPage(javafx.scene.Node page) {
        content.getChildren().setAll(page);
    }

    public void applyTheme() {
 
    dashboardPage      = new DashboardPage(userId);
    networkScanPage    = new NetworkScanPage(userId);
    threatAnalysisPage = new ThreatAnalysisPage();
    scanHistoryPage    = new ScanHistoryPage();
    reportsPage        = new ReportsPage();
    aboutPage          = new AboutPage();
    settingsPage       = new SettingsPage(this);

  
    root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");
    content.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");

    
    showPage(settingsPage.getView());
}
}
