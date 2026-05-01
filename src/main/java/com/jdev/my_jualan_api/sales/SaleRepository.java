package com.jdev.my_jualan_api.sales;

import com.jdev.my_jualan_api.users.User;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    boolean existsBySaleNumber(String saleNumber);

    List<Sale> findBySalesperson(User salesperson);

    @Query("SELECT s FROM Sale s WHERE s.saleDatetime BETWEEN :from AND :to")
    List<Sale> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT DISTINCT s FROM Sale s JOIN s.items i WHERE i.product.id = :productId AND s.saleDatetime BETWEEN :from AND :to")
    List<Sale> findByProductAndDateRange(
            @Param("productId") Long productId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    @Query("SELECT s FROM Sale s WHERE "
            + "(:dateFrom IS NULL OR s.saleDatetime >= :dateFrom) "
            + "AND (:dateTo IS NULL OR s.saleDatetime <= :dateTo) "
            + "AND (:salespersonId IS NULL OR s.salesperson.id = :salespersonId) "
            + "AND (:customerId IS NULL OR s.customer.id = :customerId) "
            + "ORDER BY s.saleDatetime DESC")
    List<Sale> findByFilters(
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            @Param("salespersonId") Long salespersonId,
            @Param("customerId") Long customerId);
}
