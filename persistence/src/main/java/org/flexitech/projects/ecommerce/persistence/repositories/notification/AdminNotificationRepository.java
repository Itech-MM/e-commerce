package org.flexitech.projects.ecommerce.persistence.repositories.notification;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.notification.AdminNotification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminNotificationRepository extends JpaRepository<AdminNotification, Long>{

	List<AdminNotification> findTopNByOrderByCreatedTimeDesc(Pageable pageable);

	Integer countByReadStatus(int readStatus);

}
