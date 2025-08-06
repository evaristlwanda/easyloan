package com.example.easyloanapp;

public class LoanModel {
    private String id; // Firestore document ID
    private int amount;
    private String duration;
    private String accountType;
    private String accountNumber;
    private String status;
    private String userId;
    private long timestamp;

    // Required empty constructor for Firebase
    public LoanModel() {
    }

    public LoanModel(String id, int amount, String duration, String accountType, String accountNumber, String status, String userId, long timestamp) {
        this.id = id;
        this.amount = amount;
        this.duration = duration;
        this.accountType = accountType;
        this.accountNumber = accountNumber;
        this.status = status;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    // Getters
    public String getId() {
        return id;
    }

    public int getAmount() {
        return amount;
    }

    public String getDuration() {
        return duration;
    }

    public String getAccountType() {
        return accountType;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getStatus() {
        return status;
    }

    public String getUserId() {
        return userId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
