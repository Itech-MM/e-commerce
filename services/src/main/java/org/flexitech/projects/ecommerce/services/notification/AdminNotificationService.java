package org.flexitech.projects.ecommerce.services.notification;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.notification.AdminNotificationDTO;

public interface AdminNotificationService {
	AdminNotificationDTO manageNotification(AdminNotificationDTO dto) throws Exception;
	List<AdminNotificationDTO> getLatestNotification(Integer limit);
	void deleteNotification(Long id) throws Exception;
	Integer countUnread();
	void markAsRead(Long id) throws Exception;
}
