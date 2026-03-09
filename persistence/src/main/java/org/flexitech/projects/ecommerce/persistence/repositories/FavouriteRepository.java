package org.flexitech.projects.ecommerce.persistence.repositories;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.flexitech.projects.ecommerce.persistence.entities.fav.Favourite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavouriteRepository extends JpaRepository<Favourite, Long>{
	boolean existsByCustomerIdAndProductId(Long customerId, Long productId);
	Optional<Favourite> findByCustomerIdAndProductId(Long customerId, Long productId);
	List<Favourite> findByCustomerIdAndProductIdIn(Long customerId, Set<Long> productIds);
	Integer countByCustomerId(Long customerId);
}
