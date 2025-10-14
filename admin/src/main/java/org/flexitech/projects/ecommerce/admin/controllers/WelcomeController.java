package org.flexitech.projects.ecommerce.admin.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class WelcomeController {

	@GetMapping("/")
	public String dashboard() {
		log.debug("continue to dashboard");
		return "pages/dashboard/index";
	}
	
}
