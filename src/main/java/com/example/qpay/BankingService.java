package com.example.qpay;

import java.sql.*;
import java.math.BigDecimal;
import java.util.UUID;

public class BankingService {

    private final AccountDAO accountDAO = new AccountDAO();

    private User requireCustomer() {

        User user = AuthenticationServer.getCurrentUser();

        if (!user.isCustomer()) {
            throw new IllegalArgumentException("Access denied.");
        }

        return user;
    }

    private void checkOwnership(BankAccount account, User user) {

        if (account.getCustomerId() != user.getCustomerId()) {
            throw new IllegalArgumentException(
                    "You cannot access this account.");
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0
                || amount.scale() > 2
                || amount.compareTo(
                new BigDecimal("1000000000")) > 0) {

            throw new IllegalArgumentException(
                    "Enter a valid transaction amount.");
        }
    }

    private String validateAccountNumber(String number) {

        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException(
                    "Enter an account number.");
        }

        return number.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public void deposit(String accountNumber, BigDecimal amount)
            throws SQLException {

        User user = requireCustomer();

        accountNumber = validateAccountNumber(accountNumber);
        validateAmount(amount);

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BankAccount account =
                        accountDAO.findAccount(con, accountNumber, true);

                checkOwnership(account, user);

                BigDecimal newBalance = account.deposit(amount);

                accountDAO.updateBalance(con, accountNumber, newBalance);

                accountDAO.recordTransaction(con, accountNumber,
                        "DEPOSIT", amount, newBalance, null, null);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    public void withdraw(String accountNumber, BigDecimal amount)
            throws SQLException {

        User user = requireCustomer();

        accountNumber = validateAccountNumber(accountNumber);
        validateAmount(amount);

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BankAccount account =
                        accountDAO.findAccount(con, accountNumber, true);

                checkOwnership(account, user);

                BigDecimal newBalance = account.withdraw(amount);

                BigDecimal balanceBeforeFee =
                        account.getBalance().subtract(amount);

                BigDecimal fee =
                        balanceBeforeFee.subtract(newBalance);

                accountDAO.updateBalance(con, accountNumber, newBalance);

                accountDAO.recordTransaction(con, accountNumber,
                        "WITHDRAWAL", amount, balanceBeforeFee, null, null);

                if (fee.signum() > 0) {

                    accountDAO.recordTransaction(con, accountNumber,
                            "OVERDRAFT_FEE", fee, newBalance, null, null);
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    public void transfer(String fromAccount, String toAccount,
                         BigDecimal amount) throws SQLException {

        User user = requireCustomer();

        fromAccount = validateAccountNumber(fromAccount);
        toAccount = validateAccountNumber(toAccount);

        validateAmount(amount);

        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account.");
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BankAccount sender;
                BankAccount receiver;

                // Lock both accounts in a consistent order.

                if (fromAccount.compareTo(toAccount) < 0) {

                    sender = accountDAO.findAccount(
                            con, fromAccount, true);

                    receiver = accountDAO.findAccount(
                            con, toAccount, true);

                } else {

                    receiver = accountDAO.findAccount(
                            con, toAccount, true);

                    sender = accountDAO.findAccount(
                            con, fromAccount, true);
                }

                checkOwnership(sender, user);

                BigDecimal senderBalance = sender.withdraw(amount);
                BigDecimal receiverBalance = receiver.deposit(amount);

                BigDecimal balanceBeforeFee =
                        sender.getBalance().subtract(amount);

                BigDecimal fee =
                        balanceBeforeFee.subtract(senderBalance);

                String reference = UUID.randomUUID().toString();

                accountDAO.updateBalance(
                        con, fromAccount, senderBalance);

                accountDAO.updateBalance(
                        con, toAccount, receiverBalance);

                accountDAO.recordTransaction(con, fromAccount,
                        "TRANSFER_OUT", amount, balanceBeforeFee,
                        toAccount, reference);

                if (fee.signum() > 0) {

                    accountDAO.recordTransaction(con, fromAccount,
                            "OVERDRAFT_FEE", fee, senderBalance,
                            null, reference);
                }

                accountDAO.recordTransaction(con, toAccount,
                        "TRANSFER_IN", amount, receiverBalance,
                        fromAccount, reference);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }
}