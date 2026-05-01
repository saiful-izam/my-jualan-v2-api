package com.jdev.my_jualan_api.reporting;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/sales-summary")
    public SalesSummaryResponse salesSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo) {
        return reportingService.getSalesSummary(dateFrom, dateTo);
    }

    @GetMapping("/sales-by-product")
    public List<SalesByProductResponse> salesByProduct(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @RequestParam(required = false) Long productId) {
        return reportingService.getSalesByProduct(dateFrom, dateTo, productId);
    }

    @GetMapping("/sales-by-salesperson")
    public List<SalesBySalespersonResponse> salesBySalesperson(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @RequestParam(required = false) Long salespersonId) {
        return reportingService.getSalesBySalesperson(dateFrom, dateTo, salespersonId);
    }

    @GetMapping("/stock-status")
    public List<StockStatusResponse> stockStatus(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String search) {
        return reportingService.getStockStatus(productId, search);
    }
}
