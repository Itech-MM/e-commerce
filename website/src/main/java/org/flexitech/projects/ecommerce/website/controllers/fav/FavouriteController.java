package org.flexitech.projects.ecommerce.website.controllers.fav;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.fav.FavouriteService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/fav")
@RequiredArgsConstructor
@Slf4j
public class FavouriteController {
	private final FavouriteService favouriteService;
	private final CustomerAuthenticationService authenticationService;
	private final MessageSource messageSource;

	@PostMapping("/add-or-remove")
	@ResponseBody
	public ResponseEntity<String> addOrRemoveFav(@RequestBody ProductDTO product) {
		CustomerDTO customer = authenticationService.getLoggedCustomer();
		if (customer == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(messageSource
					.getMessage("error.fav.unauthorized", null, "Please login", LocaleContextHolder.getLocale()));
		}
		
		Long productId = product.getId();
		
		if(!CommonValidators.validLong(productId)) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(messageSource.getMessage("error.fav.failed", null, "An error occurred",
					LocaleContextHolder.getLocale()));
		}

		try {
			favouriteService.addOrRemoveFav(customer.getId(), productId);

			boolean isFavNow = favouriteService.isFav(customer.getId(), productId);
			String messageKey = isFavNow ? "success.fav.add" : "success.fav.remove";
			String message = messageSource.getMessage(messageKey, null, isFavNow ? "Added" : "Removed",
					LocaleContextHolder.getLocale());

			return ResponseEntity.ok(message);
		} catch (Exception e) {
			log.error("Error toggling favourite for customer {} and product {}", customer.getId(), productId, e);
			String errorMessage = messageSource.getMessage("error.fav.failed", null, "An error occurred",
					LocaleContextHolder.getLocale());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
		}
	}
	
	@GetMapping("/count")
	@ResponseBody
	public ResponseEntity<Integer> getFavCount() {
	    CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        return ResponseEntity.ok(0);
	    }
	    int count = favouriteService.countByCustomerId(customer.getId());
	    return ResponseEntity.ok(count);
	}
}