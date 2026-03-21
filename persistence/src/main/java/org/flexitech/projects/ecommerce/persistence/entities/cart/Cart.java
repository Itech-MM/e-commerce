package org.flexitech.projects.ecommerce.persistence.entities.cart;

import java.math.BigDecimal;
import java.util.Date;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.CART_TBL)
public class Cart extends BasedEntity{

	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;
	
	@ManyToOne
	@JoinColumn(name = "item_id")
	private Item item;
	
	@ManyToOne
	@JoinColumn(name = "shop_id")
	private Shop shop;
	
	private Integer quantity;
	
	private BigDecimal totalPrice;
	
	private Date expiration;
	
	private Integer status;
	
}
