package org.flexitech.projects.ecommerce.services.promotion;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionSearchDTO;

public interface PromotionService {
	PromotionDTO managePromotion(PromotionDTO promotionDTO);

    PromotionDTO getPromotionById(Long id);
    
    List<PromotionDTO> getActivePromotionsForHome();

    void savePromotionItems(Long promotionId, List<PromotionItemDTO> promotionItemDTOs);
    
    SearchResultDTO<PromotionDTO> searchPromotions(PromotionSearchDTO searchDTO);

    List<PromotionItemDTO> getActivePromotionsForItem(Long shopId, Long itemId);
}
