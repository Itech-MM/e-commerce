package org.flexitech.projects.ecommerce.api.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

	@NotBlank
	private String phoneNum;
	@NotBlank
	private String password;
}