package com.jdev.my_jualan_api.reporting;

import java.math.BigDecimal;

public record SalesBySalespersonResponse(
        Long salespersonId,
        String salespersonName,
        int totalSales,
        BigDecimal totalRevenue
) {}
