 package com.netguard.ui;

import com.netguard.db.UserRepository;
import com.netguard.model.User;
import com.netguard.ui.components.ThemeManager;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginScreen {

    private final Stage          stage;
    private final UserRepository userRepo;

    public LoginScreen(Stage stage) {
        this.stage    = stage;
        this.userRepo = new UserRepository();
    }

    public void show() {
        stage.setTitle("NetGuard IDS — Login");

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color:" + ThemeManager.getBg() + ";");

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(40));
        card.setMaxWidth(420);
        card.setMinWidth(420);
        card.setStyle(
            "-fx-background-color:" + ThemeManager.getCard() + ";" +
            "-fx-border-color:" + ThemeManager.getBorder() + ";" +
            "-fx-border-radius:14;-fx-background-radius:14;"
        );

        // ── Header ────────────────────────────────
        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER);

        VBox icon = new VBox();
        icon.setStyle(
            "-fx-background-color:" + ThemeManager.ACCENT + ";" +
            "-fx-background-radius:10;" +
            "-fx-pref-width:48;-fx-pref-height:48;"
        );

        Label lbTitle = new Label("NetGuard IDS");
        lbTitle.setStyle(
            "-fx-font-size:24px;-fx-font-weight:700;" +
            "-fx-text-fill:" + ThemeManager.getText() + ";"
        );

        Label lbSub = new Label("Intrusion Detection System");
        lbSub.setStyle(
            "-fx-font-size:13px;" +
            "-fx-text-fill:" + ThemeManager.getMuted() + ";"
        );
        header.getChildren().addAll(icon, lbTitle, lbSub);

        // ── Username ──────────────────────────────
        VBox userBox = new VBox(6);
        Label lbUser = new Label("USERNAME");
        lbUser.setStyle(
            "-fx-font-size:10px;-fx-font-weight:700;" +
            "-fx-text-fill:" + ThemeManager.getMuted() + ";"
        );
        TextField tfUser = new TextField();
        tfUser.setPromptText("Enter username");
        tfUser.setPrefHeight(42);
        tfUser.setMaxWidth(Double.MAX_VALUE);
        tfUser.setStyle(fieldStyle());
        userBox.getChildren().addAll(lbUser, tfUser);

        // ── Password ──────────────────────────────
        VBox passBox = new VBox(6);
        Label lbPass = new Label("PASSWORD");
        lbPass.setStyle(
            "-fx-font-size:10px;-fx-font-weight:700;" +
            "-fx-text-fill:" + ThemeManager.getMuted() + ";"
        );
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Enter password");
        pfPass.setPrefHeight(42);
        pfPass.setMaxWidth(Double.MAX_VALUE);
        pfPass.setStyle(fieldStyle());
        passBox.getChildren().addAll(lbPass, pfPass);

        // ── Error label ───────────────────────────
        Label lbError = new Label("");
        lbError.setStyle("-fx-text-fill:#D63B3B;-fx-font-size:12px;");

        // ── Login button ──────────────────────────
        Button btnLogin = new Button("Login");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(46);
        btnLogin.setStyle(
            "-fx-background-color:" + ThemeManager.ACCENT + ";" +
            "-fx-text-fill:white;-fx-font-size:15px;" +
            "-fx-font-weight:700;-fx-background-radius:8;-fx-cursor:hand;"
        );
        btnLogin.setOnAction(e -> {
            String username = tfUser.getText().trim();
            String password = pfPass.getText();
            if (username.isEmpty() || password.isEmpty()) {
                lbError.setText("Please enter username and password.");
                return;
            }
            if (userRepo.authenticate(username, password)) {
                int userId = userRepo.findByUsername(username).getId();
                new MainLayout(stage, userId).show();
            } else {
                lbError.setText("Invalid username or password.");
                pfPass.clear();
            }
        });

        // ── Register button ───────────────────────
        Button btnRegister = new Button("Create New Account");
        btnRegister.setMaxWidth(Double.MAX_VALUE);
        btnRegister.setPrefHeight(42);
        btnRegister.setStyle(
            "-fx-background-color:transparent;" +
            "-fx-border-color:" + ThemeManager.getBorder() + ";" +
            "-fx-border-radius:8;-fx-background-radius:8;" +
            "-fx-text-fill:" + ThemeManager.getText() + ";" +
            "-fx-font-size:13px;-fx-font-weight:600;-fx-cursor:hand;"
        );
        btnRegister.setOnAction(e -> showRegisterDialog());

        // ── Enter key ─────────────────────────────
        pfPass.setOnAction(e -> btnLogin.fire());
        tfUser.setOnAction(e -> pfPass.requestFocus());

        card.getChildren().addAll(
            header, userBox, passBox, lbError, btnLogin, btnRegister
        );

        root.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    // ── Register Dialog ───────────────────────────
    private void showRegisterDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create New Account");
        dialog.setHeaderText("Register a new user");

        VBox form = new VBox(10);
        form.setPadding(new Insets(20));
        form.setPrefWidth(340);

        Label lbUser = new Label("USERNAME");
        lbUser.setStyle("-fx-font-size:10px;-fx-font-weight:700;");
        TextField tfNewUser = new TextField();
        tfNewUser.setPromptText("Enter username");
        tfNewUser.setPrefHeight(38);

        Label lbPass = new Label("PASSWORD");
        lbPass.setStyle("-fx-font-size:10px;-fx-font-weight:700;");
        PasswordField pfNewPass = new PasswordField();
        pfNewPass.setPromptText("Enter password");
        pfNewPass.setPrefHeight(38);

        Label lbConfirm = new Label("CONFIRM PASSWORD");
        lbConfirm.setStyle("-fx-font-size:10px;-fx-font-weight:700;");
        PasswordField pfConfirm = new PasswordField();
        pfConfirm.setPromptText("Confirm password");
        pfConfirm.setPrefHeight(38);

        Label lbMsg = new Label("");
        lbMsg.setStyle("-fx-text-fill:#D63B3B;-fx-font-size:12px;");

        form.getChildren().addAll(
            lbUser,    tfNewUser,
            lbPass,    pfNewPass,
            lbConfirm, pfConfirm,
            lbMsg
        );

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(
            ButtonType.OK, ButtonType.CANCEL
        );

        Button okBtn = (Button) dialog.getDialogPane()
                                      .lookupButton(ButtonType.OK);
        okBtn.setText("Register");

        okBtn.addEventFilter(ActionEvent.ACTION, event -> {
            String username = tfNewUser.getText().trim();
            String password = pfNewPass.getText();
            String confirm  = pfConfirm.getText();

            if (username.isEmpty() || password.isEmpty()) {
                lbMsg.setText("Please fill all fields.");
                event.consume();
                return;
            }
            if (!password.equals(confirm)) {
                lbMsg.setText("Passwords do not match.");
                event.consume();
                return;
            }
            if (userRepo.findByUsername(username) != null) {
                lbMsg.setText("Username already exists.");
                event.consume();
                return;
            }

            // Save to DB
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPasswordHash(password);
            userRepo.insert(newUser);

            lbMsg.setStyle(
                "-fx-text-fill:#2E9E6B;-fx-font-size:12px;"
            );
            lbMsg.setText("✅ Account created! You can now login.");
        });

        dialog.showAndWait();
    }

    // ── Helpers ───────────────────────────────────
    private String fieldStyle() {
        return "-fx-background-color:" + ThemeManager.getBg() + ";" +
               "-fx-border-color:" + ThemeManager.getBorder() + ";" +
               "-fx-border-radius:8;-fx-background-radius:8;" +
               "-fx-padding:10 12;-fx-font-size:14px;" +
               "-fx-text-fill:" + ThemeManager.getText() + ";";
    }
}