package org.flexitech.projects.ecommerce.persistence.entities.product_type;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.PRODUCT_TYPE_TBL)
public class ProductType extends BasedEntity{
	private String name;
	@Column(name = "name_mm")
	private String nameMM;
	@Column(name = "icon_image")
	private String iconImage;
	private String description;
	private Integer status;
}
