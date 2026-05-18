package com.trendpilot.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "furniture_plans")
public class FurniturePlanEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String trendReason;

    @Column(nullable = false, length = 2000)
    private String materialRequirement;

    @Column(nullable = false, length = 3000)
    private String blueprint;

    @Column(nullable = false)
    private String blueprintDownloadUrl;

    @Column(nullable = false)
    private double materialCost;

    @Column(nullable = false)
    private double laborCost;

    @Column(nullable = false)
    private double makingCost;

    @Column(nullable = false)
    private double suggestedSellingPrice;

    @Column(nullable = false)
    private double expectedProfit;

    @Column(nullable = false, length = 1000)
    private String traditionalAestheticNotes;

    @Column(nullable = false)
    private boolean aiGenerated;

    @Column(nullable = false)
    private Instant createdAt;

    protected FurniturePlanEntity() {
    }

    public FurniturePlanEntity(String title, String trendReason, String materialRequirement, String blueprint,
                               String blueprintDownloadUrl, double materialCost, double laborCost, double makingCost,
                               double suggestedSellingPrice, double expectedProfit, String traditionalAestheticNotes,
                               boolean aiGenerated) {
        this.title = title;
        this.trendReason = trendReason;
        this.materialRequirement = materialRequirement;
        this.blueprint = blueprint;
        this.blueprintDownloadUrl = blueprintDownloadUrl;
        this.materialCost = materialCost;
        this.laborCost = laborCost;
        this.makingCost = makingCost;
        this.suggestedSellingPrice = suggestedSellingPrice;
        this.expectedProfit = expectedProfit;
        this.traditionalAestheticNotes = traditionalAestheticNotes;
        this.aiGenerated = aiGenerated;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getTrendReason() { return trendReason; }
    public String getMaterialRequirement() { return materialRequirement; }
    public String getBlueprint() { return blueprint; }
    public String getBlueprintDownloadUrl() { return blueprintDownloadUrl; }
    public double getMaterialCost() { return materialCost; }
    public double getLaborCost() { return laborCost; }
    public double getMakingCost() { return makingCost; }
    public double getSuggestedSellingPrice() { return suggestedSellingPrice; }
    public double getExpectedProfit() { return expectedProfit; }
    public String getTraditionalAestheticNotes() { return traditionalAestheticNotes; }
    public boolean isAiGenerated() { return aiGenerated; }
    public Instant getCreatedAt() { return createdAt; }

    public void setBlueprintDownloadUrl(String blueprintDownloadUrl) {
        this.blueprintDownloadUrl = blueprintDownloadUrl;
    }
}
