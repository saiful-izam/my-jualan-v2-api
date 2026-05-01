package com.jdev.my_jualan_api.products;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal sellingPrice,
        int currentStock,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(),
                p.getSellingPrice(), p.getCurrentStock(), p.isActive(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
