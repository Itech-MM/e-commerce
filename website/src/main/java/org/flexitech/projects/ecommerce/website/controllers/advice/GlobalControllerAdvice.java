package org.flexitech.projects.ecommerce.website.controllers.advice;

import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {
	private final ShopService shopService;
	
	@ModelAttribute("shop")
    public ShopDTO getCurrentShop() {
        return shopService.getCurrentShop();
    }
	
	@ModelAttribute("customerDTO")
	public CustomerDTO getCustomerDTO() {
		return new CustomerDTO();
	}
	
}
