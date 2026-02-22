package com.foodwaste.repository;

import com.foodwaste.entity.FoodItem;
import com.foodwaste.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    List<FoodItem> findByUser(User user);

    List<FoodItem> findByUserAndRiskLevel(User user, FoodItem.RiskLevel riskLevel);

    @Query("SELECT f FROM FoodItem f WHERE f.user = :user AND f.expiryDate <= :date")
    List<FoodItem> findExpiringBefore(@Param("user") User user, @Param("date") LocalDate date);

    @Query("SELECT DISTINCT f.category FROM FoodItem f WHERE f.user = :user")
    List<String> findDistinctCategoriesByUser(@Param("user") User user);

    long countByUserAndRiskLevel(User user, FoodItem.RiskLevel riskLevel);
}