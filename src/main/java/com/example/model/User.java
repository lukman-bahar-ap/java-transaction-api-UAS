package com.example.model;

public class User {
    private int id;
    private String accountName;
    private String accountNumber;
    private String password;
    private String motherName;
    private int bankId;
    private String token;

    public User() {}
    public User(int id, String accountName, String accountNumber, String password, String motherName, int bankId) {
        this.id = id;
        this.accountName = accountName;
        this.accountNumber = accountNumber;
        this.password = password;
        this.motherName = motherName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMotherName() {
        return motherName;
    }

    public void setMotherName(String motherName) {
        this.motherName = motherName;
    }

    public int getBankId() {
        return bankId;
    }
    public void setBankId(int bankId) {
        this.bankId = bankId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }


}
