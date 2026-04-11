package com.example.financetracker.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Budget {
    private String id;
    private double amount;
    private @ServerTimestamp Date timestamp;

    public Budget() {
        // Required empty constructor for Firestore
    }

    public Budget(double amount) {
        this.amount = amount;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
