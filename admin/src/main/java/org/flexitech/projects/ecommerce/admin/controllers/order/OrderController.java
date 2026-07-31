package org.flexitech.projects.ecommerce.admin.controllers.order;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.OrderStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentStatus;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;
import org.flexitech.projects.ecommerce.services.order.OrderService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/orders")
@Slf4j
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;
	private final ShopService shopService;

	@GetMapping
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"')")
	public String orderIndexPage(Model model) {
		model.addAttribute("searchDTO", new OrderSearchDTO());
		commonModel(model);

		return "pages/orders/index";
	}

	@GetMapping("/{id}/details")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"')")
	public String orderDetails(Model model, @PathVariable(required = false) Long id) {

		commonModel(model);

		if (CommonValidators.validLong(id)) {
			try {
				model.addAttribute("order", orderService.getOrderById(id));
				model.addAttribute("shopList", shopService.getAllShops());
			} catch (Exception e) {
				log.error("Error on view order details:: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		return "pages/orders/detail";
	}

	@PostMapping("/{id}/details")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"')")
	public String updateOrder(@PathVariable Long id, @Valid @ModelAttribute OrderDTO order, BindingResult result,
			Model model, RedirectAttributes attr) {
		orderService.validateOrderBeforeUpdate(order, result);

		if (result.hasErrors()) {
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Failed to update order.");
			OrderDTO fullOrder;
			try {
				fullOrder = orderService.getOrderById(id);
			} catch (Exception e) {
				log.error("Error reloading order {}: {}", id, e.getMessage());
				attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Order not found.");
				return "redirect:/orders";
			}

			order.setOrderCodeNumber(fullOrder.getOrderCodeNumber());
			order.setOrderDateDesc(fullOrder.getOrderDateDesc());
			order.setTotalQuantity(fullOrder.getTotalQuantity());
			order.setCustomer(fullOrder.getCustomer());
			order.setDeliveryAddress(fullOrder.getDeliveryAddress());
			order.setDeliveryMethod(fullOrder.getDeliveryMethod());
			order.setDeliveryFeeDesc(fullOrder.getDeliveryFeeDesc());
			order.setState(fullOrder.getState());
			order.setCity(fullOrder.getCity());
			order.setTotalAmountDesc(fullOrder.getTotalAmountDesc());
			order.setNetAmountDesc(fullOrder.getNetAmountDesc());
			order.setDiscountAmountDesc(fullOrder.getDiscountAmountDesc());
			order.setServiceChangerAmountDesc(fullOrder.getServiceChangerAmountDesc());
			order.setTaxAmountDesc(fullOrder.getTaxAmountDesc());
			order.setCashBackAmountDesc(fullOrder.getCashBackAmountDesc());
			order.setTotalCouponDiscountDesc(fullOrder.getTotalCouponDiscountDesc());
			order.setCouponCode(fullOrder.getCouponCode());
			order.setPaymentType(fullOrder.getPaymentType());
			order.setPaidAtDesc(fullOrder.getPaidAtDesc());
			order.setPaymentScreenShotPath(fullOrder.getPaymentScreenShotPath());
			order.setOrderItems(fullOrder.getOrderItems());
			model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "order", result);
			model.addAttribute("order", order);
			model.addAttribute("orderStatusList", OrderStatus.getAll());
			model.addAttribute("paymentStatusList", PaymentStatus.getAll());
			model.addAttribute("shopList", shopService.getAllShops());
			return "pages/orders/detail";
		}

		try {
			order.setId(id);
			orderService.updateOrder(order);
			attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Order updated successfully.");
		} catch (Exception e) {
			log.error("Error updating order {}: {}", id, e.getMessage());
			attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Error updating order: " + e.getMessage());
			OrderDTO fullOrder;
			try {
				fullOrder = orderService.getOrderById(id);
			} catch (Exception ex) {
				log.error("Error reloading order {}: {}", id, ex.getMessage());
				attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Order not found.");
				return "redirect:/orders";
			}

			order.setOrderCodeNumber(fullOrder.getOrderCodeNumber());
			order.setOrderDateDesc(fullOrder.getOrderDateDesc());
			order.setTotalQuantity(fullOrder.getTotalQuantity());
			order.setCustomer(fullOrder.getCustomer());
			order.setDeliveryAddress(fullOrder.getDeliveryAddress());
			order.setDeliveryMethod(fullOrder.getDeliveryMethod());
			order.setDeliveryFeeDesc(fullOrder.getDeliveryFeeDesc());
			order.setState(fullOrder.getState());
			order.setCity(fullOrder.getCity());
			order.setTotalAmountDesc(fullOrder.getTotalAmountDesc());
			order.setNetAmountDesc(fullOrder.getNetAmountDesc());
			order.setDiscountAmountDesc(fullOrder.getDiscountAmountDesc());
			order.setServiceChangerAmountDesc(fullOrder.getServiceChangerAmountDesc());
			order.setTaxAmountDesc(fullOrder.getTaxAmountDesc());
			order.setCashBackAmountDesc(fullOrder.getCashBackAmountDesc());
			order.setTotalCouponDiscountDesc(fullOrder.getTotalCouponDiscountDesc());
			order.setCouponCode(fullOrder.getCouponCode());
			order.setPaymentType(fullOrder.getPaymentType());
			order.setPaidAtDesc(fullOrder.getPaidAtDesc());
			order.setPaymentScreenShotPath(fullOrder.getPaymentScreenShotPath());
			order.setOrderItems(fullOrder.getOrderItems());

			model.addAttribute("order", order);
			model.addAttribute("orderStatusList", OrderStatus.getAll());
			model.addAttribute("paymentStatusList", PaymentStatus.getAll());
			model.addAttribute("shopList", shopService.getAllShops());
			return "pages/orders/detail";
		}

		return "redirect:/orders/" + id + "/details";
	}

	private void commonModel(Model model) {
		model.addAttribute("orderStatusList", OrderStatus.getAll());
		model.addAttribute("paymentStatusList", PaymentStatus.getAll());
	}

	@PostMapping("/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_ORDERS_SEARCH+"')")
	@ResponseBody
	private BaseResponse<SearchResultDTO<OrderDTO>> searchOrder(@RequestBody OrderSearchDTO serchDto) {
		try {
			return BaseResponse.success(orderService.searchOrder(serchDto), "", HttpStatus.OK.value());
		} catch (Exception e) {
			log.error("Error on search order:: {}", ExceptionUtils.getStackTrace(e));
			return BaseResponse.fail(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
		}
	}

}
