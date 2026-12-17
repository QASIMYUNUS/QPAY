package com.example.qpay;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AccountDAO {

    private void requireAdmin() {
        if (!AuthenticationServer.getCurrentUser().isAdmin()) {
            throw new IllegalArgumentException("Access denied.");
        }
    }

    public String openAccount(int customerId, String accountType,
                              BigDecimal openingBalance)
            throws SQLException {

        requireAdmin();

        if (!"SAVINGS".equals(accountType)
                && !"CURRENT".equals(accountType)) {
            throw new IllegalArgumentException("Invalid account type.");
        }

        if (openingBalance == null || openingBalance.signum() < 0
                || openingBalance.scale() > 2
                || openingBalance.compareTo(
                new BigDecimal("1000000000")) > 0) {
            throw new IllegalArgumentException("Invalid opening balance.");
        }

        boolean savings = accountType.equals("SAVINGS");

        BigDecimal minimumBalance = savings
                ? new BigDecimal("500") : BigDecimal.ZERO;

        BigDecimal interestRate = savings
                ? new BigDecimal("2") : BigDecimal.ZERO;

        BigDecimal overdraftLimit = savings
                ? BigDecimal.ZERO : new BigDecimal("10000");

        BigDecimal overdraftFee = savings
                ? BigDecimal.ZERO : new BigDecimal("100");

        if (openingBalance.compareTo(minimumBalance) < 0) {
            throw new IllegalArgumentException(
                    "Minimum opening balance is PKR 500.");
        }

        String accountNumber = "ACC-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();

        String sql = "INSERT INTO accounts "
                + "(account_no, customer_id, account_type, balance, "
                + "minimum_balance, interest_rate, overdraft_limit, overdraft_fee) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, accountNumber);
                ps.setInt(2, customerId);
                ps.setString(3, accountType);
                ps.setBigDecimal(4, openingBalance);
                ps.setBigDecimal(5, minimumBalance);
                ps.setBigDecimal(6, interestRate);
                ps.setBigDecimal(7, overdraftLimit);
                ps.setBigDecimal(8, overdraftFee);

                ps.executeUpdate();

                if (openingBalance.signum() > 0) {
                    recordTransaction(con, accountNumber, "OPENING",
                            openingBalance, openingBalance, null, null);
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }

        return accountNumber;
    }

    private BankAccount mapAccount(ResultSet rs) throws SQLException {

        String number = rs.getString("account_no");
        int customerId = rs.getInt("customer_id");
        String status = rs.getString("status");
        BigDecimal balance = rs.getBigDecimal("balance");

        if ("SAVINGS".equals(rs.getString("account_type"))) {

            return new SavingsAccount(
                    number, customerId, balance, status,
                    rs.getBigDecimal("minimum_balance"),
                    rs.getBigDecimal("interest_rate")
            );
        }

        if ("CURRENT".equals(rs.getString("account_type"))) {

            return new CurrentAccount(
                    number, customerId, balance, status,
                    rs.getBigDecimal("overdraft_limit"),
                    rs.getBigDecimal("overdraft_fee")
            );
        }

        throw new SQLException("Unknown account type.");
    }

    public List<BankAccount> getAccounts() throws SQLException {

        User user = AuthenticationServer.getCurrentUser();

        List<BankAccount> accounts = new ArrayList<>();

        String sql = user.isAdmin()
                ? "SELECT * FROM accounts"
                : "SELECT * FROM accounts WHERE customer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (!user.isAdmin()) {
                ps.setInt(1, user.getCustomerId());
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    accounts.add(mapAccount(rs));
                }
            }
        }

        return accounts;
    }

    BankAccount findAccount(Connection con, String accountNumber,
                            boolean lock) throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_no = ?";

        if (lock) {
            sql += " FOR UPDATE";
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapAccount(rs);
                }
            }
        }

        throw new IllegalArgumentException("Account not found.");
    }

    void updateBalance(Connection con, String accountNumber,
                       BigDecimal balance) throws SQLException {

        String sql = "UPDATE accounts SET balance = ? "
                + "WHERE account_no = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, balance);
            ps.setString(2, accountNumber);

            ps.executeUpdate();
        }
    }

    void recordTransaction(Connection con, String accountNumber,
                           String type, BigDecimal amount,
                           BigDecimal balance, String counterparty,
                           String reference) throws SQLException {

        String sql = "INSERT INTO transactions "
                + "(account_no, transaction_type, amount, "
                + "resulting_balance, counterparty, transfer_ref) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balance);
            ps.setString(5, counterparty);
            ps.setString(6, reference);

            ps.executeUpdate();
        }
    }

    public void changeStatus(String accountNumber, String status)
            throws SQLException {

        requireAdmin();

        if (!"ACTIVE".equals(status)
                && !"FROZEN".equals(status)
                && !"CLOSED".equals(status)) {

            throw new IllegalArgumentException("Invalid account status.");
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BankAccount account =
                        findAccount(con, accountNumber, true);

                if ("CLOSED".equals(account.getStatus())) {
                    throw new IllegalArgumentException(
                            "A closed account cannot be reopened.");
                }

                if ("CLOSED".equals(status)) {

                    account.validateActive();

                    if (account.getBalance().signum() < 0) {
                        throw new IllegalArgumentException(
                                "Clear the overdraft before closing.");
                    }

                    if (account.getBalance().signum() > 0) {

                        updateBalance(con, accountNumber, BigDecimal.ZERO);

                        recordTransaction(con, accountNumber,
                                "CLOSURE_PAYOUT", account.getBalance(),
                                BigDecimal.ZERO, null, null);
                    }
                }

                String sql = "UPDATE accounts SET status = ? "
                        + "WHERE account_no = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, status);
                    ps.setString(2, accountNumber);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}