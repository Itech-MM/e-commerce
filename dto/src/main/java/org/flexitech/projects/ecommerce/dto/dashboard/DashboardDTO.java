package org.flexitech.projects.ecommerce.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;

import lombok.Data;

@Data
public class DashboardDTO {
    private BigDecimal totalRevenue;
    private long totalOrders;
    private long totalProducts;
    private long lowStockCount;
    private List<OrderDTO> recentOrders;
    private List<ItemDTO> lowStockItems;
    private List<String> salesLabels;
    private List<BigDecimal> salesData;
    private List<String> pieLabels;
    private List<Long> pieData;
}
