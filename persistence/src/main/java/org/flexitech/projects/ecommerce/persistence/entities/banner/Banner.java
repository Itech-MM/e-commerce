package org.flexitech.projects.ecommerce.persistence.entities.banner;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;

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
@Table(name = TableNames.BANNER_TBL)
public class Banner extends BasedEntity{
	private String name;
	
	@Column(name = "image_url")
	private String imageUrl;
	
	@Column(name = "mobile_view_image_url")
	private String mobileViewImageUrl;
	
	private Integer type;
	
	@Column(name = "platfor_type")
	private Integer platformType;
	
	private String link;
	
	private Integer sequence;
	
	private Integer status = ActiveStatus.ACTIVE.getCode();
	
	@ManyToOne
	@JoinColumn(name = "product_id", nullable = true)
	private Product product;
}
