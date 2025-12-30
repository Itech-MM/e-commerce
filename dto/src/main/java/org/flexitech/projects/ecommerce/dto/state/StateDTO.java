package org.flexitech.projects.ecommerce.dto.state;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StateDTO extends CommonDTO {
	private String name;
	private String nameMM;
	private String code;
	private String nrcCode;
	private Integer status;
	private String statusDesc;
	
	public StateDTO(State s) {
		super(s);
		this.name = s.getName();
		this.code = s.getCode();
		this.nrcCode = s.getNrcCode();
		this.status = s.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
	}
}