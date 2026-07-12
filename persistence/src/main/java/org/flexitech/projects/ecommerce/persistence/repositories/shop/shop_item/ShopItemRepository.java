package org.flexitech.projects.ecommerce.persistence.repositories.shop.shop_item;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShopItemRepository extends JpaRepository<ShopItem, Long>, JpaSpecificationExecutor<ShopItem>{
	Optional<ShopItem> findByItem_IdAndShop_Id(Long itemId, Long shopId);
	
	@Query("SELECT si.shop FROM ShopItem si WHERE si.item.id IN :itemIds AND si.quantity >= :quantity AND si.status = 1 GROUP BY si.shop HAVING COUNT(DISTINCT si.item) = :itemCount")
	List<Shop> findShopsHavingAllItemsWithMinQuantity(@Param("itemIds") List<Long> itemIds, 
	                                                   @Param("quantity") Integer quantity, 
	                                                   @Param("itemCount") Long itemCount);
	
	List<ShopItem> findByShopIdAndItemIdIn(Long shopId, Collection<Long> itemIds);
}
