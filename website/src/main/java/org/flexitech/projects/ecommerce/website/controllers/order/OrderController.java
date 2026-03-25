package org.flexitech.projects.ecommerce.website.controllers.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.AddressType;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.CouponExpiryException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.CouponNotStartException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.InvalidCouponException;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer_address.CustomerAddressDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.cart.CartService;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.flexitech.projects.ecommerce.services.customer_address.CustomerAddressService;
import org.flexitech.projects.ecommerce.services.delivery_method.DeliveryMethodService;
import org.flexitech.projects.ecommerce.services.discount.CouponService;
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

}
