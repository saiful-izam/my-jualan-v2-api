package com.jdev.my_jualan_api.sales;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record CreateSaleRequest(
        Long customerId,
        @NotNull Long salespersonId,
        @NotNull LocalDateTime saleDatetime,
        @NotEmpty @Valid List<SaleItemRequest> items
) {}
