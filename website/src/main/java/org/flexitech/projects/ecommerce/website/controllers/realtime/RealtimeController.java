package org.flexitech.projects.ecommerce.website.controllers.realtime;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.notification.CustomerNotificationDTO;
import org.flexitech.projects.ecommerce.dto.order.RealtimeOrderDTO;
import org.flexitech.projects.ecommerce.services.notification.CustomerNotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/realtime")
@RequiredArgsConstructor
@Slf4j
public class RealtimeController {
	
	private final SimpMessagingTemplate messagingTemplate;
	private final CustomerNotificationService customerNotificationService;

	@PostMapping("/order-change")
	public BaseResponse<String> receviedNewOrder(@RequestBody RealtimeOrderDTO dto) {
		
		CustomerNotificationDTO noti = this.customerNotificationService.getNotificationByTargetId(dto.getOrderId());
		
		if(noti == null) {
			noti = new CustomerNotificationDTO();
			noti.setTitle("Order Update");
			noti.setDescription(String.format("Order #%s status changed to %s.", dto.getCode(), dto.getStatus()));
			noti.setIconImage("fas fa-bell");
			noti.setTargetId(dto.getOrderId());
			noti.setRefCode(dto.getCode());
			noti.setReadStatus(0);
			noti.setCustomerId(dto.getCustomerId());
		}else {
			noti.setDescription(String.format("Order #%s status changed to %s.", dto.getCode(), dto.getStatus()));
			noti.setReadStatus(0);
		}

		try {
			CustomerNotificationDTO saved = customerNotificationService.manageNotification(noti, dto.getCustomerId());
			dto.setNotificationId(saved.getId());
		} catch (Exception e) {
			log.error("Error on saving notification:: {}", ExceptionUtils.getStackTrace(e));
		}
		
		messagingTemplate.convertAndSend("/topic/orders/" + dto.getCustomerId(), dto);
		return BaseResponse.success("Success", "Success", HttpStatus.OK.value());
	}
	
}
