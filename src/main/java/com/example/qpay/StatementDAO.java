package com.example.qpay;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatementDAO {

    private final AccountDAO accountDAO = new AccountDAO();

    public List<Transactions> getMiniStatement(String accountNumber)
            throws SQLException {

        return getStatement(accountNumber, true);
    }

    public List<Transactions> getFullStatement(String accountNumber)
            throws SQLException {

        return getStatement(accountNumber, false);
    }

    private List<Transactions> getStatement(String accountNumber,
                                            boolean mini)
            throws SQLException {

        User user = AuthenticationServer.getCurrentUser();

        List<Transactions> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions WHERE account_no = ?";

        if (mini) {
            sql += " ORDER BY created_at DESC, id DESC LIMIT 5";
        } else {
            sql += " ORDER BY created_at ASC, id ASC";
        }

        try (Connection con = DBConnection.getConnection()) {

            BankAccount account =
                    accountDAO.findAccount(con, accountNumber, false);

            if (!user.isAdmin()
                    && account.getCustomerId() != user.getCustomerId()) {

                throw new IllegalArgumentException("Access denied.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, accountNumber);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Transactions transaction = new Transactions(
                                rs.getLong("id"),
                                rs.getString("account_no"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getBigDecimal("resulting_balance"),
                                rs.getTimestamp("created_at")
                                        .toLocalDateTime(),
                                rs.getString("counterparty"),
                                rs.getString("transfer_ref")
                        );

                        transactions.add(transaction);
                    }
                }
            }
        }

        return transactions;
    }
}