package com.jdev.my_jualan_api.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryMovementResponse(
        Long id,
        Long productId,
        String productName,
        String movementType,
        int quantity,
        LocalDateTime movementDatetime,
        String referenceType,
        Long referenceId,
        Long actorUserId,
        String actorUserName,
        BigDecimal unitCost,
        String note,
        LocalDateTime createdAt
) {
    public static InventoryMovementResponse from(InventoryMovement m) {
        return new InventoryMovementResponse(
                m.getId(),
                m.getProduct().getId(),
                m.getProduct().getName(),
                m.getMovementType().name(),
                m.getQuantity(),
                m.getMovementDatetime(),
                m.getReferenceType(),
                m.getReferenceId(),
                m.getActorUser() != null ? m.getActorUser().getId() : null,
                m.getActorUser() != null ? m.getActorUser().getDisplayName() : null,
                m.getUnitCost(),
                m.getNote(),
                m.getCreatedAt()
        );
    }
}
