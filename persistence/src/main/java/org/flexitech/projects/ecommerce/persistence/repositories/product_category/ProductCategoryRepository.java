package org.flexitech.projects.ecommerce.persistence.repositories.product_category;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
	@Query("SELECT b FROM ProductCategory b WHERE b.status = :status OR :status IS NULL")
	List<ProductCategory> findByStatusOrNull(@Param("status") Integer status);

	List<ProductCategory> findByParentIsNull();

	List<ProductCategory> findByParentIsNullAndStatus(Integer status);

	@Query("SELECT p FROM ProductCategory p WHERE p.parent.id = :parentId AND p.parent IS NOT NULL")
	List<ProductCategory> findSubCategories(@Param("parentId") Long parentId);

	List<ProductCategory> findByParent(ProductCategory parent);

	@Query("SELECT c FROM ProductCategory c WHERE c.parent IS NULL AND (:status IS NULL OR c.status = :status) ORDER BY c.sequence ASC")
	List<ProductCategory> findByParentIsNullAndStatusOrNull(@Param("status") Integer status);

	@Query("SELECT c FROM ProductCategory c " + "WHERE c.parent = :parent "
			+ "AND (:status IS NULL OR c.status = :status) " + "ORDER BY c.sequence ASC")
	List<ProductCategory> findByParentAndStatusOrNull(@Param("parent") ProductCategory parent,
			@Param("status") Integer status);

	Optional<ProductCategory> findByName(String name);

	List<ProductCategory> findByNameIn(Set<String> names);

	@Query("SELECT b FROM ProductCategory b WHERE b.popularStatus = :popularStatus OR :popularStatus IS NULL")
	List<ProductCategory> findByPopularStatusOrNull(@Param("popularStatus") Integer popularStatus);

	@Query("SELECT c.id, c.parent.id FROM ProductCategory c WHERE c.status = :status OR :status IS NULL")
	List<Object[]> findIdAndParentIdOrNull(@Param("status") Integer status);

}
