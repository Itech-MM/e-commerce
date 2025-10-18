package org.flexitech.projects.ecommerce.persistence.repositories.color;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.color.ColorTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ColorTemplateRepository extends JpaRepository<ColorTemplate, Long> {
	@Query("""
			    SELECT c FROM ColorTemplate c
			    WHERE (:status IS NULL OR c.status = :status)
			    ORDER BY c.sequence ASC
			""")
	List<ColorTemplate> findAllByStatusOrNullOrderBySequenceAsc(@Param("status") Integer status);

	@Query("""
				SELECT c FROM ColorTemplate c
				WHERE (:ignoreId IS NULL OR c.id <> :ignoreId)
				AND c.name = :name
			""")
	Optional<ColorTemplate> findByNameAndIgnoreId(@Param("name") String name, @Param("ignoreId") Long ignoreId);

	@Query("""
				SELECT c FROM ColorTemplate c
				WHERE (:ignoreId IS NULL OR c.id <> :ignoreId)
				AND c.code = :code
			""")
	Optional<ColorTemplate> findByCodeAndIgnoreId(@Param("code") String code, @Param("ignoreId") Long ignoreId);

}
