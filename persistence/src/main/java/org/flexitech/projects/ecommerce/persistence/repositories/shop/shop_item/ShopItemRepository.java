package org.flexitech.projects.ecommerce.persistence.repositories.shop.shop_item;

import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ShopItemRepository extends JpaRepository<ShopItem, Long>, JpaSpecificationExecutor<ShopItem>{
	Optional<ShopItem> findByItem_IdAndShop_Id(Long itemId, Long shopId);
}
