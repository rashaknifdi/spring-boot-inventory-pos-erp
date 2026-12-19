package com.sullam.erp.controller;

import com.sullam.erp.dto.DashboardSummaryResponse;
import com.sullam.erp.dto.ProductResponse;
import com.sullam.erp.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @org.springframework.web.bind.annotation.CrossOrigin
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/alerts")
    @org.springframework.web.bind.annotation.CrossOrigin
    public List<ProductResponse> getLowStockAlerts() {
        return dashboardService.getLowStockAlerts();
    }
}
