package org.flexitech.projects.ecommerce.persistence.entities.size;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.SIZE_TEMPLATE_TBL)
public class SizeTemplate extends BasedEntity{

	private String name;
	private Integer status;
	private Integer sequence;
	
}
