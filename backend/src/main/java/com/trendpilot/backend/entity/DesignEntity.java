package com.trendpilot.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "designs")
public class DesignEntity {
    @Id
    @Column(nullable = false, length = 80)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private String dimensions;

    @Column(nullable = false)
    private String difficulty;

    @Column(nullable = false)
    private int trendScore;

    @Column(nullable = false, length = 1000)
    private String blueprintNotes;

    @Column(nullable = false, length = 1000)
    private String imageUrl;

    @Column(nullable = false, length = 1000)
    private String blueprintUrl;

    protected DesignEntity() {
    }

    public DesignEntity(String id, String title, String category, String description, String dimensions,
                        String difficulty, int trendScore, String blueprintNotes, String imageUrl, String blueprintUrl) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.dimensions = dimensions;
        this.difficulty = difficulty;
        this.trendScore = trendScore;
        this.blueprintNotes = blueprintNotes;
        this.imageUrl = imageUrl;
        this.blueprintUrl = blueprintUrl;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getDimensions() { return dimensions; }
    public String getDifficulty() { return difficulty; }
    public int getTrendScore() { return trendScore; }
    public String getBlueprintNotes() { return blueprintNotes; }
    public String getImageUrl() { return imageUrl; }
    public String getBlueprintUrl() { return blueprintUrl; }
}
