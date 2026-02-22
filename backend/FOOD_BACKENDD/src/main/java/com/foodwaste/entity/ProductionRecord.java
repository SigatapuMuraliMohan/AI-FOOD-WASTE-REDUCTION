package com.foodwaste.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_records")
public class ProductionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String foodItem;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double quantityProduced;

    @Column(nullable = false)
    private Double quantitySold;

    @Column(nullable = false)
    private Double quantityWasted;

    @Column(nullable = false)
    private LocalDate recordDate;

    private String dayOfWeek;
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.recordDate == null) this.recordDate = LocalDate.now();
        this.dayOfWeek = this.recordDate.getDayOfWeek().toString();
    }

    // ── Getters ──
    public Long getId()                  { return id; }
    public String getFoodItem()          { return foodItem; }
    public String getCategory()          { return category; }
    public Double getQuantityProduced()  { return quantityProduced; }
    public Double getQuantitySold()      { return quantitySold; }
    public Double getQuantityWasted()    { return quantityWasted; }
    public LocalDate getRecordDate()     { return recordDate; }
    public String getDayOfWeek()         { return dayOfWeek; }
    public String getNotes()             { return notes; }
    public User getUser()                { return user; }
    public LocalDateTime getCreatedAt()  { return createdAt; }

    // ── Setters ──
    public void setId(Long id)                       { this.id = id; }
    public void setFoodItem(String foodItem)         { this.foodItem = foodItem; }
    public void setCategory(String category)         { this.category = category; }
    public void setQuantityProduced(Double v)        { this.quantityProduced = v; }
    public void setQuantitySold(Double v)            { this.quantitySold = v; }
    public void setQuantityWasted(Double v)          { this.quantityWasted = v; }
    public void setRecordDate(LocalDate recordDate)  { this.recordDate = recordDate; }
    public void setDayOfWeek(String dayOfWeek)       { this.dayOfWeek = dayOfWeek; }
    public void setNotes(String notes)               { this.notes = notes; }
    public void setUser(User user)                   { this.user = user; }
    public void setCreatedAt(LocalDateTime v)        { this.createdAt = v; }
}