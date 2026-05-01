package com.jdev.my_jualan_api.sales;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SaleItemRequest(
        @NotNull Long productId,
        @Positive @Min(1) int quantity
) {}
