package com.jdev.my_jualan_api.sales;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        String saleNumber,
        LocalDateTime saleDatetime,
        Long customerId,
        String customerName,
        Long salespersonId,
        String salespersonName,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        List<SaleItemResponse> items
) {
    public record SaleItemResponse(
            Long id,
            Long productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}

    public static SaleResponse from(Sale s) {
        List<SaleItemResponse> itemResponses = s.getItems().stream().map(i ->
                new SaleItemResponse(
                        i.getId(),
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getSubtotal()
                )
        ).toList();
        return new SaleResponse(
                s.getId(),
                s.getSaleNumber(),
                s.getSaleDatetime(),
                s.getCustomer() != null ? s.getCustomer().getId() : null,
                s.getCustomer() != null ? s.getCustomer().getName() : null,
                s.getSalesperson().getId(),
                s.getSalesperson().getDisplayName(),
                s.getTotalAmount(),
                s.getCreatedAt(),
                itemResponses
        );
    }
}
