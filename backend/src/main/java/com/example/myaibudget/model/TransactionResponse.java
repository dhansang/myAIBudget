package com.example.myaibudget.model;

public class TransactionResponse {
    private Long id;
    private String date;
    private String description;
    private Double amount;
    private String merchant;
    private String category;
    private String source;

    public TransactionResponse() {
    }

    public TransactionResponse(Long id, String date, String description, Double amount, String merchant, String category, String source) {
        this.id = id;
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
}
