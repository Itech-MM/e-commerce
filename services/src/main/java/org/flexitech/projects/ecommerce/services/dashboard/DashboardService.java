package org.flexitech.projects.ecommerce.services.dashboard;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;

public interface DashboardService {
	BigDecimal getTotalRevenue(Date startDate, Date endDate);
    long getTotalOrdersCount(Date startDate, Date endDate);
    long getTotalProductsCount();
    long getLowStockCount();
    List<OrderDTO> getRecentOrders();
    List<ItemDTO> getLowStockItems();
    List<String> getSalesAnalyticsLabels(Date startDate, Date endDate);
    List<BigDecimal> getSalesAnalyticsData(Date startDate, Date endDate);
    List<String> getProductTypePieLabels(Date startDate, Date endDate);
    List<Long> getProductTypePieData(Date startDate, Date endDate);
}
