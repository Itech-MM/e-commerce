package org.flexitech.projects.ecommerce.dto.user;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.role.RoleDTO;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO extends CommonDTO {

	@NotBlank
	private String name;
	@NotBlank
	private String phoneNumber;
	private String password;
	private RoleDTO role;
	@NotNull
	private Long roleId;
	@NotNull
	private Integer status;
	private String statusDesc;

	public UserDTO(User user) {
		this.name = user.getName();
		this.phoneNumber = user.getPhoneNumber();
		if(CommonValidators.isValidObject(user.getRole())) {
			this.role = new RoleDTO(user.getRole());
			this.roleId = user.getRole().getId();
		}
		
		this.status = user.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		
		setFields(user);
	}

}
