package org.flexitech.projects.ecommerce.services.shop;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;

public interface ShopService {
	ShopDTO getCurrentShop();
	ShopDTO getShopById(Long id);
	ShopDTO manageShop(ShopDTO dto) throws Exception;
	List<ShopDTO> getAllShops();
}
