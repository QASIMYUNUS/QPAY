package com.example.qpay;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.io.IOException;
import java.util.List;

public class AdminController {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final StatementDAO statementDAO = new StatementDAO();

    @FXML private ListView<Customer> customerList;
    @FXML private ListView<BankAccount> accountList;

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML private ComboBox<Customer> customerBox;
    @FXML private ComboBox<String> accountTypeBox;
    @FXML private TextField openingBalanceField;

    @FXML private ComboBox<BankAccount> statementAccountBox;
    @FXML private TextArea statementArea;

    @FXML private Label accountDetails;
    @FXML private Label messageLabel;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;

    @FXML
    private void initialize() {

        accountTypeBox.getItems().addAll("SAVINGS", "CURRENT");

        customerList.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, customer) -> {

                    if (customer != null) {

                        nameField.setText(customer.getName());
                        emailField.setText(customer.getEmail());
                        phoneField.setText(customer.getPhone());

                        usernameField.clear();
                        passwordField.clear();
                    }
                });

        accountList.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, account) -> {

                    if (account != null) {

                        accountDetails.setText(
                                "Customer ID: " + account.getCustomerId()
                                        + "\nBalance: PKR " + account.getBalance()
                                        + "\nStatus: " + account.getStatus());
                    } else {
                        accountDetails.setText("");
                    }
                });

        onRefresh();
    }

    @FXML
    private void onRefresh() {

        try {

            List<Customer> customers =
                    customerDAO.getAllCustomers();

            List<BankAccount> accounts =
                    accountDAO.getAccounts();

            customerList.getItems().setAll(customers);
            customerBox.getItems().setAll(customers);

            accountList.getItems().setAll(accounts);
            statementAccountBox.getItems().setAll(accounts);

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onAddCustomer() {

        try {

            customerDAO.addCustomer(
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    usernameField.getText(),
                    passwordField.getText());

            onClear();
            onRefresh();

            messageLabel.setText("Customer created successfully.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onUpdateCustomer() {

        Customer customer =
                customerList.getSelectionModel().getSelectedItem();

        if (customer == null) {
            messageLabel.setText("Select a customer first.");
            return;
        }

        try {

            customerDAO.updateCustomer(
                    customer.getId(),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText());

            onRefresh();

            messageLabel.setText("Customer updated successfully.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onClear() {

        customerList.getSelectionModel().clearSelection();

        nameField.clear();
        emailField.clear();
        phoneField.clear();
        usernameField.clear();
        passwordField.clear();

        messageLabel.setText("");
    }

    @FXML
    private void onOpenAccount() {

        Customer customer = customerBox.getValue();
        String type = accountTypeBox.getValue();

        if (customer == null || type == null) {

            messageLabel.setText(
                    "Select a customer and account type.");

            return;
        }

        try {

            String amount = openingBalanceField.getText().trim();

            if (!amount.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                throw new IllegalArgumentException(
                        "Enter a valid opening balance.");
            }

            BigDecimal balance = new BigDecimal(amount);

            String accountNumber = accountDAO.openAccount(
                    customer.getId(), type, balance);

            openingBalanceField.clear();
            onRefresh();

            messageLabel.setText(
                    "Account opened: " + accountNumber);

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onFreeze() {
        updateStatus("FROZEN");
    }

    @FXML
    private void onActivate() {
        updateStatus("ACTIVE");
    }

    @FXML
    private void onCloseAccount() {

        if (accountList.getSelectionModel().getSelectedItem() == null) {
            messageLabel.setText("Select an account first.");
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Close this account and record any remaining balance "
                        + "as a closure payout?",
                ButtonType.YES, ButtonType.NO);

        if (alert.showAndWait().orElse(ButtonType.NO)
                == ButtonType.YES) {

            updateStatus("CLOSED");
        }
    }

    private void updateStatus(String status) {

        BankAccount account =
                accountList.getSelectionModel().getSelectedItem();

        if (account == null) {
            messageLabel.setText("Select an account first.");
            return;
        }

        try {

            accountDAO.changeStatus(
                    account.getAccountNumber(), status);

            onRefresh();

            messageLabel.setText("Account status: " + status);

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onMiniStatement() {
        loadStatement(true);
    }

    @FXML
    private void onFullStatement() {
        loadStatement(false);
    }

    private void loadStatement(boolean mini) {

        BankAccount account = statementAccountBox.getValue();

        if (account == null) {
            messageLabel.setText("Select an account first.");
            return;
        }

        try {

            List<Transactions> transactions = mini
                    ? statementDAO.getMiniStatement(
                    account.getAccountNumber())
                    : statementDAO.getFullStatement(
                    account.getAccountNumber());

            StringBuilder output = new StringBuilder();

            output.append("Account: ")
                    .append(account.getAccountNumber())
                    .append("\n\n");

            for (Transactions t : transactions) {

                output.append(t.toString());

                if (t.getCounterparty() != null) {
                    output.append(" | Other account: ")
                            .append(t.getCounterparty());
                }

                if (t.getTransferReference() != null) {
                    output.append(" | Reference: ")
                            .append(t.getTransferReference());
                }

                output.append("\n");
            }

            if (transactions.isEmpty()) {
                output.append("No transactions found.");
            }

            statementArea.setText(output.toString());

            messageLabel.setText("Statement loaded.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onChangePassword() {

        try {

            AuthenticationServer.changePassword(
                    oldPasswordField.getText(),
                    newPasswordField.getText());

            oldPasswordField.clear();
            newPasswordField.clear();

            messageLabel.setText("Password changed successfully.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onLogout() {

        try {

            AuthenticationServer.logout();
            MainApp.showScreen("login-view.fxml");

        } catch (IOException | RuntimeException e) {
            messageLabel.setText("Unable to open login screen.");
        }
    }

    private void showError(Exception e) {

        if (e instanceof SQLException) {

            SQLException sqlError = (SQLException) e;

            if (sqlError.getSQLState() != null
                    && sqlError.getSQLState().startsWith("23")) {

                messageLabel.setText(
                        "Duplicate record or invalid customer information.");

            } else {

                messageLabel.setText("Database operation failed.");
            }

        } else if (e instanceof IllegalArgumentException) {

            messageLabel.setText(e.getMessage());

        } else {

            messageLabel.setText("Unable to complete operation.");
        }
    }
}