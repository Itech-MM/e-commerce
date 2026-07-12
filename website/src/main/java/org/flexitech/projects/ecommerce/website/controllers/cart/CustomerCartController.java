package org.flexitech.projects.ecommerce.website.controllers.cart;

import java.math.BigDecimal;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.cart.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/customer/carts")
@RequiredArgsConstructor
@Slf4j
public class CustomerCartController {

	private final CartService cartService;
	private final CustomerAuthenticationService authenticationService;

	@GetMapping
	public String carts(Model model) {

		List<CartDTO> cartList = this.cartService.getActiveCustomerCart(authenticationService.getCurrentCustomerId());

		BigDecimal cartTotal = cartList.stream()
		        .map(CartDTO::getTotalPrice)
		        .reduce(BigDecimal.ZERO, BigDecimal::add);
		    
		    model.addAttribute("cartList", cartList);
		    model.addAttribute("cartTotal", cartTotal);
		    model.addAttribute("cartTotalDesc", CommonUtils.formatNumber(cartTotal));
		    
		return "pages/customer/carts";
	}

}
