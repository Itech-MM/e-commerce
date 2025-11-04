package org.flexitech.projects.ecommerce.persistence.repositories.brand;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BrandRepository extends JpaRepository<Brand, Long>{
	
	@Query("SELECT b FROM Brand b WHERE b.status = :status OR :status IS NULL")
	List<Brand> findByStatusOrNull(@Param("status") Integer status);

	Optional<Brand> findByName(String name);

	List<Brand> findByNameIn(Collection<String> names);

}
