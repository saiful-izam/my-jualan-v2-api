package com.jdev.my_jualan_api.sales;

import com.jdev.my_jualan_api.common.exception.BusinessException;
import com.jdev.my_jualan_api.common.exception.ResourceNotFoundException;
import com.jdev.my_jualan_api.customers.Customer;
import com.jdev.my_jualan_api.customers.CustomerRepository;
import com.jdev.my_jualan_api.inventory.InventoryMovement;
import com.jdev.my_jualan_api.inventory.InventoryMovementRepository;
import com.jdev.my_jualan_api.products.Product;
import com.jdev.my_jualan_api.products.ProductRepository;
import com.jdev.my_jualan_api.users.User;
import com.jdev.my_jualan_api.users.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public SaleService(SaleRepository saleRepository,
                       ProductRepository productRepository,
                       CustomerRepository customerRepository,
                       UserRepository userRepository,
                       InventoryMovementRepository inventoryMovementRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    public List<SaleResponse> findAll(LocalDateTime dateFrom, LocalDateTime dateTo,
                                       Long salespersonId, Long customerId) {
        return saleRepository.findByFilters(dateFrom, dateTo, salespersonId, customerId)
                .stream().map(SaleResponse::from).toList();
    }

    public SaleResponse findById(Long id) {
        return saleRepository.findById(id)
                .map(SaleResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + id));
    }

    @Transactional
    public SaleResponse create(CreateSaleRequest request) {
        // Resolve actor (current authenticated user)
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User actor = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));

        // Resolve salesperson
        User salesperson = userRepository.findById(request.salespersonId())
                .orElseThrow(() -> new ResourceNotFoundException("Salesperson not found: " + request.salespersonId()));

        // Resolve optional customer
        Customer customer = null;
        if (request.customerId() != null) {
            customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        }

        // Load all products up front (one query per distinct productId)
        List<Long> productIds = request.items().stream().map(SaleItemRequest::productId).distinct().toList();
        Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // Validate all products exist
        for (Long pid : productIds) {
            if (!productMap.containsKey(pid)) {
                throw new ResourceNotFoundException("Product not found: " + pid);
            }
        }

        // Validate sufficient stock
        for (SaleItemRequest item : request.items()) {
            Product product = productMap.get(item.productId());
            if (product.getCurrentStock() < item.quantity()) {
                throw new BusinessException("Insufficient stock for product [" + product.getName()
                        + "]. Available: " + product.getCurrentStock() + ", Requested: " + item.quantity());
            }
        }

        // Build sale
        Sale sale = new Sale();
        sale.setSaleNumber(generateSaleNumber());
        sale.setSaleDatetime(request.saleDatetime());
        sale.setCustomer(customer);
        sale.setSalesperson(salesperson);
        sale.setCreatedBy(actor);

        List<SaleItem> saleItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (SaleItemRequest itemReq : request.items()) {
            Product product = productMap.get(itemReq.productId());
            BigDecimal unitPrice = product.getSellingPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity()));

            SaleItem saleItem = new SaleItem();
            saleItem.setSale(sale);
            saleItem.setProduct(product);
            saleItem.setQuantity(itemReq.quantity());
            saleItem.setUnitPrice(unitPrice);
            saleItem.setSubtotal(subtotal);
            saleItems.add(saleItem);

            total = total.add(subtotal);

            // Decrement stock
            product.setCurrentStock(product.getCurrentStock() - itemReq.quantity());
            productRepository.save(product);
        }

        sale.setTotalAmount(total);
        sale.setItems(saleItems);
        Sale savedSale = saleRepository.save(sale);

        // Create SALE_OUT inventory movements
        for (SaleItem saleItem : savedSale.getItems()) {
            InventoryMovement movement = new InventoryMovement();
            movement.setProduct(saleItem.getProduct());
            movement.setMovementType(InventoryMovement.MovementType.SALE_OUT);
            movement.setQuantity(saleItem.getQuantity());
            movement.setMovementDatetime(savedSale.getSaleDatetime());
            movement.setReferenceType("SALE");
            movement.setReferenceId(savedSale.getId());
            movement.setActorUser(actor);
            inventoryMovementRepository.save(movement);
        }

        return SaleResponse.from(savedSale);
    }

    private String generateSaleNumber() {
        String prefix = "INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long count = saleRepository.count() + 1;
        return prefix + String.format("%04d", count);
    }
}
