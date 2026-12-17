package com.example.qpay;

import java.math.BigDecimal;

public class CurrentAccount extends BankAccount {

    private BigDecimal overdraftLimit;
    private BigDecimal overdraftFee;

    public CurrentAccount(String accountNumber, int customerId,
                          BigDecimal balance, String status,
                          BigDecimal overdraftLimit,
                          BigDecimal overdraftFee) {

        super(accountNumber, customerId, balance, status);

        this.overdraftLimit = overdraftLimit;
        this.overdraftFee = overdraftFee;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public BigDecimal getOverdraftFee() {
        return overdraftFee;
    }

    @Override
    public BigDecimal withdraw(BigDecimal amount) {

        validateActive();
        validateAmount(amount);

        BigDecimal newBalance = getBalance().subtract(amount);

        if (newBalance.signum() < 0) {
            newBalance = newBalance.subtract(overdraftFee);
        }

        if (newBalance.compareTo(overdraftLimit.negate()) < 0) {
            throw new IllegalArgumentException(
                    "Overdraft limit exceeded.");
        }

        return newBalance;
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}