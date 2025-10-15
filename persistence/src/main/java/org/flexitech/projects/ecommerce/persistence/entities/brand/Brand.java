package org.flexitech.projects.ecommerce.persistence.entities.brand;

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
@Table(name = TableNames.BRAND_TBL)
public class Brand extends BasedEntity{
	private String name;
	@Column(name = "name_mm")
	private String nameMM;
	@Column(name = "logo_image")
	private String logoImage;
	private String description;
	private Integer status;
}
