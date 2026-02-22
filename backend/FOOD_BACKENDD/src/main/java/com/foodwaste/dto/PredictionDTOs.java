package com.foodwaste.dto;

import java.time.LocalDate;

public class PredictionDTOs {

    // ── Production Record Request ──
    public static class ProductionRecordRequest {
        private String    foodItem;
        private String    category;
        private Double    quantityProduced;
        private Double    quantitySold;
        private Double    quantityWasted;
        private LocalDate recordDate;
        private String    notes;

        public String    getFoodItem()         { return foodItem; }
        public String    getCategory()         { return category; }
        public Double    getQuantityProduced()  { return quantityProduced; }
        public Double    getQuantitySold()      { return quantitySold; }
        public Double    getQuantityWasted()    { return quantityWasted; }
        public LocalDate getRecordDate()        { return recordDate; }
        public String    getNotes()             { return notes; }

        public void setFoodItem(String v)          { this.foodItem = v; }
        public void setCategory(String v)          { this.category = v; }
        public void setQuantityProduced(Double v)  { this.quantityProduced = v; }
        public void setQuantitySold(Double v)      { this.quantitySold = v; }
        public void setQuantityWasted(Double v)    { this.quantityWasted = v; }
        public void setRecordDate(LocalDate v)     { this.recordDate = v; }
        public void setNotes(String v)             { this.notes = v; }
    }

    // ── Prediction Request ──
    public static class PredictionRequest {
        private String    foodItem;
        private LocalDate targetDate;

        public String    getFoodItem()  { return foodItem; }
        public LocalDate getTargetDate(){ return targetDate; }
        public void setFoodItem(String v)      { this.foodItem = v; }
        public void setTargetDate(LocalDate v) { this.targetDate = v; }
    }

    // ── Prediction Response ──
    public static class PredictionResponse {
        private String    foodItem;
        private LocalDate targetDate;
        private String    dayOfWeek;
        private Double    predictedQuantity;
        private Double    averageSalesRate;
        private Double    wasteReductionSuggestion;
        private String    recommendation;
        private String    confidence;
        private int       dataPointsUsed;

        public PredictionResponse() {}

        public PredictionResponse(String foodItem, LocalDate targetDate, String dayOfWeek,
                                  Double predictedQuantity, Double averageSalesRate,
                                  Double wasteReductionSuggestion, String recommendation,
                                  String confidence, int dataPointsUsed) {
            this.foodItem                 = foodItem;
            this.targetDate               = targetDate;
            this.dayOfWeek                = dayOfWeek;
            this.predictedQuantity        = predictedQuantity;
            this.averageSalesRate         = averageSalesRate;
            this.wasteReductionSuggestion = wasteReductionSuggestion;
            this.recommendation           = recommendation;
            this.confidence               = confidence;
            this.dataPointsUsed           = dataPointsUsed;
        }

        public String    getFoodItem()                 { return foodItem; }
        public LocalDate getTargetDate()               { return targetDate; }
        public String    getDayOfWeek()                { return dayOfWeek; }
        public Double    getPredictedQuantity()        { return predictedQuantity; }
        public Double    getAverageSalesRate()         { return averageSalesRate; }
        public Double    getWasteReductionSuggestion() { return wasteReductionSuggestion; }
        public String    getRecommendation()           { return recommendation; }
        public String    getConfidence()               { return confidence; }
        public int       getDataPointsUsed()           { return dataPointsUsed; }
    }

    // ── Production Record Response ──
    public static class ProductionRecordResponse {
        private Long      id;
        private String    foodItem;
        private String    category;
        private Double    quantityProduced;
        private Double    quantitySold;
        private Double    quantityWasted;
        private LocalDate recordDate;
        private String    dayOfWeek;
        private Double    efficiencyRate;

        public ProductionRecordResponse() {}

        public ProductionRecordResponse(Long id, String foodItem, String category,
                                        Double quantityProduced, Double quantitySold,
                                        Double quantityWasted, LocalDate recordDate,
                                        String dayOfWeek, Double efficiencyRate) {
            this.id               = id;
            this.foodItem         = foodItem;
            this.category         = category;
            this.quantityProduced = quantityProduced;
            this.quantitySold     = quantitySold;
            this.quantityWasted   = quantityWasted;
            this.recordDate       = recordDate;
            this.dayOfWeek        = dayOfWeek;
            this.efficiencyRate   = efficiencyRate;
        }

        public Long      getId()               { return id; }
        public String    getFoodItem()         { return foodItem; }
        public String    getCategory()         { return category; }
        public Double    getQuantityProduced()  { return quantityProduced; }
        public Double    getQuantitySold()      { return quantitySold; }
        public Double    getQuantityWasted()    { return quantityWasted; }
        public LocalDate getRecordDate()        { return recordDate; }
        public String    getDayOfWeek()         { return dayOfWeek; }
        public Double    getEfficiencyRate()    { return efficiencyRate; }
    }
}