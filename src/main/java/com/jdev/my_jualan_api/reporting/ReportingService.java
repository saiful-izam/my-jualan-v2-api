package com.jdev.my_jualan_api.reporting;

import com.jdev.my_jualan_api.products.Product;
import com.jdev.my_jualan_api.products.ProductRepository;
import com.jdev.my_jualan_api.sales.Sale;
import com.jdev.my_jualan_api.sales.SaleItem;
import com.jdev.my_jualan_api.sales.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    public ReportingService(SaleRepository saleRepository, ProductRepository productRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
    }

    public SalesSummaryResponse getSalesSummary(LocalDateTime dateFrom, LocalDateTime dateTo) {
        List<Sale> sales = saleRepository.findByDateRange(dateFrom, dateTo);
        BigDecimal total = sales.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalItemsSold = sales.stream()
                .flatMap(s -> s.getItems().stream())
                .mapToInt(SaleItem::getQuantity).sum();
        return new SalesSummaryResponse(total, totalItemsSold, sales.size());
    }

    public List<SalesByProductResponse> getSalesByProduct(LocalDateTime dateFrom, LocalDateTime dateTo, Long productId) {
        List<Sale> sales = productId != null
                ? saleRepository.findByProductAndDateRange(productId, dateFrom, dateTo)
                : saleRepository.findByDateRange(dateFrom, dateTo);
        Map<Long, SalesByProductResponse> map = new LinkedHashMap<>();
        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                if (productId != null && !item.getProduct().getId().equals(productId)) continue;
                Long pid = item.getProduct().getId();
                map.merge(pid,
                        new SalesByProductResponse(pid, item.getProduct().getName(),
                                item.getQuantity(), item.getSubtotal()),
                        (existing, incoming) -> new SalesByProductResponse(
                                existing.productId(), existing.productName(),
                                existing.totalQuantity() + incoming.totalQuantity(),
                                existing.totalRevenue().add(incoming.totalRevenue())
                        ));
            }
        }
        return new ArrayList<>(map.values());
    }

    public List<SalesBySalespersonResponse> getSalesBySalesperson(LocalDateTime dateFrom, LocalDateTime dateTo, Long salespersonId) {
        List<Sale> sales = saleRepository.findByDateRange(dateFrom, dateTo);
        Map<Long, SalesBySalespersonResponse> map = new LinkedHashMap<>();
        for (Sale sale : sales) {
            if (salespersonId != null && !sale.getSalesperson().getId().equals(salespersonId)) continue;
            Long uid = sale.getSalesperson().getId();
            map.merge(uid,
                    new SalesBySalespersonResponse(uid, sale.getSalesperson().getDisplayName(),
                            1, sale.getTotalAmount()),
                    (existing, incoming) -> new SalesBySalespersonResponse(
                            existing.salespersonId(), existing.salespersonName(),
                            existing.totalSales() + incoming.totalSales(),
                            existing.totalRevenue().add(incoming.totalRevenue())
                    ));
        }
        return new ArrayList<>(map.values());
    }

    public List<StockStatusResponse> getStockStatus(Long productId, String search) {
        return productRepository.findAll().stream()
                .filter(p -> productId == null || p.getId().equals(productId))
                .filter(p -> search == null || search.isBlank()
                        || p.getName().toLowerCase().contains(search.toLowerCase())
                        || p.getSku().toLowerCase().contains(search.toLowerCase()))
                .map(p -> new StockStatusResponse(p.getId(), p.getSku(), p.getName(), p.getCurrentStock(), p.isActive()))
                .collect(Collectors.toList());
    }
}
