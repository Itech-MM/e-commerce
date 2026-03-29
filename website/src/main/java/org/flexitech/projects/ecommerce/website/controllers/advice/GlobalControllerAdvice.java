package org.flexitech.projects.ecommerce.website.controllers.advice;

import java.util.Collections;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.notification.CustomerNotificationDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
import org.flexitech.projects.ecommerce.services.cart.CartService;
import org.flexitech.projects.ecommerce.services.customer_address.CustomerAddressService;
import org.flexitech.projects.ecommerce.services.fav.FavouriteService;
import org.flexitech.projects.ecommerce.services.notification.CustomerNotificationService;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalControllerAdvice {
	private final ShopService shopService;
	private final ProductCategoryService productCategoryService;
	private final BrandService brandService;
	private final CustomerAuthenticationService authenticationService;
	
	private final CartService cartService;
	private final FavouriteService favouriteService;
	private final CustomerAddressService customerAddressService;
	
	private final CustomerNotificationService customerNotificationService;
	
	@ModelAttribute("shop")
    public ShopDTO getCurrentShop() {
        return shopService.getCurrentShop();
    }
	
	@ModelAttribute("categoryTree")
	public List<ProductCategoryDTO> getCategoryTree(){
		return productCategoryService.getCategoryTree(ActiveStatus.ACTIVE.getCode());
	}
	
	@ModelAttribute("brandList")
	public List<BrandDTO> getBrandsList(){
		try {
			return brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode());
		} catch (Exception e) {
			log.error("Error on getting brands.");
		}
		return Collections.emptyList();
	}
	
	@ModelAttribute("totalCarts")
	public Integer getCustomerCarts() {
	    CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        log.debug("No logged customer, totalCarts = 0");
	        return 0;
	    }
	    Integer count = cartService.countCartByCustomer(customer.getId());
	    log.debug("Logged customer: {}, totalCarts = {}", customer.getId(), count);
	    return count;
	}
	
	@ModelAttribute("totalWishlist")
	public Integer getCustomerFavCount() {
	    CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        log.debug("No logged customer, totalWishlist = 0");
	        return 0;
	    }
	    Integer count = favouriteService.countByCustomerId(customer.getId());
	    log.debug("Logged customer: {}, totalWishlist = {}", customer.getId(), count);
	    return count;
	}
	
	@ModelAttribute("customer")
	public CustomerDTO getCustomer() {
		return authenticationService.getLoggedCustomer();
	}

	@ModelAttribute("addressCount")
	public Long addressCount() {
		CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        return 0L;
	    }
	    return customerAddressService.countCustomerAddressByCustomer(customer.getId());
	}
	
	@ModelAttribute("notifications")
	public List<CustomerNotificationDTO> getLatestNotifications(){
		CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        return Collections.emptyList();
	    }
		return customerNotificationService.getLatestNotification(CommonConstants.ROW_PER_PAGE, customer.getId());
	}
	
	@ModelAttribute("unreadNotificationsCount")
	public Integer getUnreadNotificationsCount() {
		CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        return 0;
	    }
	    return customerNotificationService.countUnread(customer.getId());
	}
}
