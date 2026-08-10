package org.flexitech.projects.ecommerce.persistence.repositories.product;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
	
	Optional<Product> findByCode(String code);

	List<Product> findByCodeIn(Set<String> codes);
	
	long countByStatus(int status);

    @Query(value = "SELECT pt.name FROM order_items oi " +
                    "JOIN items i ON oi.item_id = i.id " +
                    "JOIN products p ON i.product_id = p.id " +
                    "JOIN product_types pt ON p.product_type_id = pt.id " +
                    "JOIN orders o ON oi.order_id = o.id " +
                    "WHERE o.order_date BETWEEN :startDate AND :endDate " +
                    "GROUP BY pt.id, pt.name ORDER BY SUM(oi.quantity) DESC LIMIT 6",
           nativeQuery = true)
    List<String> findTopSellingProductTypeLabelsInRange(@Param("startDate") Date startDate,
                                                          @Param("endDate") Date endDate);

    @Query(value = "SELECT SUM(oi.quantity) FROM order_items oi " +
                    "JOIN items i ON oi.item_id = i.id " +
                    "JOIN products p ON i.product_id = p.id " +
                    "JOIN product_types pt ON p.product_type_id = pt.id " +
                    "JOIN orders o ON oi.order_id = o.id " +
                    "WHERE o.order_date BETWEEN :startDate AND :endDate " +
                    "GROUP BY pt.id ORDER BY SUM(oi.quantity) DESC LIMIT 6",
           nativeQuery = true)
    List<Long> findTopSellingProductTypeDataInRange(@Param("startDate") Date startDate,
                                                      @Param("endDate") Date endDate);
}
