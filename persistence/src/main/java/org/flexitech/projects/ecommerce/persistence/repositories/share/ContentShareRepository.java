package org.flexitech.projects.ecommerce.persistence.repositories.share;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShare;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentShareRepository extends JpaRepository<ContentShare, Long>{

	Optional<ContentShare> findByCode(String code);
	
	List<ContentShare> findByItemId(Long itemId);
	
}
