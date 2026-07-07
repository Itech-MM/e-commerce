package org.flexitech.projects.ecommerce.website.controllers.auth;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.auth.Oauth2UserDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.MapBindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

	private final CustomerService customerService;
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
	public String customerRegisterPost(@Valid @ModelAttribute CustomerDTO customerDTO, BindingResult result,
			Model model, RedirectAttributes redirectAttributes) {

		customerService.validateCustomerDTO(customerDTO, result);

		if (result.hasErrors()) {
			model.addAttribute("customerDTO", customerDTO);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.customer.register",
					null, "An error occurred", LocaleContextHolder.getLocale()));
			return "pages/customer/register";
		}

		try {
			customerDTO.setAllowanceApply(true);
			
			customerService.registerCustomer(customerDTO);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, messageSource.getMessage(
					"success.customer.register", null, "An error occurred", LocaleContextHolder.getLocale()));
			return "redirect:/login";
		} catch (Exception e) {
			log.error("Error on customer register :: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute("customerDTO", customerDTO);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.customer.register",
					null, "An error occurred", LocaleContextHolder.getLocale()));
			return "pages/customer/register";
		}
	}

	@GetMapping("/complete-registration")
	public String showCompleteForm(Authentication authentication, Model model) {
		Object principal = authentication.getPrincipal();
		if (principal instanceof Oauth2UserDTO) {
			Oauth2UserDTO oauthUser = (Oauth2UserDTO) principal;
			Long customerId = oauthUser.getUserId();
			try {
				CustomerDTO customer = customerService.getCustomerById(customerId);
				model.addAttribute("customer", customer);
				return "pages/customer/complete-registration";
			} catch (Exception e) {
				log.error("Error loading customer for completion: {}", e.getMessage());
				return "redirect:/login?error";
			}
		}
		return "redirect:/login";
	}

	@PostMapping("/complete-registration")
	public String completeRegistration(@Valid @ModelAttribute CustomerDTO customer, BindingResult result,
			Authentication authentication, RedirectAttributes redirectAttributes, Model model, HttpServletRequest request) {

		Object principal = authentication.getPrincipal();
		if (!(principal instanceof Oauth2UserDTO)) {
			return "redirect:/login";
		}

		Oauth2UserDTO oauthUser = (Oauth2UserDTO) principal;
		Long customerId = oauthUser.getUserId();
		
		customer.setId(customerId);
		
		this.customerService.validateCustomerDTO(customer, result);
		
		if (result.hasErrors()) {
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.customer.register",
					null, "An error occurred", LocaleContextHolder.getLocale()));
			
			return "pages/customer/complete-registration";
		}

		try {
			CustomerDTO existing = customerService.getCustomerById(customerId);
			existing.setPhoneNo(customer.getPhoneNo());
			existing.setName(customer.getName());
			existing.setDob(customer.getDob());
			existing.setCustomerImageFile(customer.getCustomerImageFile());
			existing.setStatus(customer.getStatus());
			existing.setAllowanceApply(true);
			existing.setPassword(customer.getPassword());
			existing.setStatus(ActiveStatus.ACTIVE.getCode());
			
			customerService.manageCustomer(existing);
			
			oauthUser.setNeedsPhone(false);
			
			HttpSession session = request.getSession(false);
			if (session != null) {
				String shareRedirectUrl = (String) session.getAttribute("SHARE_REDIRECT_URL");
				if (shareRedirectUrl != null) {
					session.removeAttribute("SHARE_REDIRECT_URL");
					return "redirect:" + shareRedirectUrl;
				}
			}
			
			redirectAttributes.addFlashAttribute("success", "Profile completed successfully!");
			return "redirect:/home";
		} catch (Exception e) {
			log.error("Failed to update customer profile: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("error", "An error occurred while saving your details.");
			return "redirect:/complete-registration";
		}
	}

	@PostMapping("/complete-registration/validate")
	@ResponseBody
	public Map<String, String> validateCustomer(Authentication authentication, @RequestBody CustomerDTO body) {
		BindingResult bindingResult = new MapBindingResult(new HashMap<>(), "customer");
		
		Object principal = authentication.getPrincipal();
		if (principal instanceof Oauth2UserDTO) {
			Oauth2UserDTO oauthUser = (Oauth2UserDTO) principal;
			Long customerId = oauthUser.getUserId();
			body.setId(customerId);
		}
		
		this.customerService.validateCustomerDTO(body, bindingResult);
		
		return CommonUtils.getErrors(bindingResult, messageSource);
	}

}
