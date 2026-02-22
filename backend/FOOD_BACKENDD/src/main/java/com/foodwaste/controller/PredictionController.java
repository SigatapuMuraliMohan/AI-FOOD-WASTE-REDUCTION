package com.foodwaste.controller;

import com.foodwaste.dto.PredictionDTOs.PredictionRequest;
import com.foodwaste.dto.PredictionDTOs.PredictionResponse;
import com.foodwaste.dto.PredictionDTOs.ProductionRecordRequest;
import com.foodwaste.dto.PredictionDTOs.ProductionRecordResponse;
import com.foodwaste.entity.User;
import com.foodwaste.service.AuthService;
import com.foodwaste.service.PredictionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions")
public class PredictionController {

    private final PredictionService predictionService;
    private final AuthService       authService;

    public PredictionController(PredictionService predictionService, AuthService authService) {
        this.predictionService = predictionService;
        this.authService       = authService;
    }

    @PostMapping("/records")
    public ResponseEntity<ProductionRecordResponse> addRecord(@RequestBody ProductionRecordRequest request,
                                                              @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(predictionService.addRecord(request, user));
    }

    @GetMapping("/records")
    public ResponseEntity<List<ProductionRecordResponse>> getHistory(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(predictionService.getHistory(user));
    }

    @PostMapping("/predict")
    public ResponseEntity<PredictionResponse> predict(@RequestBody PredictionRequest request,
                                                      @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(predictionService.predict(request, user));
    }

    @GetMapping("/food-items")
    public ResponseEntity<List<String>> getTrackedItems(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(predictionService.getTrackedItems(user));
    }
}