package org.flexitech.projects.ecommerce.persistence.repositories.delivery_method;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.delivery_method.DeliveryMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeliveryMethodRepository extends JpaRepository<DeliveryMethod, Long>{
	@Query("SELECT b FROM DeliveryMethod b WHERE b.status = :status OR :status IS NULL")
	List<DeliveryMethod> findByStatusOrNull(@Param("status") Integer status);
}
