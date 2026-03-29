package org.flexitech.projects.ecommerce.admin.controllers.notification;

import org.flexitech.projects.ecommerce.services.notification.AdminNotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
	
	private final AdminNotificationService adminNotificationService;
	
	@PostMapping("/{id}/read")
	public ResponseEntity<?> markAsRead(@PathVariable Long id) {
	    try {
	        adminNotificationService.markAsRead(id);
	        return ResponseEntity.ok().build();
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	    }
	}

}
