package org.flexitech.projects.ecommerce.website.controllers.account;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

	@GetMapping("/terms")
	public String terms() {
		return "pages/legals/terms";
	}
	
	@GetMapping("/privacy")
	public String privacy() {
		return "pages/legals/privacy";
	}
	
}
