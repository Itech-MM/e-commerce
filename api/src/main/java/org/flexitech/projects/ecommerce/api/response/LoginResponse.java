package org.flexitech.projects.ecommerce.api.response;

import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;

import lombok.Data;

@Data
public class LoginResponse {
	private CustomerDTO customer;
	private String token;
	private Long expiration;
}
