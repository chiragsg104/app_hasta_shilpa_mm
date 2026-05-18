package com.trendpilot.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "marketplace_listings")
public class MarketplaceListingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private double price;
    private String status;
    private Instant createdAt;

    protected MarketplaceListingEntity() {
    }

    public MarketplaceListingEntity(String title, String description, double price) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.status = "LISTED";
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
