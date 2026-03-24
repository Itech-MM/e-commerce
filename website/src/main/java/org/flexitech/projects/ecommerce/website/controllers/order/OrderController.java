package org.flexitech.projects.ecommerce.website.controllers.order;

import java.math.BigDecimal;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.AddressType;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer_address.CustomerAddressDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.cart.CartService;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.flexitech.projects.ecommerce.services.customer_address.CustomerAddressService;
import org.flexitech.projects.ecommerce.services.delivery_method.DeliveryMethodService;
import org.flexitech.projects.ecommerce.services.payment.PaymentTypeService;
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
        model.addAttribute("paymentTypes", paymentTypeService.getActivePaymentTypes());   // NEW

		return "pages/customer/order/checkout";
	}

	@GetMapping("/get-delivery-fee")
	@ResponseBody
	public BaseResponse<BigDecimal> getDeliveryFee(@RequestParam Long cityId) {
		return BaseResponse.success(zoneCitiesService.getDeliveryFeeByCityId(cityId), "", HttpStatus.OK.value());
	}

}
