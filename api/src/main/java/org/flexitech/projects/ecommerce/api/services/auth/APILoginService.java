package org.flexitech.projects.ecommerce.api.services.auth;

import org.flexitech.projects.ecommerce.api.requests.LoginRequest;
import org.flexitech.projects.ecommerce.api.response.LoginResponse;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;

public interface APILoginService {
	LoginResponse login(LoginRequest request) throws Exception;
	CustomerDTO checkToken(String token) throws Exception;
}
