package com.foodwaste.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "waste_logs")
public class WasteLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String foodName;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double quantityWasted;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false)
    private String reason;

    private Double estimatedCostLoss;

    @Column(nullable = false)
    private LocalDate wasteDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.wasteDate == null) this.wasteDate = LocalDate.now();
    }

    // ── Getters ──
    public Long getId()                  { return id; }
    public String getFoodName()          { return foodName; }
    public String getCategory()          { return category; }
    public Double getQuantityWasted()    { return quantityWasted; }
    public String getUnit()              { return unit; }
    public String getReason()            { return reason; }
    public Double getEstimatedCostLoss() { return estimatedCostLoss; }
    public LocalDate getWasteDate()      { return wasteDate; }
    public User getUser()                { return user; }
    public LocalDateTime getCreatedAt()  { return createdAt; }

    // ── Setters ──
    public void setId(Long id)                          { this.id = id; }
    public void setFoodName(String foodName)            { this.foodName = foodName; }
    public void setCategory(String category)            { this.category = category; }
    public void setQuantityWasted(Double v)             { this.quantityWasted = v; }
    public void setUnit(String unit)                    { this.unit = unit; }
    public void setReason(String reason)                { this.reason = reason; }
    public void setEstimatedCostLoss(Double v)          { this.estimatedCostLoss = v; }
    public void setWasteDate(LocalDate wasteDate)       { this.wasteDate = wasteDate; }
    public void setUser(User user)                      { this.user = user; }
    public void setCreatedAt(LocalDateTime v)           { this.createdAt = v; }
}