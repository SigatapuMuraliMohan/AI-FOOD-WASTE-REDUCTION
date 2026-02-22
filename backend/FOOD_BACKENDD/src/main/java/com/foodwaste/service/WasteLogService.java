package com.foodwaste.service;

import com.foodwaste.entity.User;
import com.foodwaste.entity.WasteLog;
import com.foodwaste.repository.WasteLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WasteLogService {

    private final WasteLogRepository wasteLogRepository;

    public WasteLogService(WasteLogRepository wasteLogRepository) {
        this.wasteLogRepository = wasteLogRepository;
    }

    public WasteLog addWasteLog(WasteLogRequest request, User user) {
        WasteLog log = new WasteLog();
        log.setFoodName(request.getFoodName());
        log.setCategory(request.getCategory());
        log.setQuantityWasted(request.getQuantityWasted());
        log.setUnit(request.getUnit());
        log.setReason(request.getReason());
        log.setEstimatedCostLoss(request.getEstimatedCostLoss());
        log.setWasteDate(request.getWasteDate() != null ? request.getWasteDate() : LocalDate.now());
        log.setUser(user);
        return wasteLogRepository.save(log);
    }

    public List<WasteLog> getAllLogs(User user) {
        return wasteLogRepository.findByUserOrderByWasteDateDesc(user);
    }

    public WasteDashboard getDashboard(User user) {
        List<WasteLog> logs = wasteLogRepository.findByUser(user);

        double totalQty  = logs.stream().mapToDouble(WasteLog::getQuantityWasted).sum();
        double totalCost = logs.stream()
                .filter(l -> l.getEstimatedCostLoss() != null)
                .mapToDouble(WasteLog::getEstimatedCostLoss).sum();

        Map<String, Double> byCategory = logs.stream()
                .collect(Collectors.groupingBy(WasteLog::getCategory,
                         Collectors.summingDouble(WasteLog::getQuantityWasted)));

        Map<String, Double> byReason = logs.stream()
                .collect(Collectors.groupingBy(WasteLog::getReason,
                         Collectors.summingDouble(WasteLog::getQuantityWasted)));

        String mostWasted = logs.stream()
                .collect(Collectors.groupingBy(WasteLog::getFoodName,
                         Collectors.summingDouble(WasteLog::getQuantityWasted)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("—");

        List<DayTrend> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            double qty = logs.stream()
                    .filter(l -> l.getWasteDate().isEqual(date))
                    .mapToDouble(WasteLog::getQuantityWasted).sum();
            trend.add(new DayTrend(date.toString(), qty));
        }

        WasteDashboard dash = new WasteDashboard();
        dash.setTotalQuantityWasted(Math.round(totalQty  * 10.0) / 10.0);
        dash.setTotalCostLoss      (Math.round(totalCost * 10.0) / 10.0);
        dash.setTotalLogs(logs.size());
        dash.setMostWastedItem(mostWasted);
        dash.setWasteByCategory(byCategory);
        dash.setWasteByReason(byReason);
        dash.setLast7DaysTrend(trend);
        return dash;
    }

    // ── Inner Request DTO ──
    public static class WasteLogRequest {
        private String    foodName;
        private String    category;
        private Double    quantityWasted;
        private String    unit;
        private String    reason;
        private Double    estimatedCostLoss;
        private LocalDate wasteDate;

        public String    getFoodName()          { return foodName; }
        public String    getCategory()          { return category; }
        public Double    getQuantityWasted()    { return quantityWasted; }
        public String    getUnit()              { return unit; }
        public String    getReason()            { return reason; }
        public Double    getEstimatedCostLoss() { return estimatedCostLoss; }
        public LocalDate getWasteDate()         { return wasteDate; }

        public void setFoodName(String v)           { this.foodName = v; }
        public void setCategory(String v)           { this.category = v; }
        public void setQuantityWasted(Double v)     { this.quantityWasted = v; }
        public void setUnit(String v)               { this.unit = v; }
        public void setReason(String v)             { this.reason = v; }
        public void setEstimatedCostLoss(Double v)  { this.estimatedCostLoss = v; }
        public void setWasteDate(LocalDate v)       { this.wasteDate = v; }
    }

    // ── Dashboard DTO ──
    public static class WasteDashboard {
        private double              totalQuantityWasted;
        private double              totalCostLoss;
        private int                 totalLogs;
        private String              mostWastedItem;
        private Map<String, Double> wasteByCategory;
        private Map<String, Double> wasteByReason;
        private List<DayTrend>      last7DaysTrend;

        public double              getTotalQuantityWasted() { return totalQuantityWasted; }
        public double              getTotalCostLoss()       { return totalCostLoss; }
        public int                 getTotalLogs()           { return totalLogs; }
        public String              getMostWastedItem()      { return mostWastedItem; }
        public Map<String, Double> getWasteByCategory()    { return wasteByCategory; }
        public Map<String, Double> getWasteByReason()      { return wasteByReason; }
        public List<DayTrend>      getLast7DaysTrend()     { return last7DaysTrend; }

        public void setTotalQuantityWasted(double v)              { this.totalQuantityWasted = v; }
        public void setTotalCostLoss(double v)                    { this.totalCostLoss = v; }
        public void setTotalLogs(int v)                           { this.totalLogs = v; }
        public void setMostWastedItem(String v)                   { this.mostWastedItem = v; }
        public void setWasteByCategory(Map<String, Double> v)     { this.wasteByCategory = v; }
        public void setWasteByReason(Map<String, Double> v)       { this.wasteByReason = v; }
        public void setLast7DaysTrend(List<DayTrend> v)          { this.last7DaysTrend = v; }
    }

    // ── DayTrend DTO ──
    public static class DayTrend {
        private String date;
        private double quantity;

        public DayTrend() {}
        public DayTrend(String date, double quantity) {
            this.date     = date;
            this.quantity = quantity;
        }

        public String getDate()     { return date; }
        public double getQuantity() { return quantity; }
        public void setDate(String v)     { this.date = v; }
        public void setQuantity(double v) { this.quantity = v; }
    }
}