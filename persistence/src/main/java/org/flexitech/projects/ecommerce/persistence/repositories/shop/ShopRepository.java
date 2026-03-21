package org.flexitech.projects.ecommerce.persistence.repositories.shop;

import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShopRepository extends JpaRepository<Shop, Long>{
	@Modifying
    @Query("UPDATE Shop s SET s.defaultShopStatus = 2")
    void updateAllToNonDefault();

    @Modifying
    @Query("UPDATE Shop s SET s.defaultShopStatus = 2 WHERE s.id != :shopId")
    void updateAllExceptToNonDefault(@Param("shopId") Long shopId);
    
    @Query(value = "SELECT * FROM shop s WHERE s.default_shop_status = 1 LIMIT 1", nativeQuery = true)
    Optional<Shop> findDefaultShop();
}
