package com.example.myaibudget.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String date;
    private String description;
    private Double amount;
    private String merchant;
    private String category;
    private String source;

    public Transaction() {
    }

    public Transaction(String date, String description, Double amount, String merchant, String category, String source) {
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.merchant = merchant;
        this.category = category;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public Double getAmount() {
        return amount;
    }

    public String getMerchant() {
        return merchant;
    }

    public String getCategory() {
        return category;
    }

    public String getSource() {
        return source;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
