package com.jdev.my_jualan_api.customers;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String phone,
        String email,
        String address,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getPhone(), c.getEmail(),
                c.getAddress(), c.getNotes(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
