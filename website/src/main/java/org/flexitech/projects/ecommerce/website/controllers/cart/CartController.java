package org.flexitech.projects.ecommerce.website.controllers.cart;

import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.cart.CartRequestDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.cart.CartService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController {

	private final CartService cartService;
	private final MessageSource messageSource;
	private final CustomerAuthenticationService customerAuthenticationService;

	@PostMapping("/add")
	public ResponseEntity<?> addToCart(@Valid @RequestBody CartRequestDTO request, BindingResult result) {

		CustomerDTO customer = customerAuthenticationService.getLoggedCustomer();
		if (customer == null) {
			return CommonUtils.buildErrorResponse(HttpStatus.UNAUTHORIZED, getMessage("error.cart.unauthorized"));
		}

		if (result.hasErrors()) {
			return CommonUtils.buildErrorResponse(HttpStatus.BAD_REQUEST, getMessage("error.cart.failed"),
					CommonUtils.getErrors(result));
		}

		try {
			CartDTO cart = cartService.manageCart(request, customer.getId());
			return CommonUtils.buildSuccessResponse(getMessage("success.cart.add"), cart);
		} catch (Exception e) {
			log.error("Error on add to cart", e);
			return CommonUtils.buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, getMessage("error.cart.failed"));
		}
	}

	@GetMapping("/count")
	public ResponseEntity<?> getCartCount() {
	    CustomerDTO customer = customerAuthenticationService.getLoggedCustomer();
	    if (customer == null) {
	        return ResponseEntity.ok(0);
	    }
	    Integer count = cartService.countCartByCustomer(customer.getId());
	    return ResponseEntity.ok(count);
	}
	
	private String getMessage(String code) {
		return messageSource.getMessage(code, null, code, LocaleContextHolder.getLocale());
	}
}
