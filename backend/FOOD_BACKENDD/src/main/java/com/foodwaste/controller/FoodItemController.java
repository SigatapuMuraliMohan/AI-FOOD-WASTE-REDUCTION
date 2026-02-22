package com.foodwaste.controller;

import com.foodwaste.dto.FoodItemDTOs.FoodItemRequest;
import com.foodwaste.dto.FoodItemDTOs.FoodItemResponse;
import com.foodwaste.dto.FoodItemDTOs.InventorySummary;
import com.foodwaste.entity.User;
import com.foodwaste.service.AuthService;
import com.foodwaste.service.FoodItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class FoodItemController {

    private final FoodItemService foodItemService;
    private final AuthService     authService;

    public FoodItemController(FoodItemService foodItemService, AuthService authService) {
        this.foodItemService = foodItemService;
        this.authService     = authService;
    }

    @GetMapping
    public ResponseEntity<List<FoodItemResponse>> getAll(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.getAllItems(user));
    }

    @PostMapping
    public ResponseEntity<FoodItemResponse> add(@RequestBody FoodItemRequest request,
                                                @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.addFoodItem(request, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoodItemResponse> update(@PathVariable Long id,
                                                   @RequestBody FoodItemRequest request,
                                                   @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.updateFoodItem(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        foodItemService.deleteFoodItem(id, user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<InventorySummary> getSummary(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.getInventorySummary(user));
    }

    @GetMapping("/high-risk")
    public ResponseEntity<List<FoodItemResponse>> getHighRisk(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.getHighRiskItems(user));
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<FoodItemResponse>> getExpiring(
            @RequestParam(defaultValue = "3") int days,
            @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.getExpiringItems(user, days));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(foodItemService.getCategories(user));
    }
}