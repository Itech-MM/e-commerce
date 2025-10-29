package org.flexitech.projects.ecommerce.dto.size;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SizeTemplateDTO extends CommonDTO {

	private String name;
	private Integer sequence;
	private Integer status;
	private String statusDesc;

	public SizeTemplateDTO(SizeTemplate s) {
		super(s);

		this.name = s.getName();
		this.sequence = s.getSequence();
		this.status = s.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
	}

}
