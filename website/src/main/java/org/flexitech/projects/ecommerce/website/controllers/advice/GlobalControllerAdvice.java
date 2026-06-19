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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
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
		try {
			return shopService.getCurrentShop();
		} catch (Exception e) {
			return new ShopDTO();
		}
	}
	
	@ModelAttribute("categoryTree")
	public List<ProductCategoryDTO> getCategoryTree(){
		try {
			return productCategoryService.getCategoryTree(ActiveStatus.ACTIVE.getCode());
		} catch (Exception e) {
			return Collections.emptyList();
		}
	}
	
	@ModelAttribute("brandList")
	public List<BrandDTO> getBrandsList(){
		try {
			return brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode());
		} catch (Exception e) {
			return Collections.emptyList();
		}
	}
	
	@ModelAttribute("totalCarts")
	public Integer getCustomerCarts() {
		try {
			CustomerDTO customer = authenticationService.getLoggedCustomer();
			if (customer == null) {
				return 0;
			}
			return cartService.countCartByCustomer(customer.getId());
		} catch (Exception e) {
			return 0;
		}
	}
	
	@ModelAttribute("totalWishlist")
	public Integer getCustomerFavCount() {
		try {
			CustomerDTO customer = authenticationService.getLoggedCustomer();
			if (customer == null) {
				return 0;
			}
			return favouriteService.countByCustomerId(customer.getId());
		} catch (Exception e) {
			return 0;
		}
	}
	
	@ModelAttribute("customer")
	public CustomerDTO getCustomer() {
		try {
			return authenticationService.getLoggedCustomer();
		} catch (Exception e) {
			return null;
		}
	}

	@ModelAttribute("addressCount")
	public Long addressCount() {
		try {
			CustomerDTO customer = authenticationService.getLoggedCustomer();
			if (customer == null) {
				return 0L;
			}
			return customerAddressService.countCustomerAddressByCustomer(customer.getId());
		} catch (Exception e) {
			return 0L;
		}
	}
	
	@ModelAttribute("notifications")
	public List<CustomerNotificationDTO> getLatestNotifications(){
		try {
			CustomerDTO customer = authenticationService.getLoggedCustomer();
			if (customer == null) {
				return Collections.emptyList();
			}
			return customerNotificationService.getLatestNotification(CommonConstants.ROW_PER_PAGE, customer.getId());
		} catch (Exception e) {
			return Collections.emptyList();
		}
	}
	
	@ModelAttribute("unreadNotificationsCount")
	public Integer getUnreadNotificationsCount() {
		try {
			CustomerDTO customer = authenticationService.getLoggedCustomer();
			if (customer == null) {
				return 0;
			}
			return customerNotificationService.countUnread(customer.getId());
		} catch (Exception e) {
			return 0;
		}
	}

	@ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
	public String handleNotFoundError(
	        Exception ex,
	        HttpServletRequest request) {

	    request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 404);
	    request.setAttribute(RequestDispatcher.ERROR_MESSAGE,
	            "The page you are looking for does not exist.");
	    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI,
	            request.getRequestURI());

	    return "forward:/error";
	}

	@ExceptionHandler(Exception.class)
	public String handleGenericException(
	        Exception ex,
	        HttpServletRequest request) {

	    request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 500);
	    request.setAttribute(RequestDispatcher.ERROR_MESSAGE,
	            ex.getMessage() != null
	                    ? ex.getMessage()
	                    : "An unexpected server error occurred.");
	    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI,
	            request.getRequestURI());
	    

	    return "forward:/error";
	}
}