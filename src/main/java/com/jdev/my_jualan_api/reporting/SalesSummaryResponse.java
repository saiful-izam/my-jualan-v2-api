package com.jdev.my_jualan_api.reporting;

import java.math.BigDecimal;

public record SalesSummaryResponse(
        BigDecimal totalSalesAmount,
        int totalItemsSold,
        int totalTransactions
) {}
