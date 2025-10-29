package org.flexitech.projects.ecommerce.persistence.entities.size;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.SIZE_TEMPLATE_ITEM_TBL)
public class SizeTemplateItem  extends BasedEntity{

	private String name;
	private String description;
	private Integer status;
	private Integer sequence;
	
	@ManyToOne
	@JoinColumn(name = "size_template_id")
	private SizeTemplate sizeTemplate;
	
}
