package org.flexitech.projects.ecommerce.persistence.repositories.order;

import java.math.BigDecimal;
import java.util.Date;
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

	long countByOrderStatusAndOrderDateBetween(int orderStatus, Date startDate, Date endDate);

    List<Order> findTop5ByOrderByOrderDateDesc();

    @Query("SELECT SUM(o.netAmount) FROM Order o WHERE o.paymentStatus = :status " +
           "AND o.orderDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalRevenue(@Param("status") int status,
                                      @Param("startDate") Date startDate,
                                      @Param("endDate") Date endDate);

    @Query(value = "SELECT DATE_FORMAT(order_date, '%b') FROM orders " +
                    "WHERE payment_status = :status AND order_date BETWEEN :startDate AND :endDate " +
                    "GROUP BY YEAR(order_date), MONTH(order_date), DATE_FORMAT(order_date, '%b') " +
                    "ORDER BY YEAR(order_date) DESC, MONTH(order_date) DESC LIMIT 6",
           nativeQuery = true)
    List<String> findSalesLabelsInRange(@Param("status") int status,
                                         @Param("startDate") Date startDate,
                                         @Param("endDate") Date endDate);

    @Query(value = "SELECT SUM(net_amount) FROM orders " +
                    "WHERE payment_status = :status AND order_date BETWEEN :startDate AND :endDate " +
                    "GROUP BY YEAR(order_date), MONTH(order_date) " +
                    "ORDER BY YEAR(order_date) DESC, MONTH(order_date) DESC LIMIT 6",
           nativeQuery = true)
    List<BigDecimal> findSalesDataInRange(@Param("status") int status,
                                           @Param("startDate") Date startDate,
                                           @Param("endDate") Date endDate);
}