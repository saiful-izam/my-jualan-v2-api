package com.jdev.my_jualan_api.inventory;

import com.jdev.my_jualan_api.common.exception.ResourceNotFoundException;
import com.jdev.my_jualan_api.products.Product;
import com.jdev.my_jualan_api.products.ProductRepository;
import com.jdev.my_jualan_api.users.User;
import com.jdev.my_jualan_api.users.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventoryService {

    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public InventoryService(InventoryMovementRepository inventoryMovementRepository,
                            ProductRepository productRepository,
                            UserRepository userRepository) {
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public Page<InventoryMovementResponse> findAll(Long productId,
                                                    String movementType,
                                                    LocalDateTime dateFrom,
                                                    LocalDateTime dateTo,
                                                    int page,
                                                    int size) {
        InventoryMovement.MovementType type = null;
        if (movementType != null && !movementType.isBlank()) {
            type = InventoryMovement.MovementType.valueOf(movementType.toUpperCase());
        }
        Pageable pageable = PageRequest.of(page, size);
        return inventoryMovementRepository.findByFilters(productId, type, dateFrom, dateTo, pageable)
                .map(InventoryMovementResponse::from);
    }

    public List<InventoryMovementResponse> findByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        return inventoryMovementRepository.findByProductOrderByMovementDatetimeDesc(product)
                .stream().map(InventoryMovementResponse::from).toList();
    }

    @Transactional
    public InventoryMovementResponse restock(RestockRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId()));

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User actor = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));

        InventoryMovement movement = new InventoryMovement();
        movement.setProduct(product);
        movement.setMovementType(InventoryMovement.MovementType.RESTOCK_IN);
        movement.setQuantity(request.quantity());
        movement.setMovementDatetime(request.movementDateTime());
        movement.setReferenceType("RESTOCK");
        movement.setActorUser(actor);
        movement.setUnitCost(request.unitCost());
        movement.setNote(request.note());

        InventoryMovement saved = inventoryMovementRepository.save(movement);

        // Increment product stock
        product.setCurrentStock(product.getCurrentStock() + request.quantity());
        productRepository.save(product);

        return InventoryMovementResponse.from(saved);
    }
}
