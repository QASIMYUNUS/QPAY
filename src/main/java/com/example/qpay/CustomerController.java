package com.example.qpay;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.io.IOException;
import java.util.List;

public class CustomerController {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final BankingService bankingService = new BankingService();
    private final StatementDAO statementDAO = new StatementDAO();

    @FXML private Label welcomeLabel;
    @FXML private Label balanceLabel;
    @FXML private Label accountStatusLabel;
    @FXML private Label messageLabel;

    @FXML private ComboBox<BankAccount> accountBox;

    @FXML private TextField amountField;
    @FXML private TextField destinationField;

    @FXML private TextArea statementArea;

    @FXML private Label profileName;
    @FXML private Label profileEmail;
    @FXML private Label profilePhone;
    @FXML private Label profileUsername;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;

    @FXML
    private void initialize() {

        accountBox.valueProperty().addListener(
                (observable, oldValue, account) -> {

                    displayAccount(account);
                    statementArea.clear();
                });

        onRefresh();
    }

    private void displayAccount(BankAccount account) {

        if (account == null) {

            balanceLabel.setText("No account selected.");
            accountStatusLabel.setText("");
            return;
        }

        balanceLabel.setText(
                "Balance: PKR " + account.getBalance());

        accountStatusLabel.setText(
                "Type: " + account.getAccountType()
                        + " | Status: " + account.getStatus());
    }

    private void refreshData() throws SQLException {

        Customer customer = customerDAO.getMyProfile();

        welcomeLabel.setText("Welcome, " + customer.getName());

        profileName.setText("Name: " + customer.getName());
        profileEmail.setText("Email: " + customer.getEmail());
        profilePhone.setText("Phone: " + customer.getPhone());

        profileUsername.setText("Username: "
                + AuthenticationServer.getCurrentUser().getUsername());

        String selectedNumber = accountBox.getValue() == null
                ? null : accountBox.getValue().getAccountNumber();

        List<BankAccount> accounts = accountDAO.getAccounts();

        accountBox.getItems().setAll(accounts);

        accountBox.getSelectionModel().clearSelection();

        for (BankAccount account : accounts) {

            if (account.getAccountNumber().equals(selectedNumber)) {
                accountBox.setValue(account);
                break;
            }
        }

        if (accountBox.getValue() == null && !accounts.isEmpty()) {

            accountBox.getSelectionModel().selectFirst();
        }

        displayAccount(accountBox.getValue());
    }

    @FXML
    private void onRefresh() {

        try {

            refreshData();
            messageLabel.setText("Account information refreshed.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    private BankAccount getSelectedAccount() {

        BankAccount account = accountBox.getValue();

        if (account == null) {
            throw new IllegalArgumentException(
                    "Select an account first.");
        }

        return account;
    }

    private BigDecimal getAmount() {

        String amount = amountField.getText().trim();

        if (!amount.matches("[0-9]+(\\.[0-9]{1,2})?")) {

            throw new IllegalArgumentException(
                    "Enter a valid monetary amount.");
        }

        return new BigDecimal(amount);
    }

    @FXML
    private void onDeposit() {

        try {

            bankingService.deposit(
                    getSelectedAccount().getAccountNumber(),
                    getAmount());

            completeOperation("Deposit successful.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onWithdraw() {

        try {

            bankingService.withdraw(
                    getSelectedAccount().getAccountNumber(),
                    getAmount());

            completeOperation("Withdrawal successful.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    @FXML
    private void onTransfer() {

        try {

            bankingService.transfer(
                    getSelectedAccount().getAccountNumber(),
                    destinationField.getText(),
                    getAmount());

            destinationField.clear();

            completeOperation("Transfer successful.");

        } catch (SQLException | RuntimeException e) {
            showError(e);
        }
    }

    private void completeOperation(String message) {

        amountField.clear();
        statementArea.clear();

        try {

            refreshData();
            messageLabel.setText(message);

        } catch (SQLException | RuntimeException e) {

            messageLabel.setText(
                    message + " Please refresh your account information.");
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

        try {

            String accountNumber =
                    getSelectedAccount().getAccountNumber();

            List<Transactions> transactions = mini
                    ? statementDAO.getMiniStatement(accountNumber)
                    : statementDAO.getFullStatement(accountNumber);

            StringBuilder output = new StringBuilder();

            output.append("Account: ")
                    .append(accountNumber)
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

            messageLabel.setText("Database operation failed.");

        } else if (e instanceof IllegalArgumentException) {

            messageLabel.setText(e.getMessage());

        } else {

            messageLabel.setText("Unable to complete operation.");
        }
    }
}