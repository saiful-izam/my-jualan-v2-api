package com.jdev.my_jualan_api.customers;

import jakarta.validation.constraints.NotBlank;

public record CreateCustomerRequest(
        @NotBlank String name,
        String phone,
        String email,
        String address,
        String notes
) {}
