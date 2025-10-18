package org.flexitech.projects.ecommerce.persistence.repositories.product_category;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long>{
	@Query("SELECT b FROM ProductCategory b WHERE b.status = :status OR :status IS NULL")
	List<ProductCategory> findByStatusOrNull(@Param("status") Integer status);
	
	List<ProductCategory> findByParentIsNull();

    List<ProductCategory> findByParentIsNullAndStatus(Integer status);

    @Query("SELECT p FROM ProductCategory p WHERE p.parent.id = :parentId AND p.parent IS NOT NULL")
    List<ProductCategory> findSubCategories(@Param("parentId") Long parentId);

    List<ProductCategory> findByParent(ProductCategory parent);

	List<ProductCategory> findByParentIsNullOrderBySequenceAsc();

	List<ProductCategory> findByParentOrderBySequenceAsc(ProductCategory category);
}
