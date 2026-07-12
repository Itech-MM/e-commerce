package org.flexitech.projects.ecommerce.services.promotion;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemSearchDTO;

public interface PromotionItemService {
	
	List<PromotionItemDTO> bulkManagePromotionItems(List<PromotionItemDTO> dataList, Long promotionId);
	
	SearchResultDTO<PromotionItemDTO> searchPromotionItems(PromotionItemSearchDTO searchDTO);

	void removePromotionItem(Long id);
}
