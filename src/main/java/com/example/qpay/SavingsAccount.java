package com.example.qpay;

import java.math.BigDecimal;

public class SavingsAccount extends BankAccount {

    private BigDecimal minimumBalance;
    private BigDecimal interestRate;

    public SavingsAccount(String accountNumber, int customerId,
                          BigDecimal balance, String status,
                          BigDecimal minimumBalance,
                          BigDecimal interestRate) {

        super(accountNumber, customerId, balance, status);

        this.minimumBalance = minimumBalance;
        this.interestRate = interestRate;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    @Override
    public BigDecimal withdraw(BigDecimal amount) {

        validateActive();
        validateAmount(amount);

        BigDecimal newBalance = getBalance().subtract(amount);

        if (newBalance.compareTo(minimumBalance) < 0) {
            throw new IllegalArgumentException(
                    "Minimum balance must be maintained.");
        }

        return newBalance;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}