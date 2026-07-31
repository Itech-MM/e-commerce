package org.flexitech.projects.ecommerce.admin.controllers.advice;

import java.util.Collections;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonEnumObject;
import org.flexitech.projects.ecommerce.commons.enums.MenuGroupCode;
import org.flexitech.projects.ecommerce.dto.menu.MenuDTO;
import org.flexitech.projects.ecommerce.dto.notification.AdminNotificationDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.menu.MenuService;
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
	private final MenuService menuService;
	private final AuthenticationService authenticationService;
	
	@ModelAttribute("menus")
    public List<MenuDTO> addMenusToModel() {
        User user = authenticationService.getLoggedInUser();
        if (user != null) {
            return menuService.getMenuTreeForUser(user.getId());
        }
        return Collections.emptyList();
    }
	
	@ModelAttribute("menuGroupCodeList")
	public List<CommonEnumObject> getMenuGroupCodeList(){
		return MenuGroupCode.getAll();
	}
	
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
