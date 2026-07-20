package org.flexitech.projects.ecommerce.website.controllers.notification;

import java.security.Principal;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.notification.CustomerNotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/customer-api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {
	
	private final CustomerNotificationService customerNotificationService;
	private final CustomerAuthenticationService authenticationService;
	
	@PostMapping("/{id}/read")
	public ResponseEntity<?> markAsRead(@PathVariable Long id) {
	    try {
			customerNotificationService.markAsRead(id);
		} catch (Exception e) {
			log.error("Error on read noti:: {}", ExceptionUtils.getStackTrace(e));
		}
	    return ResponseEntity.ok().build();
	}

	@PostMapping("/read-by-order")
	public ResponseEntity<?> markAsReadByOrderCode(@RequestParam String orderCode, Principal principal) {
	    CustomerDTO customer = authenticationService.getLoggedCustomer();
	    if (customer == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	    }
	    customerNotificationService.markAsReadByOrderCode(orderCode, customer.getId());
	    return ResponseEntity.ok().build();
	}

	@GetMapping("/unread-count")
	public ResponseEntity<Map<String, Integer>> getUnreadCount(Principal principal) {
	    CustomerDTO customer = authenticationService.getLoggedCustomer();
	    int count = customer != null ? customerNotificationService.countUnread(customer.getId()) : 0;
	    return ResponseEntity.ok(Map.of("count", count));
	}

}
