package com.example.qpay;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    private static Stage window;

    @Override
    public void start(Stage stage) throws IOException {

        window = stage;

        AuthenticationServer.logout();

        showScreen("login-view.fxml");

        window.show();
    }

    public static void showScreen(String fileName) throws IOException {

        if (fileName.equals("login-view.fxml")) {

            AuthenticationServer.logout();

        } else if (fileName.equals("admin-view.fxml")) {

            if (!AuthenticationServer.getCurrentUser().isAdmin()) {
                throw new IllegalArgumentException("Access denied.");
            }

        } else if (fileName.equals("customer-view.fxml")) {

            if (!AuthenticationServer.getCurrentUser().isCustomer()) {
                throw new IllegalArgumentException("Access denied.");
            }

        } else {

            throw new IllegalArgumentException("Unknown screen.");
        }

        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource(fileName));

        Scene scene;

        if (fileName.equals("login-view.fxml")) {
            scene = new Scene(loader.load(), 420, 450);
        } else {
            scene = new Scene(loader.load(), 1050, 700);
        }

        scene.getStylesheets().add(
                MainApp.class.getResource("frontend.css").toExternalForm());

        window.setTitle("QPAY");
        window.setScene(scene);
        window.centerOnScreen();
    }
}