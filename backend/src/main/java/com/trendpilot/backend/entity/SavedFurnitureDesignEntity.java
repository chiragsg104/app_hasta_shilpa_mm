package com.trendpilot.backend.entity;

import com.trendpilot.backend.model.SaveAssistantDesignRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "saved_furniture_designs")
public class SavedFurnitureDesignEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long sourcePlanId;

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
    private double makingCost;

    @Column(nullable = false)
    private double suggestedSellingPrice;

    @Column(nullable = false)
    private double expectedProfit;

    @Column(nullable = false, length = 1000)
    private String traditionalAestheticNotes;

    @Column(nullable = false)
    private Instant savedAt;

    protected SavedFurnitureDesignEntity() {
    }

    public SavedFurnitureDesignEntity(FurniturePlanEntity source) {
        this.sourcePlanId = source.getId();
        this.title = source.getTitle();
        this.trendReason = source.getTrendReason();
        this.materialRequirement = source.getMaterialRequirement();
        this.blueprint = source.getBlueprint();
        this.blueprintDownloadUrl = source.getBlueprintDownloadUrl();
        this.materialCost = source.getMaterialCost();
        this.makingCost = source.getMakingCost();
        this.suggestedSellingPrice = source.getSuggestedSellingPrice();
        this.expectedProfit = source.getExpectedProfit();
        this.traditionalAestheticNotes = source.getTraditionalAestheticNotes();
        this.savedAt = Instant.now();
    }

    public SavedFurnitureDesignEntity(SaveAssistantDesignRequest request) {
        this.sourcePlanId = 0L;
        this.title = clamp(request.title(), 240);
        String analysis = request.assistantAnalysis() == null ? "" : request.assistantAnalysis();
        this.trendReason = clamp(analysis, 1000);
        String materials = request.materialEstimate() == null ? "" : request.materialEstimate();
        this.materialRequirement = clamp(materials, 2000);
        String bp = request.blueprintNotes() == null ? "" : request.blueprintNotes();
        this.blueprint = clamp(bp, 3000);
        this.blueprintDownloadUrl = "";
        double materialCost = nz(request.materialCost());
        double laborCost = nz(request.laborCost());
        double makingCost = request.makingCost() != null ? request.makingCost() : money(materialCost + laborCost);
        double suggested = nz(request.suggestedSellingPrice());
        double profit = request.expectedProfit() != null ? request.expectedProfit() : money(suggested - makingCost);
        this.materialCost = money(materialCost);
        this.makingCost = money(makingCost);
        this.suggestedSellingPrice = money(suggested);
        this.expectedProfit = money(profit);
        String notes = request.aestheticNotes() == null ? "" : request.aestheticNotes();
        this.traditionalAestheticNotes = clamp(notes, 1000);
        this.savedAt = Instant.now();
    }

    private static double nz(Double v) {
        return v == null ? 0.0 : v;
    }

    private static double money(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String clamp(String value, int max) {
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max - 3) + "...";
    }

    public Long getId() { return id; }
    public Long getSourcePlanId() { return sourcePlanId; }
    public String getTitle() { return title; }
    public String getTrendReason() { return trendReason; }
    public String getMaterialRequirement() { return materialRequirement; }
    public String getBlueprint() { return blueprint; }
    public String getBlueprintDownloadUrl() { return blueprintDownloadUrl; }
    public double getMaterialCost() { return materialCost; }
    public double getMakingCost() { return makingCost; }
    public double getSuggestedSellingPrice() { return suggestedSellingPrice; }
    public double getExpectedProfit() { return expectedProfit; }
    public String getTraditionalAestheticNotes() { return traditionalAestheticNotes; }
    public Instant getSavedAt() { return savedAt; }
}
