package org.flexitech.projects.ecommerce.services.dashboard;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.OrderStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentStatus;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.order.OrderRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;

    private static final int LOW_STOCK_THRESHOLD = CommonConstants.ROW_PER_PAGE;
    private static final int PAID_STATUS = PaymentStatus.PAID.getCode(); 

    @Override
    public BigDecimal getTotalRevenue(Date startDate, Date endDate) {
        BigDecimal total = orderRepository.calculateTotalRevenue(PAID_STATUS, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    public long getTotalOrdersCount(Date startDate, Date endDate) {
        return orderRepository.countByOrderStatusAndOrderDateBetween(
                OrderStatus.FINISHED.getCode(), startDate, endDate);
    }

    @Override
    public long getTotalProductsCount() {
        return productRepository.countByStatus(ActiveStatus.ACTIVE.getCode());
    }

    @Override
    public long getLowStockCount() {
        return itemRepository.countByQuantityLessThanEqual(LOW_STOCK_THRESHOLD);
    }

    @Override
    public List<OrderDTO> getRecentOrders() {
        return orderRepository.findTop5ByOrderByOrderDateDesc()
                .stream()
                .map(OrderDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public List<ItemDTO> getLowStockItems() {
        return itemRepository.findTop5ByQuantityLessThanEqualOrderByQuantityAsc(LOW_STOCK_THRESHOLD)
                .stream()
                .map(ItemDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getSalesAnalyticsLabels(Date startDate, Date endDate) {
        return orderRepository.findSalesLabelsInRange(PAID_STATUS, startDate, endDate);
    }

    @Override
    public List<BigDecimal> getSalesAnalyticsData(Date startDate, Date endDate) {
        return orderRepository.findSalesDataInRange(PAID_STATUS, startDate, endDate);
    }

    @Override
    public List<String> getProductTypePieLabels(Date startDate, Date endDate) {
        return productRepository.findTopSellingProductTypeLabelsInRange(startDate, endDate);
    }

    @Override
    public List<Long> getProductTypePieData(Date startDate, Date endDate) {
        return productRepository.findTopSellingProductTypeDataInRange(startDate, endDate);
    }
    
    
}