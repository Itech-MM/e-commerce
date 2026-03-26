package org.flexitech.projects.ecommerce.persistence.repositories.favourite;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.flexitech.projects.ecommerce.persistence.entities.fav.Favourite;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FavouriteRepository extends JpaRepository<Favourite, Long>{
	boolean existsByCustomerIdAndProductId(Long customerId, Long productId);
	Optional<Favourite> findByCustomerIdAndProductId(Long customerId, Long productId);
	List<Favourite> findByCustomerIdAndProductIdIn(Long customerId, Set<Long> productIds);
	Integer countByCustomerId(Long customerId);
	
	@Query("SELECT f.product FROM Favourite f WHERE f.customer.id = :customerId")
	Page<Product> findProductsByCustomerId(@Param("customerId") Long customerId, Pageable pageable);
}
