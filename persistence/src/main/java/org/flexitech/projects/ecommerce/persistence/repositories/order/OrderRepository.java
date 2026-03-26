package org.flexitech.projects.ecommerce.persistence.repositories.order;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.order.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order>{

	Optional<Order> findByOrderCodeNumber(String orderCodeNumber);

	boolean existsByOrderCodeNumber(String code);
	
	List<Order> findByCustomerId(Long customerId, Pageable pageable);
	Integer countByCustomerId(Long customerId);
}
