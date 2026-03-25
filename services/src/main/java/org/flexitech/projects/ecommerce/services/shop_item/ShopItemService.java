package org.flexitech.projects.ecommerce.services.shop_item;

import java.util.List;
import java.util.Map;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemSearchDTO;

import jakarta.validation.Valid;

public interface ShopItemService {
	List<ShopItemDTO> bulkUpdateShopItems(List<ShopItemDTO> dataList, Long shopId) throws Exception;
	ShopItemDTO getShopItemById(Long id) throws Exception;
	SearchResultDTO<ShopItemDTO> searchShopItems(ShopItemSearchDTO searchDTO);
	void deleteShopItems(List<Long> ids) throws Exception;
	void deleteShopItem(Long id);
	ShopItemDTO saveShopItem(@Valid ShopItemDTO dto) throws Exception;
	
	List<ShopDTO> getAvailableShopByItems(Map<Long, Integer> itemQuantityMap);
}