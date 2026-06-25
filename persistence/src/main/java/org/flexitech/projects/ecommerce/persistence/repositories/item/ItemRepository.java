package org.flexitech.projects.ecommerce.persistence.repositories.item;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item>{

	List<Item> findByProduct_IdOrderBySequenceAsc(Long productId);

	@Query("SELECT COUNT(p) > 0 FROM Item p WHERE p.name = :name AND (:id IS NULL OR p.id != :id)")
    boolean existsByNameIgnoringId(@Param("name") String name, @Param("id") Long id);
	
	@Query("SELECT COUNT(p) > 0 FROM Item p WHERE p.nameMm = :nameMm AND (:id IS NULL OR p.id != :id)")
    boolean existsByNameMmIgnoringId(@Param("nameMm") String nameMm, @Param("id") Long id);
	
	@Query("SELECT COUNT(p) > 0 FROM Item p WHERE p.code = :code AND (:id IS NULL OR p.id != :id)")
    boolean existsByCodeIgnoringId(@Param("code") String code, @Param("id") Long id);

	Optional<Item> findByCode(String code);
	
	long countByQuantityLessThanEqual(int quantity);

    List<Item> findTop5ByQuantityLessThanEqualOrderByQuantityAsc(int quantity);
    
    @Query("SELECT COUNT(i) FROM Item i WHERE i.product.id = :productId AND (:status IS NULL OR i.status = :status)")
    long countByProductIdAndStatusOrNull(@Param("productId") Long productId, @Param("status") Integer status);
}
