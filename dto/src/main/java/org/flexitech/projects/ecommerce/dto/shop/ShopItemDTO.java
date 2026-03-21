package org.flexitech.projects.ecommerce.dto.shop;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ShopItemDTO extends CommonDTO {

    private ItemDTO item;
    private ShopDTO shop;
    private Integer quantity;
    private BigDecimal originalPrice;
    private BigDecimal sellPrice;
    private Integer status;
    private Integer sequence;
    
    public ShopItemDTO(ShopItem it) {
        super(it);

        if (CommonValidators.isValidObject(it.getItem())) {
            this.item = new ItemDTO(it.getItem());
        }
        if (CommonValidators.isValidObject(it.getShop())) {
            this.shop = new ShopDTO(it.getShop());
        }
        this.quantity = it.getQuantity();
        this.originalPrice = it.getOriginalPrice();
        this.sellPrice = it.getSellPrice();
        this.status = it.getStatus();
        this.sequence =it.getSequence();
    }
}