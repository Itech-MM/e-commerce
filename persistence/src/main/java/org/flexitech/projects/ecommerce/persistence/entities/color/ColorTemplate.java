package org.flexitech.projects.ecommerce.persistence.entities.color;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = TableNames.COLOR_TEMPLATE_TBL)
@Data
@EqualsAndHashCode(callSuper = true)
public class ColorTemplate extends BasedEntity{

	private String name;
	private String code;
	private Integer sequence;
	private Integer status;
	
}
