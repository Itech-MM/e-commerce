package org.flexitech.projects.ecommerce.persistence.repositories.notification;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.notification.CustomerNotification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerNotificationRepository extends JpaRepository<CustomerNotification, Long>, JpaSpecificationExecutor<CustomerNotification>{

	List<CustomerNotification> findByCustomerIdOrderByCreatedTimeDesc(Long customerId, Pageable pageable);

	Integer countByCustomerIdAndReadStatus(Long customerId, int readStatus);

	List<CustomerNotification> findByRefCodeAndCustomerId(String refCode, Long customerId);
	
	Optional<CustomerNotification> findByTargetId(Long targetId);
}
