package org.flexitech.projects.ecommerce.persistence.entities.item;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.color.ColorTemplate;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplateItem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.ITEM_TBL)
public class Item extends BasedEntity{

	private String name;
	private String nameMm;
	private String code;
	private Integer quantity;
	private Integer status;
	private Integer sequence;
	
	@Column(name ="original_price")
	private BigDecimal originalPrice;
	@Column(name = "sell_price")
	private BigDecimal sellPrice;
	@Column(name = "new_arrival_status")
	private Integer newArrivalStatus;
	@Column(name = "popular_status")
	private Integer popularStatus;
	@Column(name = "promotion_status")
	private Integer promotionStatus;
	
	@Column(name = "default_image")
	private String defaultImage;
	private String image1;
	private String image2;
	private String image3;
	private String image4;
	
	@ManyToOne
	@JoinColumn(name = "product_id")
	private Product product;
	
	@ManyToOne
	@JoinColumn(name = "color_id")
	private ColorTemplate color;
	
	@ManyToOne
	@JoinColumn(name = "size_id")
	private SizeTemplateItem size;
}
