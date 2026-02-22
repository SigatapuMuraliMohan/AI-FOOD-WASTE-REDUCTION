package com.foodwaste.repository;

import com.foodwaste.entity.ProductionRecord;
import com.foodwaste.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductionRecordRepository extends JpaRepository<ProductionRecord, Long> {

    List<ProductionRecord> findByUser(User user);

    List<ProductionRecord> findByUserAndFoodItemOrderByRecordDateDesc(User user, String foodItem);

    @Query("SELECT DISTINCT p.foodItem FROM ProductionRecord p WHERE p.user = :user")
    List<String> findDistinctFoodItemsByUser(@Param("user") User user);

    @Query("SELECT p FROM ProductionRecord p WHERE p.user = :user AND p.foodItem = :foodItem AND p.dayOfWeek = :day ORDER BY p.recordDate DESC")
    List<ProductionRecord> findByUserAndFoodItemAndDayOfWeek(
        @Param("user") User user,
        @Param("foodItem") String foodItem,
        @Param("day") String day
    );
}