package org.flexitech.projects.ecommerce.persistence.repositories.size;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SizeTemplateRepository extends JpaRepository<SizeTemplate, Long>{
	@Query("SELECT b FROM SizeTemplate b WHERE b.status = :status OR :status IS NULL")
	List<SizeTemplate> findByStatusOrNull(@Param("status") Integer status);
}
