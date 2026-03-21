package org.flexitech.projects.ecommerce.persistence.entities.shop_item;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.SHOP_ITEM_TBL, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"item_id", "shop_id"})
})
public class ShopItem extends BasedEntity {

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "original_price")
    private BigDecimal originalPrice;

    @Column(name = "sell_price")
    private BigDecimal sellPrice;

    @Column(name = "status")
    private Integer status;
    
    private Integer sequence;
}