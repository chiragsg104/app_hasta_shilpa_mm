package com.trendpilot.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "trends")
public class TrendEntity {
    @Id
    @Column(nullable = false, length = 80)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, length = 1000)
    private String summary;

    @Column(nullable = false)
    private int momentum;

    @Column(nullable = false)
    private String timeframe;

    @Column(nullable = false, length = 1000)
    private String opportunity;

    protected TrendEntity() {
    }

    public TrendEntity(String id, String title, String category, String summary, int momentum, String timeframe, String opportunity) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.summary = summary;
        this.momentum = momentum;
        this.timeframe = timeframe;
        this.opportunity = opportunity;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getSummary() {
        return summary;
    }

    public int getMomentum() {
        return momentum;
    }

    public String getTimeframe() {
        return timeframe;
    }

    public String getOpportunity() {
        return opportunity;
    }
}
