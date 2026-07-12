package org.flexitech.projects.ecommerce.persistence.repositories.promotion;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.Promotion;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PromotionItemRepository
		extends JpaRepository<PromotionItem, Long>, JpaSpecificationExecutor<PromotionItem> {
	@Modifying
	@Query("DELETE FROM PromotionItem pi WHERE pi.promotion.id = :promotionId")
	void deleteByPromotionId(@Param("promotionId") Long promotionId);

	@Query("SELECT pi FROM PromotionItem pi " + "JOIN pi.promotion p " + "WHERE p.promotionStatus = 1 "
			+ "AND :currentTime BETWEEN p.startTime AND p.endTime "
			+ "AND (pi.item.id = :itemId OR pi.shop.id = :shopId) " + "ORDER BY pi.item.id DESC, p.startTime DESC")
	List<PromotionItem> findActivePromotions(@Param("shopId") Long shopId, @Param("itemId") Long itemId,
			@Param("currentTime") Date currentTime);

	Optional<PromotionItem> findByPromotionIdAndItemId(Long promotionId, Long itemId);

	@Query("SELECT pi FROM PromotionItem pi " + "JOIN pi.promotion p " + "WHERE p.promotionStatus = 1 "
			+ "AND :currentTime BETWEEN p.startTime AND p.endTime " + "AND pi.item.id IN :itemIds")
	List<PromotionItem> findActivePromotionsForItems(@Param("itemIds") Collection<Long> itemIds,
			@Param("currentTime") Date currentTime);
}