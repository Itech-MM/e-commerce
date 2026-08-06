package org.flexitech.projects.ecommerce.persistence.repositories.share;

import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShareQR;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentShareQRRepository extends JpaRepository<ContentShareQR, Long>{
	Optional<ContentShareQR> findByContentShare_IdAndTarget(Long contentShareId, String target);
}
