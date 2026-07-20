package org.flexitech.projects.ecommerce.services.notification;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.notification.CustomerNotificationDTO;
import org.flexitech.projects.ecommerce.dto.notification.NotificationSearchDTO;

public interface CustomerNotificationService {
	CustomerNotificationDTO manageNotification(CustomerNotificationDTO dto, Long customerId) throws Exception;
	List<CustomerNotificationDTO> getLatestNotification(Integer limit, Long customerId);
	void deleteNotification(Long id, Long customerId) throws Exception;
	Integer countUnread(Long customerId);
	void markAsRead(Long id) throws Exception;
	void markAsReadByOrderCode(String orderCode, Long id);
	CustomerNotificationDTO getNotificationByTargetId(Long targetId);
	SearchResultDTO<CustomerNotificationDTO> searchNotification(NotificationSearchDTO searchDTO);
}
