package org.flexitech.projects.ecommerce.dto.color;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.color.ColorTemplate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ColorTemplateDTO extends CommonDTO{
	
	private String name;
	private String code;
	private Integer sequence;
	private Integer status;
	private String statusDesc;
	
	private Long itemId;

	public ColorTemplateDTO(ColorTemplate entity) {
		super(entity);
		this.name = entity.getName();
		this.code = entity.getCode();
		this.sequence = entity.getSequence();
		this.status = entity.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
	}

}
