package com.foodwaste.repository;

import com.foodwaste.entity.User;
import com.foodwaste.entity.WasteLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WasteLogRepository extends JpaRepository<WasteLog, Long> {

    List<WasteLog> findByUserOrderByWasteDateDesc(User user);

    List<WasteLog> findByUser(User user);

    @Query("SELECT w.category, SUM(w.quantityWasted) FROM WasteLog w WHERE w.user = :user GROUP BY w.category")
    List<Object[]> findWasteByCategory(@Param("user") User user);

    @Query("SELECT SUM(w.estimatedCostLoss) FROM WasteLog w WHERE w.user = :user")
    Double getTotalCostLoss(@Param("user") User user);
}