package org.flexitech.projects.ecommerce.persistence.repositories.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.order.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order>{

	Optional<Order> findByOrderCodeNumber(String orderCodeNumber);

	boolean existsByOrderCodeNumber(String code);
	
	List<Order> findByCustomerId(Long customerId, Pageable pageable);
	Integer countByCustomerId(Long customerId);
	
	long countByOrderStatus(int orderStatus);

    List<Order> findTop5ByOrderByOrderDateDesc();

    @Query("SELECT SUM(o.netAmount) FROM Order o WHERE o.paymentStatus = :status")
    BigDecimal calculateTotalRevenue(@Param("status") int status);

    @Query(value = "SELECT DATE_FORMAT(order_date, '%b') FROM orders WHERE payment_status = :status GROUP BY YEAR(order_date), MONTH(order_date), DATE_FORMAT(order_date, '%b') ORDER BY YEAR(order_date) DESC, MONTH(order_date) DESC LIMIT 6", nativeQuery = true)
    List<String> findLast6MonthsSalesLabels(@Param("status") int status);

    @Query(value = "SELECT SUM(net_amount) FROM orders WHERE payment_status = :status GROUP BY YEAR(order_date), MONTH(order_date) ORDER BY YEAR(order_date) DESC, MONTH(order_date) DESC LIMIT 6", nativeQuery = true)
    List<BigDecimal> findLast6MonthsSalesData(@Param("status") int status);
}
