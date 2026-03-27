package org.flexitech.projects.ecommerce.website.controllers.order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.AddressType;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.CouponExpiryException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.CouponNotStartException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.InvalidCouponException;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer_address.CustomerAddressDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.dto.order.ConfirmOrderRequestDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.cart.CartService;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.flexitech.projects.ecommerce.services.customer_address.CustomerAddressService;
import org.flexitech.projects.ecommerce.services.delivery_method.DeliveryMethodService;
import org.flexitech.projects.ecommerce.services.discount.CouponService;
import org.flexitech.projects.ecommerce.services.order.OrderService;
import org.flexitech.projects.ecommerce.services.payment.PaymentTypeService;
import org.flexitech.projects.ecommerce.services.shop_item.ShopItemService;
import org.flexitech.projects.ecommerce.services.state.StateService;
import org.flexitech.projects.ecommerce.services.zone.ZoneCitiesService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/customer/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

	private final CartService cartService;
	private final CustomerAuthenticationService authenticationService;
	private final DeliveryMethodService deliveryMethodService;
	private final CustomerAddressService customerAddressService;
	private final CustomerService customerService;
	private final MessageSource messageSource;
	private final ZoneCitiesService zoneCitiesService;
	private final StateService stateService;
	private final PaymentTypeService paymentTypeService;
	private final ShopItemService shopItemService;
	private final CouponService couponService;
	private final OrderService orderService;
	
	@GetMapping("/{code}")
	public String orderDetail(Model model, @PathVariable String code) {
	    try {
	        OrderDTO order = orderService.getOrderByCode(code);
	        Locale locale = LocaleContextHolder.getLocale();
		    List<Map<String, Object>> steps = new ArrayList<>();
		    
		    String[] stepKeys = {
		        "order.step.place_order",
		        "order.step.confirm",
		        "order.step.delivery",
		        "order.step.ship",
		        "order.step.finished"
		    };
		    String[] stepIcons = {
		        "fas fa-shopping-bag",
		        "fas fa-check-circle",
		        "fas fa-truck",
		        "fas fa-shipping-fast",
		        "fas fa-flag-checkered"
		    };
		    
		    int currentStatus = order.getOrderStatus();
		    int completedSteps = 0;
		    if (currentStatus == 2) {
		        completedSteps = 1;
		    } else if (currentStatus == 3) {
		        completedSteps = 2;
		    } else if (currentStatus == 4) {
		        completedSteps = 3;
		    } else if (currentStatus == 1) {
		        completedSteps = 5;
		    } else if (currentStatus == 5) {
		        completedSteps = 4;
		    }else if (currentStatus == 6) {
		    	completedSteps = -1;
		    }
		    
		    for (int i = 0; i < stepKeys.length; i++) {
		        Map<String, Object> step = new HashMap<>();
		        String label = messageSource.getMessage(stepKeys[i], null, locale);
		        step.put("label", label);
		        step.put("icon", stepIcons[i]);
		        if (completedSteps == -1) {
		            step.put("completed", false);
		            step.put("active", false);
		        } else {
		            step.put("completed", i < completedSteps);
		            step.put("active", i == completedSteps && completedSteps < stepKeys.length);
		        }
		        steps.add(step);
		    }
		    model.addAttribute("steps", steps);
		    model.addAttribute("order", order);
	        
	    } catch (EntityNotFoundException e) {
	        model.addAttribute(CommonConstants.PAGE_ERROR_MESSAGE, 
	            messageSource.getMessage("order.error.not_found", null, "Order not found.", LocaleContextHolder.getLocale()));
	    }catch (Exception e) {
	        log.error("Error fetching order detail", e);
	        model.addAttribute(CommonConstants.PAGE_ERROR_MESSAGE, 
	            messageSource.getMessage("order.error.general", null, "An error occurred while loading order details.", LocaleContextHolder.getLocale()));
	    }
	    return "pages/customer/order/detail";
	}
	
	@GetMapping("/list")
	public String customerOrderList(Model model) {
		model.addAttribute("searchDTO", new OrderSearchDTO());
		return "pages/customer/order/list";
	}

	@GetMapping("/checkout")
	public String checkout(Model model, @RequestParam(required = false) List<Long> cartIds) throws Exception {
		CustomerDTO customer = this.customerService.getCustomerById(authenticationService.getCurrentCustomerId());
		CustomerAddressDTO defaultAddress = this.customerAddressService
				.getDefaultAddressByCustomer(authenticationService.getCurrentCustomerId());
		model.addAttribute("deliveryMethods",
				deliveryMethodService.getAllDeliveryMethodsByStatus(ActiveStatus.ACTIVE.getCode()));
		List<CartDTO> cartList = cartService.getActiveCartByIds(cartIds, authenticationService.getCurrentCustomerId());
		if (!CommonValidators.validList(cartList))
			model.addAttribute(CommonConstants.PAGE_ERROR_MESSAGE, messageSource.getMessage("checkout.error.no_carts",
					null, "No item(s) in the shopping cart!", LocaleContextHolder.getLocale()));
		model.addAttribute("cartList", cartList);
		model.addAttribute("customer", customer);
		model.addAttribute("defaultAddress", defaultAddress);
		model.addAttribute("addressTypeList", AddressType.getAll());
		model.addAttribute("stateList", stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode()));
		model.addAttribute("paymentTypes", paymentTypeService.getActivePaymentTypes());
		model.addAttribute("isCartContainMultipleStore",
				cartService.isCartContainMultipleStore(cartIds, authenticationService.getCurrentCustomerId()));

		Map<Long, Integer> itemQuantityMap = cartList.stream()
				.filter(c -> c.getItemDTO() != null && c.getQuantity() != null)
				.collect(Collectors.toMap(c -> c.getItemDTO().getId(), CartDTO::getQuantity, Integer::sum));

		model.addAttribute("shopList", this.shopItemService.getAvailableShopByItems(itemQuantityMap));

		return "pages/customer/order/checkout";
	}
	
	@GetMapping("/get-delivery-fee")
	@ResponseBody
	public BaseResponse<BigDecimal> getDeliveryFee(@RequestParam Long cityId) {
		return BaseResponse.success(zoneCitiesService.getDeliveryFeeByCityId(cityId), "", HttpStatus.OK.value());
	}

	@GetMapping("/get-coupon-by-code")
	@ResponseBody
	public BaseResponse<CouponDTO> getCouponByCode(@RequestParam String code) {

		try {
			couponService.validateCoupon(code, authenticationService.getCurrentCustomerId());
		} catch (Exception e) {
			String messageKey;

			if (e instanceof InvalidCouponException) {
				messageKey = "coupon.error.invalid_coupon";
			} else if (e instanceof CouponExpiryException) {
				messageKey = "coupon.error.expired";
			} else if (e instanceof CouponNotStartException) {
				messageKey = "coupon.error.not_started";
			} else {
				messageKey = "error.general";
			}

			String message = messageSource.getMessage(messageKey, null, LocaleContextHolder.getLocale());
			return BaseResponse.fail(message, HttpStatus.BAD_REQUEST.value(), null);
		}

		return BaseResponse.success(couponService.getCouponByCode(code), "", HttpStatus.OK.value());
	}

	@PostMapping("/confirm")
	@ResponseBody
	public BaseResponse<OrderDTO> confirmOrder(@RequestBody ConfirmOrderRequestDTO requestDTO) {
		try {
			Long customerId = authenticationService.getCurrentCustomerId();
			OrderDTO order = orderService.confirmOrder(requestDTO, customerId);
			return BaseResponse.success(order, messageSource.getMessage("order.confirm.success", null, "Order confirmed successfully.", LocaleContextHolder.getLocale()), HttpStatus.OK.value());
		} catch (InvalidCouponException | CouponExpiryException | CouponNotStartException e) {
			String messageKey;
			if (e instanceof InvalidCouponException) {
				messageKey = "coupon.error.invalid_coupon";
			} else if (e instanceof CouponExpiryException) {
				messageKey = "coupon.error.expired";
			} else {
				messageKey = "coupon.error.not_started";
			}
			String message = messageSource.getMessage(messageKey, null, LocaleContextHolder.getLocale());
			return BaseResponse.fail(message, HttpStatus.BAD_REQUEST.value(), null);
		} catch (Exception e) {
			log.error("Order confirmation failed", e);
			String message = messageSource.getMessage("order.confirm.error", null, "Order confirmation failed. Please try again.", LocaleContextHolder.getLocale());
			return BaseResponse.fail(message, HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
		}
	}
	
	@PostMapping("/search")
	@ResponseBody
	public BaseResponse<SearchResultDTO<OrderDTO>> searchCustomerOrder(@RequestBody OrderSearchDTO searchDTO){
		searchDTO.setCustomerId(authenticationService.getCurrentCustomerId());
		return BaseResponse.success(orderService.searchOrder(searchDTO), "", HttpStatus.OK.value());
	}
	
}