package org.flexitech.projects.ecommerce.persistence.repositories.brand;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BrandRepository extends JpaRepository<Brand, Long>{
	
	@Query("SELECT b FROM Brand b WHERE b.status = :status OR :status IS NULL")
	List<Brand> findByStatusOrNull(@Param("status") Integer status);

}
