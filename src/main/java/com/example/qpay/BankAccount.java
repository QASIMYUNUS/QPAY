package com.example.qpay;

import java.math.BigDecimal;

public abstract class BankAccount {

    private String accountNumber;
    private int customerId;
    private BigDecimal balance;
    private String status;

    public BankAccount(String accountNumber, int customerId,
                       BigDecimal balance, String status) {

        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
        this.status = status;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public void validateActive() {
        if (!"ACTIVE".equals(status)) {
            throw new IllegalArgumentException(
                    "Account is " + status);
        }
    }

    public void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0
                || amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Enter a valid positive amount.");
        }
    }

    public BigDecimal deposit(BigDecimal amount) {
        validateActive();
        validateAmount(amount);
        return balance.add(amount);
    }

    public abstract BigDecimal withdraw(BigDecimal amount);

    public abstract String getAccountType();

    @Override
    public String toString() {
        return accountNumber + " - " + getAccountType()
                + " - PKR " + balance;
    }
}