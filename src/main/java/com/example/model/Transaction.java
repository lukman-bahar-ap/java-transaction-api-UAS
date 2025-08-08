package com.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private String accountNumber;
    private String transactionType; // contoh: "TRANSFER", "DEPOSIT", "WITHDRAWAL"
    private String debitCredit;     // "DEBIT" atau "CREDIT"
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private String description;

    // Constructor kosong
    public Transaction() {
    }

    // Constructor lengkap
    public Transaction(int id, String accountNumber, String transactionType, String debitCredit, BigDecimal amount, LocalDateTime transactionDate, String description) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.debitCredit = debitCredit;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getDebitCredit() {
        return debitCredit;
    }

    public void setDebitCredit(String debitCredit) {
        this.debitCredit = debitCredit;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    // public LocalDate getTransactionDate() {
    //     return transactionDate;
    // }

    // public void setTransactionDate(LocalDate transactionDate) {
    //     this.transactionDate = transactionDate;
    // }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }


    public String toJson() {
        return String.format(
            "{" +
            "\"id\":%d," +
            "\"accountNumber\":\"%s\"," +
            "\"transactionType\":\"%s\"," +
            "\"debitCredit\":\"%s\"," +
            "\"amount\":%.2f," +
            "\"transactionDate\":\"%s\"," +
            "\"description\":\"%s\"" +
            "}",
            id,
            escapeJson(accountNumber),
            escapeJson(transactionType),
            escapeJson(debitCredit),
            amount,
            transactionDate.toString(),
            escapeJson(description)
        );
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
