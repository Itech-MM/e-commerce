package org.flexitech.projects.ecommerce.persistence.repositories.promotion;

import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.promotion.Promotion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PromotionRepository extends JpaRepository<Promotion, Long>, JpaSpecificationExecutor<Promotion> {

	@Query("SELECT p FROM Promotion p WHERE p.promotionStatus = 1 " + "AND p.displayAtHome = 1 "
			+ "AND p.startTime <= :now AND p.endTime >= :now " + "ORDER BY p.sequence ASC")
	List<Promotion> findActiveHomePromotions(@Param("now") Date now, Pageable pageable);

}
