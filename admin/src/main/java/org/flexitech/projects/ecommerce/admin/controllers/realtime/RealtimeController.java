package org.flexitech.projects.ecommerce.admin.controllers.realtime;

import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.order.RealtimeOrderDTO;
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

	@PostMapping("/new-order")
	public BaseResponse<String> receviedNewOrder(@RequestBody RealtimeOrderDTO dto) {
		messagingTemplate.convertAndSend("/topic/orders", dto);
		return BaseResponse.success("Success", "Success", HttpStatus.OK.value());
	}

}
