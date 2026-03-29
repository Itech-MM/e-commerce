package org.flexitech.projects.ecommerce.services.notification;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.dto.notification.AdminNotificationDTO;
import org.flexitech.projects.ecommerce.persistence.entities.notification.AdminNotification;
import org.flexitech.projects.ecommerce.persistence.repositories.notification.AdminNotificationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminNotificationServiceImpl implements AdminNotificationService {

	private final AdminNotificationRepository repository;

	@Override
	public AdminNotificationDTO manageNotification(AdminNotificationDTO dto) throws Exception {
		Date now = new Date();
		AdminNotification a;

		if (CommonValidators.validLong(dto.getId())) {
			a = repository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("No notification found!"));
			a.setUpdatedTime(now);
		} else {
			a = new AdminNotification();
			a.setCreatedTime(now);
			a.setUpdatedTime(now);
		}

		a.setTitle(dto.getTitle());
		a.setIconImage(dto.getIconImage());
		a.setDescription(dto.getDescription());
		a.setTargetId(dto.getTargetId());
		a.setRefCode(dto.getRefCode());
		a.setReadStatus(dto.getReadStatus());
		a.setReceivedDate(now);

		AdminNotification saved = repository.save(a);
		return new AdminNotificationDTO(saved);
	}

	@Override
	public List<AdminNotificationDTO> getLatestNotification(Integer limit) {
		if (limit == null || limit <= 0) {
			limit = 10;
		}
		Pageable page = PageRequest.of(0, limit);
		List<AdminNotification> notifications = repository.findTopNByOrderByCreatedTimeDesc(page);
		return notifications.stream().map(AdminNotificationDTO::new).collect(Collectors.toList());
	}

	@Override
	public void deleteNotification(Long id) throws Exception {
		if (!CommonValidators.validLong(id)) {
			throw new IllegalArgumentException("Invalid notification ID");
		}
		AdminNotification a = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Notification not found"));
		repository.delete(a);
	}

	@Override
	public Integer countUnread() {
	    return repository.countByReadStatus(0);
	}

	@Override
	public void markAsRead(Long id) throws Exception {
	    AdminNotification notif = repository.findById(id)
	        .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
	    notif.setReadStatus(1);
	    repository.save(notif);
	}
}