package org.flexitech.projects.ecommerce.persistence.repositories.order;

import org.flexitech.projects.ecommerce.persistence.entities.order.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long>{

}
