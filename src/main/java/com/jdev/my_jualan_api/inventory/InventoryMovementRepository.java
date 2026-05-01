package com.jdev.my_jualan_api.inventory;

import com.jdev.my_jualan_api.products.Product;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {

    List<InventoryMovement> findByProductOrderByMovementDatetimeDesc(Product product);

    List<InventoryMovement> findByProductAndMovementDatetimeBetweenOrderByMovementDatetimeDesc(
            Product product, LocalDateTime from, LocalDateTime to);

    @Query("SELECT m FROM InventoryMovement m WHERE "
            + "(:productId IS NULL OR m.product.id = :productId) "
            + "AND (:movementType IS NULL OR m.movementType = :movementType) "
            + "AND (:dateFrom IS NULL OR m.movementDatetime >= :dateFrom) "
            + "AND (:dateTo IS NULL OR m.movementDatetime <= :dateTo) "
            + "ORDER BY m.movementDatetime DESC")
    Page<InventoryMovement> findByFilters(
            @Param("productId") Long productId,
            @Param("movementType") InventoryMovement.MovementType movementType,
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            Pageable pageable);
}
