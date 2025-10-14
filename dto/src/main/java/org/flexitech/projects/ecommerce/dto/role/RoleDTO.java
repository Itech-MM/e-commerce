package org.flexitech.projects.ecommerce.dto.role;

import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.role.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoleDTO extends CommonDTO {

	private String name;
	private String code;

	public RoleDTO(Role r) {
		this.name = r.getName();
		this.code = r.getCode();
		setFields(r);
	}

}
