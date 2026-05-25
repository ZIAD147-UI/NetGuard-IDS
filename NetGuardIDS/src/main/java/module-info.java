module com.netguard {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires com.google.gson;

    exports com.netguard;
    exports com.netguard.model;
    exports com.netguard.db;
    exports com.netguard.core;
    exports com.netguard.socket;
    exports com.netguard.util;
    exports com.netguard.ui.components;
    exports com.netguard.ui;
    exports com.netguard.ui.pages;
    
}