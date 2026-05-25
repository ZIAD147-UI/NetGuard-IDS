package com.netguard;

import com.netguard.ui.LoginScreen;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        new LoginScreen(stage).show();
    }

    public static void main(String[] args) {
        launch();
    }
}