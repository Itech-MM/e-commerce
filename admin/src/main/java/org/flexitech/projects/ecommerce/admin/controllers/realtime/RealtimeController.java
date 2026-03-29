package org.flexitech.projects.ecommerce.admin.controllers.realtime;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.notification.AdminNotificationDTO;
import org.flexitech.projects.ecommerce.dto.order.RealtimeOrderDTO;
import org.flexitech.projects.ecommerce.services.notification.AdminNotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/realtime")
public class RealtimeController {
	private final SimpMessagingTemplate messagingTemplate;
	private final AdminNotificationService adminNotificationService;

	@PostMapping("/new-order")
	public BaseResponse<String> receviedNewOrder(@RequestBody RealtimeOrderDTO dto) {
		
		AdminNotificationDTO noti = new AdminNotificationDTO();
		noti.setTitle("New Order");
		noti.setDescription(String.format("Order #%s has been placed", dto.getCode()));
		noti.setIconImage("fas fa-bell");
		noti.setTargetId(dto.getOrderId());
		noti.setRefCode(dto.getCode());
		noti.setReadStatus(0);

		try {
			AdminNotificationDTO saved = adminNotificationService.manageNotification(noti);
			dto.setNotificationId(saved.getId());
		} catch (Exception e) {
			log.error("Error on saving notification:: {}", ExceptionUtils.getStackTrace(e));
		}
		
		messagingTemplate.convertAndSend("/topic/orders", dto);
		return BaseResponse.success("Success", "Success", HttpStatus.OK.value());
	}

}
