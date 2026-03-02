package org.flexitech.projects.ecommerce.dto.size;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplateItem;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SizeTemplateItemDTO extends CommonDTO{
	private String name;
	private String description;
	private Integer sequence;
	private Integer status;
	private String statusDesc;
	
	private Long templateId;
	
	private Long itemId;
	
	public SizeTemplateItemDTO(SizeTemplateItem item) {
		super(item);
		
		this.name = item.getName();
		this.description = item.getDescription();
		this.sequence = item.getSequence();
		this.status = item.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		
		if(CommonValidators.isValidObject(item.getSizeTemplate())) {
			this.templateId = item.getSizeTemplate().getId();
		}
	}
}
