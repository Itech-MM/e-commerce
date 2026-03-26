package org.flexitech.projects.ecommerce.dto.order;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.persistence.entities.order.OrderItem;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderItemDTO extends CommonDTO {

    private Long orderId;
    private Long itemId;
    private ItemDTO item;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private Integer discountPercent;

    private String priceDesc;
    private String subtotalDesc;
    private String discountAmountDesc;

    private String itemName;
    private String itemImage;
    private String itemColor;
    private String itemSize;

    public OrderItemDTO(OrderItem orderItem) {
        super(orderItem);
        this.orderId = orderItem.getOrder() != null ? orderItem.getOrder().getId() : null;
        this.itemId = orderItem.getItem() != null ? orderItem.getItem().getId() : null;
        this.quantity = orderItem.getQuantity();
        this.price = orderItem.getPrice();
        this.subtotal = orderItem.getSubtotal();
        this.discountAmount = orderItem.getDiscountAmount();
        this.discountPercent = orderItem.getDiscountPercent();

        this.priceDesc = CommonUtils.formatNumber(orderItem.getPrice());
        this.subtotalDesc = CommonUtils.formatNumber(orderItem.getSubtotal());
        this.discountAmountDesc = CommonUtils.formatNumber(orderItem.getDiscountAmount());

        if (orderItem.getItem() != null) {
            this.itemName = orderItem.getItem().getName();
            this.itemImage = orderItem.getItem().getDefaultImage();
        }
    }
}