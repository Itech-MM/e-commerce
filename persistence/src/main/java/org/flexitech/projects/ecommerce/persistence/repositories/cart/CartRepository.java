package org.flexitech.projects.ecommerce.persistence.repositories.cart;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.cart.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CartRepository extends JpaRepository<Cart, Long> {
	List<Cart> findByCustomer_IdAndStatusAndExpirationAfter(Long customerId, Integer status, Date expirationThreshold);

	Optional<Cart> findByCustomer_IdAndItem_IdAndStatusAndExpirationAfter(Long customerId, Long itemId, Integer status,
			Date currentTime);

	@Query("SELECT COUNT(c) FROM Cart c WHERE c.customer.id = :customerId AND c.status = 1 AND c.expiration > :date")
	Integer countActiveCartsByCustomerId(@Param("customerId") Long customerId, @Param("date") Date date);

	@Query("SELECT c FROM Cart c WHERE c.customer.id = :customerId AND c.id IN :cartIds AND c.status = :status AND c.expiration > :expirationThreshold")
	List<Cart> findActiveCartsByCustomerIdAndCartIds(@Param("customerId") Long customerId,
			@Param("cartIds") List<Long> cartIds, @Param("status") Integer status,
			@Param("expirationThreshold") Date expirationThreshold);

	default List<Cart> findActiveCartsByCustomerIdAndCartIds(Long customerId, List<Long> cartIds) {
		return findActiveCartsByCustomerIdAndCartIds(customerId, cartIds, 1, new Date());
	}
}
