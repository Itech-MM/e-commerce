package org.flexitech.projects.ecommerce.dto.cart;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.persistence.entities.cart.Cart;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CartDTO extends CommonDTO{
	private CustomerDTO customerDTO;
	private ItemDTO itemDTO;
	private Integer quantity;
	private BigDecimal totalPrice;
	private String totalPriceDesc;
	private String expiration;
	private Integer status;
	private String statusDesc;
	private ShopDTO shopDTO;
	
	public CartDTO(Cart c) {
		super(c);
		if(c.getCustomer()!=null) {
			this.customerDTO = new CustomerDTO(c.getCustomer());
		}
		if(c.getItem() != null) {
			this.itemDTO = new ItemDTO(c.getItem());
		}
		if(c.getShop() != null) {
			this.shopDTO = new ShopDTO(c.getShop());
		}
		
		this.quantity = c.getQuantity();
		this.totalPrice = c.getTotalPrice();
		this.totalPriceDesc = CommonUtils.formatNumber(totalPrice);
		
		if(c.getExpiration() != null) {
			this.expiration = DateUtils.dateToString(c.getExpiration(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
		}
		this.status = c.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
	}
	
}
