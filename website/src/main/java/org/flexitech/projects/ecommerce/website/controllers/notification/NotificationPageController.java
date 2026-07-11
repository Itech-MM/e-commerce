package org.flexitech.projects.ecommerce.website.controllers.notification;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.order.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/customer-page/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationPageController {
	private final OrderService orderService;
	private final CustomerAuthenticationService authenticationService;
	
	@GetMapping("/list")
	public String customerNotiList(Model model) {
		model.addAttribute("searchDTO", new OrderSearchDTO());
		return "pages/notifications/list";
	}
	
	@PostMapping("/search")
	@ResponseBody
	public BaseResponse<SearchResultDTO<OrderDTO>> searchCustomerOrder(@RequestBody OrderSearchDTO searchDTO){
		searchDTO.setCustomerId(authenticationService.getCurrentCustomerId());
		return BaseResponse.success(orderService.searchOrder(searchDTO), "", HttpStatus.OK.value());
	}
}
