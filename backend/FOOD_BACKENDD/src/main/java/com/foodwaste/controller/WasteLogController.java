package com.foodwaste.controller;

import com.foodwaste.entity.User;
import com.foodwaste.entity.WasteLog;
import com.foodwaste.service.AuthService;
import com.foodwaste.service.WasteLogService;
import com.foodwaste.service.WasteLogService.WasteDashboard;
import com.foodwaste.service.WasteLogService.WasteLogRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waste")
public class WasteLogController {

    private final WasteLogService wasteLogService;
    private final AuthService     authService;

    public WasteLogController(WasteLogService wasteLogService, AuthService authService) {
        this.wasteLogService = wasteLogService;
        this.authService     = authService;
    }

    @PostMapping
    public ResponseEntity<WasteLog> addLog(@RequestBody WasteLogRequest request,
                                           @AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(wasteLogService.addWasteLog(request, user));
    }

    @GetMapping
    public ResponseEntity<List<WasteLog>> getAllLogs(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(wasteLogService.getAllLogs(user));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<WasteDashboard> getDashboard(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(wasteLogService.getDashboard(user));
    }
}