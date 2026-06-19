package org.flexitech.projects.ecommerce.website.controllers.customer;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.discount.CouponService;
import org.flexitech.projects.ecommerce.services.fav.FavouriteService;
import org.flexitech.projects.ecommerce.services.order.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/customer")
public class CustomerController {

	private final CustomerAuthenticationService authenticationService;
	private final FavouriteService favouriteService;
	private final OrderService orderService;
	private final CouponService couponService;


	@GetMapping("/profile")
	public String profile(Model model) {
		model.addAttribute("totalOrders", orderService.countCustomerOrders(authenticationService.getCurrentCustomerId()));
		model.addAttribute("recentOrderList", orderService.getRecentOrderByCustomer(authenticationService.getCurrentCustomerId()));
		model.addAttribute("couponList", couponService.getCouponsByCustomerId(authenticationService.getCurrentCustomerId()));
		return "pages/customer/profile";
	}

	@GetMapping("/wishlist")
	public String favListPage(Model model, @RequestParam(required = false) Integer pageNo) {
		Integer page = CommonValidators.validInteger(pageNo) ? pageNo : 1;
		model.addAttribute("productList", favouriteService.getFavProductsByCustomer(authenticationService.getCurrentCustomerId(), page));
		return "pages/customer/fav-list";
	}

}
