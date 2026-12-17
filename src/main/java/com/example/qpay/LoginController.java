package com.example.qpay;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.io.IOException;

public class LoginController {

    @FXML private ComboBox<String> roleBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void initialize() {

        roleBox.getItems().addAll(
                "Customer", "Administrator");

        roleBox.setValue("Customer");
    }

    @FXML
    private void onLogin() {

        String username = usernameField.getText();
        String password = passwordField.getText();

        String role = "Administrator".equals(roleBox.getValue())
                ? "ADMIN" : "CUSTOMER";

        User user;

        try {

            user = AuthenticationServer.login(
                    username, password, role);

        } catch (IllegalArgumentException e) {

            messageLabel.setText(e.getMessage());
            return;

        } catch (SQLException e) {

            messageLabel.setText("Unable to connect to database.");
            return;
        }

        try {

            if (user.isAdmin()) {
                MainApp.showScreen("admin-view.fxml");
            } else {
                MainApp.showScreen("customer-view.fxml");
            }

        } catch (IOException | RuntimeException e) {

            AuthenticationServer.logout();
            messageLabel.setText("Unable to open dashboard.");
        }
    }
}