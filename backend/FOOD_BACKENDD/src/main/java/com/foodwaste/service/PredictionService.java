package com.foodwaste.service;

import com.foodwaste.dto.PredictionDTOs.PredictionRequest;
import com.foodwaste.dto.PredictionDTOs.PredictionResponse;
import com.foodwaste.dto.PredictionDTOs.ProductionRecordRequest;
import com.foodwaste.dto.PredictionDTOs.ProductionRecordResponse;
import com.foodwaste.entity.ProductionRecord;
import com.foodwaste.entity.User;
import com.foodwaste.repository.ProductionRecordRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PredictionService {

    private final ProductionRecordRepository productionRecordRepository;

    public PredictionService(ProductionRecordRepository productionRecordRepository) {
        this.productionRecordRepository = productionRecordRepository;
    }

    public ProductionRecordResponse addRecord(ProductionRecordRequest request, User user) {
        ProductionRecord record = new ProductionRecord();
        record.setFoodItem(request.getFoodItem());
        record.setCategory(request.getCategory());
        record.setQuantityProduced(request.getQuantityProduced());
        record.setQuantitySold(request.getQuantitySold());
        record.setQuantityWasted(request.getQuantityWasted());
        record.setRecordDate(request.getRecordDate());
        record.setNotes(request.getNotes());
        record.setUser(user);
        return toResponse(productionRecordRepository.save(record));
    }

    public List<ProductionRecordResponse> getHistory(User user) {
        return productionRecordRepository.findByUser(user).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<String> getTrackedItems(User user) {
        return productionRecordRepository.findDistinctFoodItemsByUser(user);
    }

    public PredictionResponse predict(PredictionRequest request, User user) {
        String    foodItem   = request.getFoodItem();
        LocalDate targetDate = request.getTargetDate();
        String    dayOfWeek  = targetDate.getDayOfWeek().toString();

        List<ProductionRecord> sameDay = productionRecordRepository
                .findByUserAndFoodItemAndDayOfWeek(user, foodItem, dayOfWeek);

        List<ProductionRecord> allRecords = productionRecordRepository
                .findByUserAndFoodItemOrderByRecordDateDesc(user, foodItem);

        List<ProductionRecord> records = sameDay.isEmpty() ? allRecords : sameDay;

        if (records.isEmpty()) {
            return new PredictionResponse(
                foodItem, targetDate, dayOfWeek,
                0.0, 0.0, 0.0,
                "No historical data found. Add production records first!",
                "Low", 0
            );
        }

        // ── Weighted Moving Average ──
        int    n             = records.size();
        double totalWeight   = (n * (n + 1)) / 2.0;
        double wmaProduction = 0.0;
        double wmaSales      = 0.0;

        for (int i = 0; i < n; i++) {
            double weight          = (n - i);
            ProductionRecord r     = records.get(i);
            wmaProduction         += weight * r.getQuantityProduced();
            wmaSales              += weight * r.getQuantitySold();
        }

        wmaProduction /= totalWeight;
        wmaSales      /= totalWeight;

        double combined    = (wmaSales * 0.6) + (wmaProduction * 0.4);
        double predicted   = Math.round(combined * 1.05 * 10.0) / 10.0;
        double avgSales    = Math.round(wmaSales * 10.0) / 10.0;
        double wasteReduce = Math.round((wmaProduction - wmaSales) * 10.0) / 10.0;

        String confidence;
        if (n >= 10)     confidence = "High";
        else if (n >= 5) confidence = "Medium";
        else             confidence = "Low";

        String recommendation = String.format(
            "Based on %d historical records, prepare approximately %.1f units of %s on %s. " +
            "Average sales rate is %.1f units/day. Includes 5%% buffer.",
            n, predicted, foodItem, dayOfWeek, avgSales
        );

        return new PredictionResponse(
            foodItem, targetDate, dayOfWeek,
            predicted, avgSales, wasteReduce,
            recommendation, confidence, n
        );
    }

    private ProductionRecordResponse toResponse(ProductionRecord r) {
        double efficiency = r.getQuantityProduced() > 0
            ? Math.round((r.getQuantitySold() / r.getQuantityProduced()) * 100.0 * 10.0) / 10.0
            : 0.0;
        return new ProductionRecordResponse(
            r.getId(), r.getFoodItem(), r.getCategory(),
            r.getQuantityProduced(), r.getQuantitySold(), r.getQuantityWasted(),
            r.getRecordDate(), r.getDayOfWeek(), efficiency
        );
    }
}