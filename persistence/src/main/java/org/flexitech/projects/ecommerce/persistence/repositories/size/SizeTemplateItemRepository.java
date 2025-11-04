package org.flexitech.projects.ecommerce.persistence.repositories.size;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplateItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SizeTemplateItemRepository extends JpaRepository<SizeTemplateItem, Long> {
    // Fetch items by template ID, and optionally filter by status if not null
    @Query("SELECT i FROM SizeTemplateItem i " +
           "WHERE i.sizeTemplate.id = :templateId " +
           "AND (:status IS NULL OR i.status = :status) " +
           "ORDER BY i.sequence ASC")
    List<SizeTemplateItem> findBySizeTemplateIdAndStatus(@Param("templateId") Long templateId,
                                                         @Param("status") Integer status);
    
    @Query("SELECT i FROM SizeTemplateItem i " +
            "WHERE i.sizeTemplate.id = :templateId " +
            "AND i.name = :name " +
            "ORDER BY i.sequence ASC Limit 1")
    Optional<SizeTemplateItem> findBySizeTemplateIdAndSizeName(@Param("templateId") Long templateId,
                                                         @Param("name") String name);
}
