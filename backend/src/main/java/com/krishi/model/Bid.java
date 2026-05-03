package com.krishi.model;

public class Bid {
    private Long id;
    private String buyer;
    private double bidAmount;
    private String status; // PENDING, ACCEPTED, REJECTED

    public Bid() {}

    public Bid(String buyer, double bidAmount) {
        this.buyer = buyer;
        this.bidAmount = bidAmount;
        this.status = "PENDING";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBuyer() { return buyer; }
    public void setBuyer(String buyer) { this.buyer = buyer; }

    public double getBidAmount() { return bidAmount; }
    public void setBidAmount(double bidAmount) { this.bidAmount = bidAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}