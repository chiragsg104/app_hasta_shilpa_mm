package com.trendpilot.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "material_batches")
public class MaterialBatchEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productName;
    private int bambooPoles;
    private int caneBundles;
    private double materialCost;
    private double hoursWorked;
    private Instant createdAt;

    protected MaterialBatchEntity() {
    }

    public MaterialBatchEntity(String productName, int bambooPoles, int caneBundles, double materialCost, double hoursWorked) {
        this.productName = productName;
        this.bambooPoles = bambooPoles;
        this.caneBundles = caneBundles;
        this.materialCost = materialCost;
        this.hoursWorked = hoursWorked;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getProductName() { return productName; }
    public int getBambooPoles() { return bambooPoles; }
    public int getCaneBundles() { return caneBundles; }
    public double getMaterialCost() { return materialCost; }
    public double getHoursWorked() { return hoursWorked; }
    public Instant getCreatedAt() { return createdAt; }
}
