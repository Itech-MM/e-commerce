package org.flexitech.projects.ecommerce.website.controllers.customer;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

	private final CustomerService customerService;
	private final CustomerAuthenticationService authenticationService;
	private final MessageSource messageSource;

	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("customerDTO", new CustomerDTO());
		return "pages/customer/register";
	}
	
	@GetMapping("/login")
	public String customerLogin(Model model) {
		model.addAttribute("customerDTO", new CustomerDTO());
		return "pages/customer/login";
	}

	@PostMapping("/register")
	public String customerRegisterPost(@Valid @ModelAttribute CustomerDTO customerDTO,
	                                   BindingResult result,
	                                   Model model,
	                                   RedirectAttributes redirectAttributes) {

	    customerService.validateCustomerDTO(customerDTO, result);

	    if (result.hasErrors()) {
	        model.addAttribute("customerDTO", customerDTO);
	        model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.customer.register",
					null, "An error occurred", LocaleContextHolder.getLocale()));
	        return "pages/customer/register";
	    }

	    try {
	        customerService.registerCustomer(customerDTO);
	        redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, messageSource.getMessage("success.customer.register",
					null, "An error occurred", LocaleContextHolder.getLocale()));
	        return "redirect:/login";
	    } catch (Exception e) {
	    	log.error("Error on customer register :: {}", ExceptionUtils.getStackTrace(e));
	    	model.addAttribute("customerDTO", customerDTO);
	        model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.customer.register",
					null, "An error occurred", LocaleContextHolder.getLocale()));
	        return "pages/customer/register";
	    }
	}
}
