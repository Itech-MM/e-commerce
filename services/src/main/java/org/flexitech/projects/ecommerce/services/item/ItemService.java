package org.flexitech.projects.ecommerce.services.item;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.springframework.validation.BindingResult;

public interface ItemService {
	ItemDTO manageItem(ItemDTO dto) throws Exception;
	ItemDTO getItemById(Long id, Long shopId, boolean isAdmin) throws Exception;
	ItemDTO getItemDetail(Long id, Long shopId, boolean isAdmin) throws Exception;
	List<ItemDTO> getAllProductItem(Long productId, boolean isAdmin);
	SearchResultDTO<ItemDTO> searchItems(ItemSearchDTO searchDTO, boolean isAdmin);
	void deleteItem(Long id) throws Exception;
	
	void validateItemDTO(ItemDTO itemDTO, BindingResult result);
	void batchSave(List<Item> entities);
	
	Integer getAvailableItemQuantityInShop(Long itemId, Long shopId);
	
	boolean isItemQuantityAvailable(Integer totalQuantity, Long itemId, Long shopId);
	List<ItemDTO> getItemsByIds(List<Long> ids, Long shopId, boolean isAdmin);
}
