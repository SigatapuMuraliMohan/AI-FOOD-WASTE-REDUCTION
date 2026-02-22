package com.foodwaste.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "food_items")
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double quantity;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false)
    private LocalDate expiryDate;

    private String storageLocation;
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel riskLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        calculateRisk();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        calculateRisk();
    }

    private void calculateRisk() {
        if (expiryDate == null) return;
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        if (daysLeft <= 2)      this.riskLevel = RiskLevel.HIGH;
        else if (daysLeft <= 5) this.riskLevel = RiskLevel.MEDIUM;
        else                    this.riskLevel = RiskLevel.LOW;
    }

    public enum RiskLevel { HIGH, MEDIUM, LOW }

    // ── Getters ──
    public Long getId()                 { return id; }
    public String getName()             { return name; }
    public String getCategory()         { return category; }
    public Double getQuantity()         { return quantity; }
    public String getUnit()             { return unit; }
    public LocalDate getExpiryDate()    { return expiryDate; }
    public String getStorageLocation()  { return storageLocation; }
    public String getNotes()            { return notes; }
    public RiskLevel getRiskLevel()     { return riskLevel; }
    public User getUser()               { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters ──
    public void setId(Long id)                        { this.id = id; }
    public void setName(String name)                  { this.name = name; }
    public void setCategory(String category)          { this.category = category; }
    public void setQuantity(Double quantity)          { this.quantity = quantity; }
    public void setUnit(String unit)                  { this.unit = unit; }
    public void setExpiryDate(LocalDate expiryDate)   { this.expiryDate = expiryDate; }
    public void setStorageLocation(String v)          { this.storageLocation = v; }
    public void setNotes(String notes)                { this.notes = notes; }
    public void setRiskLevel(RiskLevel riskLevel)     { this.riskLevel = riskLevel; }
    public void setUser(User user)                    { this.user = user; }
    public void setCreatedAt(LocalDateTime v)         { this.createdAt = v; }
    public void setUpdatedAt(LocalDateTime v)         { this.updatedAt = v; }
}