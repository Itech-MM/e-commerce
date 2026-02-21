package org.flexitech.projects.ecommerce.website.controllers.customer;

import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CustomerController {

	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("customerDTO", new CustomerDTO());
		return "pages/customer/register";
	}
	
}
