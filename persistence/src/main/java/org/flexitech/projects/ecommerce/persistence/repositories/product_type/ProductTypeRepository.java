package org.flexitech.projects.ecommerce.persistence.repositories.product_type;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.flexitech.projects.ecommerce.persistence.entities.product_type.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductTypeRepository extends JpaRepository<ProductType, Long>{
	
	@Query("SELECT b FROM ProductType b WHERE b.status = :status OR :status IS NULL")
	List<ProductType> findByStatusOrNull(@Param("status") Integer status);

	Optional<ProductType> findByName(String name);

	List<ProductType> findByNameIn(Set<String> names);

}
