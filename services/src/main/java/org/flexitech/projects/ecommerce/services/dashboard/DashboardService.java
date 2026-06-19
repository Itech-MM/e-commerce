package org.flexitech.projects.ecommerce.services.dashboard;

import java.math.BigDecimal;
import java.util.List;

import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;

public interface DashboardService {
	BigDecimal getTotalRevenue();
    long getTotalOrdersCount();
    long getTotalProductsCount();
    long getLowStockCount();
    List<OrderDTO> getRecentOrders();
    List<ItemDTO> getLowStockItems();
    List<String> getSalesAnalyticsLabels();
    List<BigDecimal> getSalesAnalyticsData();
    List<String> getProductTypePieLabels();
    List<Long> getProductTypePieData();
}
