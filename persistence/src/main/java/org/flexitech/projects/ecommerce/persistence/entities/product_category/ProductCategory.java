package org.flexitech.projects.ecommerce.persistence.entities.product_category;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.PRODUCT_CATEGORY_TBL)
public class ProductCategory extends BasedEntity{

	private String name;
	@Column(name = "name_mm")
	private String nameMm;
	private String description;
	private String iconImage;
	private Integer status = 1;
	private Integer sequence = 1;
	
	@Column(name = "popular_status")
	private Integer popularStatus = 1;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ProductCategory parent;
	
	@ManyToOne
	@JoinColumn(name = "size_template_id")
	private SizeTemplate sizeTemplate;
}
