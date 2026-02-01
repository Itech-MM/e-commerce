package org.flexitech.projects.ecommerce.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/v1")
public class ApiController {

	@GetMapping("/auth/public")
	public String welcome() {
		return "index";
	}
	
}
