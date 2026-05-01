package com.jdev.my_jualan_api.products;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public record UpdateProductRequest(
        String name,
        String description,
        @DecimalMin("0.01") BigDecimal sellingPrice,
        Boolean active
) {}
