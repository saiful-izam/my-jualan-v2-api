package com.jdev.my_jualan_api.reporting;

public record StockStatusResponse(
        Long productId,
        String sku,
        String name,
        int currentStock,
        boolean active
) {}
