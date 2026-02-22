package com.foodwaste.dto;

import com.foodwaste.entity.FoodItem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class FoodItemDTOs {

    // ── Request ──
    public static class FoodItemRequest {
        private String    name;
        private String    category;
        private Double    quantity;
        private String    unit;
        private LocalDate expiryDate;
        private String    storageLocation;
        private String    notes;

        public String    getName()            { return name; }
        public String    getCategory()        { return category; }
        public Double    getQuantity()        { return quantity; }
        public String    getUnit()            { return unit; }
        public LocalDate getExpiryDate()      { return expiryDate; }
        public String    getStorageLocation() { return storageLocation; }
        public String    getNotes()           { return notes; }

        public void setName(String v)            { this.name = v; }
        public void setCategory(String v)        { this.category = v; }
        public void setQuantity(Double v)        { this.quantity = v; }
        public void setUnit(String v)            { this.unit = v; }
        public void setExpiryDate(LocalDate v)   { this.expiryDate = v; }
        public void setStorageLocation(String v) { this.storageLocation = v; }
        public void setNotes(String v)           { this.notes = v; }
    }

    // ── Response ──
    public static class FoodItemResponse {
        private Long               id;
        private String             name;
        private String             category;
        private Double             quantity;
        private String             unit;
        private LocalDate          expiryDate;
        private String             storageLocation;
        private String             notes;
        private FoodItem.RiskLevel riskLevel;
        private long               daysUntilExpiry;
        private LocalDateTime      createdAt;

        public static FoodItemResponse from(FoodItem item) {
            FoodItemResponse r  = new FoodItemResponse();
            r.id                = item.getId();
            r.name              = item.getName();
            r.category          = item.getCategory();
            r.quantity          = item.getQuantity();
            r.unit              = item.getUnit();
            r.expiryDate        = item.getExpiryDate();
            r.storageLocation   = item.getStorageLocation();
            r.notes             = item.getNotes();
            r.riskLevel         = item.getRiskLevel();
            r.daysUntilExpiry   = ChronoUnit.DAYS.between(LocalDate.now(), item.getExpiryDate());
            r.createdAt         = item.getCreatedAt();
            return r;
        }

        public Long               getId()              { return id; }
        public String             getName()            { return name; }
        public String             getCategory()        { return category; }
        public Double             getQuantity()        { return quantity; }
        public String             getUnit()            { return unit; }
        public LocalDate          getExpiryDate()      { return expiryDate; }
        public String             getStorageLocation() { return storageLocation; }
        public String             getNotes()           { return notes; }
        public FoodItem.RiskLevel getRiskLevel()       { return riskLevel; }
        public long               getDaysUntilExpiry() { return daysUntilExpiry; }
        public LocalDateTime      getCreatedAt()       { return createdAt; }
    }

    // ── Summary ──
    public static class InventorySummary {
        private long totalItems;
        private long highRiskItems;
        private long mediumRiskItems;
        private long lowRiskItems;
        private long expiringToday;

        public InventorySummary() {}

        public InventorySummary(long totalItems, long highRiskItems,
                                long mediumRiskItems, long lowRiskItems,
                                long expiringToday) {
            this.totalItems      = totalItems;
            this.highRiskItems   = highRiskItems;
            this.mediumRiskItems = mediumRiskItems;
            this.lowRiskItems    = lowRiskItems;
            this.expiringToday   = expiringToday;
        }

        public long getTotalItems()      { return totalItems; }
        public long getHighRiskItems()   { return highRiskItems; }
        public long getMediumRiskItems() { return mediumRiskItems; }
        public long getLowRiskItems()    { return lowRiskItems; }
        public long getExpiringToday()   { return expiringToday; }
    }
}