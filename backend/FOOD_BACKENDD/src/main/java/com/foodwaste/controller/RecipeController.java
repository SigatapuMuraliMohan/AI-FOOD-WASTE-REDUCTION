package com.foodwaste.controller;

import com.foodwaste.entity.User;
import com.foodwaste.service.AuthService;
import com.foodwaste.service.RecipeService;
import com.foodwaste.service.RecipeService.RecipeSuggestion;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;
    private final AuthService   authService;

    public RecipeController(RecipeService recipeService, AuthService authService) {
        this.recipeService = recipeService;
        this.authService   = authService;
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<RecipeSuggestion>> getSuggestions(@AuthenticationPrincipal UserDetails ud) {
        User user = authService.getCurrentUser(ud.getUsername());
        return ResponseEntity.ok(recipeService.getSuggestedRecipes(user));
    }
}