package com.jdev.my_jualan_api.reporting;

import java.math.BigDecimal;

public record SalesByProductResponse(
        Long productId,
        String productName,
        int totalQuantity,
        BigDecimal totalRevenue
) {}
