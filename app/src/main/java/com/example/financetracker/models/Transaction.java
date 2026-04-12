package com.example.financetracker.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Transaction {
    private String id; // Firestore document ID
    private String title;
    private double amount;
    private String category;
    private String type; // income or expense
    private String date;
    private String note;
    private @ServerTimestamp Date timestamp;

    public Transaction() {
        // Required empty constructor for Firestore
    }

    public Transaction(String title, double amount, String category, String type, String date, String note) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
        this.note = note;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
