package org.flexitech.projects.ecommerce.api.controller.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class AuthApiController {

	@PostMapping("/login")
	public ResponseEntity<?> login(){
		return null;
	}
	
}
