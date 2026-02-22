package com.foodwaste.service;

import com.foodwaste.dto.FoodItemDTOs.FoodItemRequest;
import com.foodwaste.dto.FoodItemDTOs.FoodItemResponse;
import com.foodwaste.dto.FoodItemDTOs.InventorySummary;
import com.foodwaste.entity.FoodItem;
import com.foodwaste.entity.User;
import com.foodwaste.repository.FoodItemRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;

    public FoodItemService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    public FoodItemResponse addFoodItem(FoodItemRequest request, User user) {
        FoodItem item = new FoodItem();
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setQuantity(request.getQuantity());
        item.setUnit(request.getUnit());
        item.setExpiryDate(request.getExpiryDate());
        item.setStorageLocation(request.getStorageLocation());
        item.setNotes(request.getNotes());
        item.setRiskLevel(FoodItem.RiskLevel.LOW);
        item.setUser(user);
        return FoodItemResponse.from(foodItemRepository.save(item));
    }

    public List<FoodItemResponse> getAllItems(User user) {
        return foodItemRepository.findByUser(user).stream()
                .map(FoodItemResponse::from)
                .collect(Collectors.toList());
    }

    public List<FoodItemResponse> getHighRiskItems(User user) {
        return foodItemRepository.findByUserAndRiskLevel(user, FoodItem.RiskLevel.HIGH).stream()
                .map(FoodItemResponse::from)
                .collect(Collectors.toList());
    }

    public List<FoodItemResponse> getExpiringItems(User user, int days) {
        LocalDate futureDate = LocalDate.now().plusDays(days);
        return foodItemRepository.findExpiringBefore(user, futureDate).stream()
                .map(FoodItemResponse::from)
                .collect(Collectors.toList());
    }

    public FoodItemResponse updateFoodItem(Long id, FoodItemRequest request, User user) {
        FoodItem item = foodItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food item not found"));
        if (!item.getUser().getId().equals(user.getId()))
            throw new RuntimeException("Unauthorized");
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setQuantity(request.getQuantity());
        item.setUnit(request.getUnit());
        item.setExpiryDate(request.getExpiryDate());
        item.setStorageLocation(request.getStorageLocation());
        item.setNotes(request.getNotes());
        return FoodItemResponse.from(foodItemRepository.save(item));
    }

    public void deleteFoodItem(Long id, User user) {
        FoodItem item = foodItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food item not found"));
        if (!item.getUser().getId().equals(user.getId()))
            throw new RuntimeException("Unauthorized");
        foodItemRepository.delete(item);
    }

    public InventorySummary getInventorySummary(User user) {
        List<FoodItem> items = foodItemRepository.findByUser(user);
        long high   = foodItemRepository.countByUserAndRiskLevel(user, FoodItem.RiskLevel.HIGH);
        long medium = foodItemRepository.countByUserAndRiskLevel(user, FoodItem.RiskLevel.MEDIUM);
        long low    = foodItemRepository.countByUserAndRiskLevel(user, FoodItem.RiskLevel.LOW);
        long today  = items.stream()
                .filter(i -> i.getExpiryDate().isEqual(LocalDate.now()))
                .count();
        return new InventorySummary((long) items.size(), high, medium, low, today);
    }

    public List<String> getCategories(User user) {
        return foodItemRepository.findDistinctCategoriesByUser(user);
    }
}