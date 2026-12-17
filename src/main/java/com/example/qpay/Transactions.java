package com.example.qpay;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transactions {

    private long id;
    private String accountNumber;
    private String type;
    private BigDecimal amount;
    private BigDecimal resultingBalance;
    private LocalDateTime dateTime;
    private String counterparty;
    private String transferReference;

    public Transactions(long id, String accountNumber, String type,
                        BigDecimal amount, BigDecimal resultingBalance,
                        LocalDateTime dateTime, String counterparty,
                        String transferReference) {

        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.resultingBalance = resultingBalance;
        this.dateTime = dateTime;
        this.counterparty = counterparty;
        this.transferReference = transferReference;
    }

    public long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getResultingBalance() {
        return resultingBalance;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getCounterparty() {
        return counterparty;
    }

    public String getTransferReference() {
        return transferReference;
    }

    @Override
    public String toString() {
        return dateTime + " | " + type
                + " | PKR " + amount
                + " | Balance: PKR " + resultingBalance;
    }
}