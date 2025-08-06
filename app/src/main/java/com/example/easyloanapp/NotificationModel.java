package com.example.easyloanapp;

public class NotificationModel {
    private String title, message;
    private long timestamp;

    public NotificationModel() {} // Required for Firebase

    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
}
