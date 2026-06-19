package org.flexitech.projects.ecommerce.admin.controllers.dashboard;

import org.flexitech.projects.ecommerce.dto.dashboard.DashboardDTO;
import org.flexitech.projects.ecommerce.services.dashboard.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardRestController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardDTO> getDashboardSummary() {
        DashboardDTO dto = new DashboardDTO();
        dto.setTotalRevenue(dashboardService.getTotalRevenue());
        dto.setTotalOrders(dashboardService.getTotalOrdersCount());
        dto.setTotalProducts(dashboardService.getTotalProductsCount());
        dto.setLowStockCount(dashboardService.getLowStockCount());
        dto.setRecentOrders(dashboardService.getRecentOrders());
        dto.setLowStockItems(dashboardService.getLowStockItems());
        dto.setSalesLabels(dashboardService.getSalesAnalyticsLabels());
        dto.setSalesData(dashboardService.getSalesAnalyticsData());
        dto.setPieLabels(dashboardService.getProductTypePieLabels());
        dto.setPieData(dashboardService.getProductTypePieData());
        return ResponseEntity.ok(dto);
    }
}