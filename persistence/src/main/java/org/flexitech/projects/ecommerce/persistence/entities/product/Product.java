package org.flexitech.projects.ecommerce.persistence.entities.product;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.flexitech.projects.ecommerce.persistence.entities.product_type.ProductType;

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
@Table(name = TableNames.PRODUCT_TBL)
public class Product extends BasedEntity{

	private String name;
	@Column(name = "name_mm")
	private String nameMm;
	private String code;
	@Column(name = "product_image")
	private String productImage;
	private Integer sequence;
	private Integer status;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String description;

	@Column(columnDefinition = "TEXT", nullable = true)
	private String specification;
	
	@Column(name = "price")
	private BigDecimal price;
	
	@Column(name = "branch_code")
	private String branchCode;
	
	@ManyToOne
	@JoinColumn(name = "brand_id")
	private Brand brand;
	
	@ManyToOne
	@JoinColumn(name = "product_type_id")
	private ProductType productType;
	
	@ManyToOne
	@JoinColumn(name = "product_category_id")
	private ProductCategory productCategory;
	
	/*
	 * @ManyToOne
	 * 
	 * @JoinColumn(name = "color_template_id") private ColorTemplate colorTemplate;
	 */
	
	/*
	 * @ManyToOne
	 * 
	 * @JoinColumn(name = "size_template") private SizeTemplate sizeTemplate;
	 */
	
}
