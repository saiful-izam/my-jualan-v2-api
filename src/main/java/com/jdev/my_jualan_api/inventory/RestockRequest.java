package com.jdev.my_jualan_api.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RestockRequest(
        @NotNull Long productId,
        @Positive @Min(1) int quantity,
        @NotNull LocalDateTime movementDateTime,
        BigDecimal unitCost,
        String note
) {}
