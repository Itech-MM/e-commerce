package org.flexitech.projects.ecommerce.admin.controllers.advice;

import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.dto.notification.AdminNotificationDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.services.notification.AdminNotificationService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {
	private final ShopService shopService;
	private final AdminNotificationService adminNotificationService;
	
	@ModelAttribute("shop")
    public ShopDTO getCurrentShop() {
        return shopService.getCurrentShop();
    }
	
	@ModelAttribute("notifications")
	public List<AdminNotificationDTO> getLatestNotifications(){
		return adminNotificationService.getLatestNotification(CommonConstants.ROW_PER_PAGE);
	}
	
	@ModelAttribute("unreadNotificationsCount")
	public Integer getUnreadNotificationsCount() {
	    return adminNotificationService.countUnread();
	}
}
