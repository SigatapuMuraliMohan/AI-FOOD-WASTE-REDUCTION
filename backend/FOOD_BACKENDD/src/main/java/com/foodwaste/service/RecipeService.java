package com.foodwaste.service;

import com.foodwaste.entity.FoodItem;
import com.foodwaste.entity.User;
import com.foodwaste.repository.FoodItemRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    private final FoodItemRepository foodItemRepository;

    public RecipeService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    private static final Map<String, List<String>> RECIPE_MAP = new LinkedHashMap<>();
    private static final Map<String, int[]>        RECIPE_META = new HashMap<>();
    private static final Map<String, String[]>     RECIPE_INFO = new HashMap<>();

    static {
        RECIPE_MAP.put("Tomato Pasta",         Arrays.asList("tomato","pasta","garlic","onion","cheese"));
        RECIPE_MAP.put("Vegetable Stir Fry",   Arrays.asList("carrot","broccoli","bell pepper","onion","garlic"));
        RECIPE_MAP.put("Chicken Soup",         Arrays.asList("chicken","carrot","onion","garlic","potato"));
        RECIPE_MAP.put("Egg Fried Rice",       Arrays.asList("egg","rice","onion","garlic","oil"));
        RECIPE_MAP.put("Vegetable Curry",      Arrays.asList("potato","tomato","onion","spinach","garlic"));
        RECIPE_MAP.put("Mushroom Risotto",     Arrays.asList("mushroom","rice","onion","garlic","cheese"));
        RECIPE_MAP.put("Omelette",             Arrays.asList("egg","tomato","onion","cheese","butter"));
        RECIPE_MAP.put("Banana Smoothie",      Arrays.asList("banana","milk","yogurt","honey"));
        RECIPE_MAP.put("French Toast",         Arrays.asList("bread","egg","milk","butter","sugar"));
        RECIPE_MAP.put("Grilled Chicken",      Arrays.asList("chicken","garlic","lemon","oil","pepper"));
        RECIPE_MAP.put("Stuffed Bell Peppers", Arrays.asList("bell pepper","rice","tomato","onion","cheese"));
        RECIPE_MAP.put("Minestrone Soup",      Arrays.asList("tomato","carrot","onion","pasta","beans"));

        RECIPE_META.put("Tomato Pasta",         new int[]{25, 4});
        RECIPE_META.put("Vegetable Stir Fry",   new int[]{15, 3});
        RECIPE_META.put("Chicken Soup",         new int[]{45, 6});
        RECIPE_META.put("Egg Fried Rice",       new int[]{20, 2});
        RECIPE_META.put("Vegetable Curry",      new int[]{35, 4});
        RECIPE_META.put("Mushroom Risotto",     new int[]{40, 4});
        RECIPE_META.put("Omelette",             new int[]{10, 1});
        RECIPE_META.put("Banana Smoothie",      new int[]{5,  2});
        RECIPE_META.put("French Toast",         new int[]{15, 2});
        RECIPE_META.put("Grilled Chicken",      new int[]{30, 4});
        RECIPE_META.put("Stuffed Bell Peppers", new int[]{40, 4});
        RECIPE_META.put("Minestrone Soup",      new int[]{35, 6});

        RECIPE_INFO.put("Tomato Pasta",         new String[]{"Easy",   "Cook pasta al dente, sauté garlic and onion, add tomatoes, simmer 15 min."});
        RECIPE_INFO.put("Vegetable Stir Fry",   new String[]{"Easy",   "Heat oil on high, stir fry all vegetables 5-7 min. Season with soy sauce."});
        RECIPE_INFO.put("Chicken Soup",         new String[]{"Medium", "Boil chicken with vegetables until tender. Season and serve hot."});
        RECIPE_INFO.put("Egg Fried Rice",       new String[]{"Easy",   "Scramble eggs, add cold rice, mix with vegetables and soy sauce."});
        RECIPE_INFO.put("Vegetable Curry",      new String[]{"Medium", "Sauté spices, add vegetables, tomatoes and simmer 20 min."});
        RECIPE_INFO.put("Mushroom Risotto",     new String[]{"Hard",   "Toast rice, gradually add warm stock, stir continuously. Fold in mushrooms."});
        RECIPE_INFO.put("Omelette",             new String[]{"Easy",   "Whisk eggs, pour in buttered pan, add fillings, fold and serve."});
        RECIPE_INFO.put("Banana Smoothie",      new String[]{"Easy",   "Blend all ingredients until smooth. Serve chilled."});
        RECIPE_INFO.put("French Toast",         new String[]{"Easy",   "Dip bread in egg-milk mix, fry until golden both sides."});
        RECIPE_INFO.put("Grilled Chicken",      new String[]{"Medium", "Marinate chicken with garlic, lemon, oil. Grill 6-7 min each side."});
        RECIPE_INFO.put("Stuffed Bell Peppers", new String[]{"Medium", "Halve peppers, stuff with cooked rice mix, bake 25 min at 180°C."});
        RECIPE_INFO.put("Minestrone Soup",      new String[]{"Medium", "Sauté vegetables, add tomatoes, stock and pasta. Simmer 20 min."});
    }

    public List<RecipeSuggestion> getSuggestedRecipes(User user) {
        List<FoodItem> allItems = foodItemRepository.findByUser(user);

        Set<String> available = allItems.stream()
                .map(i -> i.getName().toLowerCase())
                .collect(Collectors.toSet());

        Set<String> urgent = allItems.stream()
                .filter(i -> i.getRiskLevel() == FoodItem.RiskLevel.HIGH
                          || i.getRiskLevel() == FoodItem.RiskLevel.MEDIUM)
                .map(i -> i.getName().toLowerCase())
                .collect(Collectors.toSet());

        List<RecipeSuggestion> results = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : RECIPE_MAP.entrySet()) {
            String       recipeName  = entry.getKey();
            List<String> ingredients = entry.getValue();

            long matched = ingredients.stream()
                    .filter(ing -> available.stream()
                        .anyMatch(av -> av.contains(ing) || ing.contains(av)))
                    .count();

            long urgentMatched = ingredients.stream()
                    .filter(ing -> urgent.stream()
                        .anyMatch(ur -> ur.contains(ing) || ing.contains(ur)))
                    .count();

            if (matched < 2) continue;

            int      matchScore = (int)((matched * 100) / ingredients.size());
            int[]    meta       = RECIPE_META.getOrDefault(recipeName, new int[]{30, 4});
            String[] info       = RECIPE_INFO.getOrDefault(recipeName, new String[]{"Medium", "Cook as per recipe."});

            RecipeSuggestion s = new RecipeSuggestion();
            s.setName(recipeName);
            s.setMatchScore(matchScore);
            s.setUrgentIngredientMatches((int) urgentMatched);
            s.setCookingTime(meta[0]);
            s.setServings(meta[1]);
            s.setDifficulty(info[0]);
            s.setInstructions(info[1]);
            s.setRequiredIngredients(ingredients);
            s.setAvailableCount((int) matched);
            s.setTotalIngredients(ingredients.size());
            s.setUsesExpiringItems(urgentMatched > 0);
            results.add(s);
        }

        results.sort((a, b) -> {
            if (b.getUrgentIngredientMatches() != a.getUrgentIngredientMatches())
                return b.getUrgentIngredientMatches() - a.getUrgentIngredientMatches();
            return b.getMatchScore() - a.getMatchScore();
        });

        return results.stream().limit(8).collect(Collectors.toList());
    }

    // ── RecipeSuggestion DTO ──
    public static class RecipeSuggestion {
        private String       name;
        private int          matchScore;
        private int          urgentIngredientMatches;
        private int          cookingTime;
        private String       difficulty;
        private int          servings;
        private String       instructions;
        private List<String> requiredIngredients;
        private int          availableCount;
        private int          totalIngredients;
        private boolean      usesExpiringItems;

        public String       getName()                   { return name; }
        public int          getMatchScore()             { return matchScore; }
        public int          getUrgentIngredientMatches(){ return urgentIngredientMatches; }
        public int          getCookingTime()            { return cookingTime; }
        public String       getDifficulty()             { return difficulty; }
        public int          getServings()               { return servings; }
        public String       getInstructions()           { return instructions; }
        public List<String> getRequiredIngredients()    { return requiredIngredients; }
        public int          getAvailableCount()         { return availableCount; }
        public int          getTotalIngredients()       { return totalIngredients; }
        public boolean      isUsesExpiringItems()       { return usesExpiringItems; }

        public void setName(String v)                      { this.name = v; }
        public void setMatchScore(int v)                   { this.matchScore = v; }
        public void setUrgentIngredientMatches(int v)      { this.urgentIngredientMatches = v; }
        public void setCookingTime(int v)                  { this.cookingTime = v; }
        public void setDifficulty(String v)                { this.difficulty = v; }
        public void setServings(int v)                     { this.servings = v; }
        public void setInstructions(String v)              { this.instructions = v; }
        public void setRequiredIngredients(List<String> v) { this.requiredIngredients = v; }
        public void setAvailableCount(int v)               { this.availableCount = v; }
        public void setTotalIngredients(int v)             { this.totalIngredients = v; }
        public void setUsesExpiringItems(boolean v)        { this.usesExpiringItems = v; }
    }
}