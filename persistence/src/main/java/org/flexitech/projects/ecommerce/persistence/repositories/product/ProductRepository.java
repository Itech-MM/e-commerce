package org.flexitech.projects.ecommerce.persistence.repositories.product;

import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product>{
	@Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.name = :name AND (:id IS NULL OR p.id != :id)")
    boolean existsByNameIgnoringId(@Param("name") String name, @Param("id") Long id);
	
	@Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.nameMm = :nameMm AND (:id IS NULL OR p.id != :id)")
    boolean existsByNameMmIgnoringId(@Param("nameMm") String nameMm, @Param("id") Long id);
	
	@Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.code = :code AND (:id IS NULL OR p.id != :id)")
    boolean existsByCodeIgnoringId(@Param("code") String code, @Param("id") Long id);
}
