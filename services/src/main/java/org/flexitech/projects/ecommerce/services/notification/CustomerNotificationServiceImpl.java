package org.flexitech.projects.ecommerce.services.notification;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.notification.CustomerNotificationDTO;
import org.flexitech.projects.ecommerce.dto.notification.NotificationSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.notification.CustomerNotification;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.notification.CustomerNotificationRepository;
import org.flexitech.projects.ecommerce.services.specifications.notification.NotificationSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerNotificationServiceImpl implements CustomerNotificationService {

    private final CustomerNotificationRepository repository;
    private final CustomerRepository customerRepository;

    @Override
    public CustomerNotificationDTO manageNotification(CustomerNotificationDTO dto, Long customerId) throws Exception {
        Date now = new Date();
        CustomerNotification c;

        if (CommonValidators.validLong(dto.getId())) {
            c = repository.findById(dto.getId())
                    .orElseThrow(() -> new EntityNotFoundException("No notification found!"));
            c.setUpdatedTime(now);
        } else {
            c = new CustomerNotification();
            c.setCreatedTime(now);
            c.setUpdatedTime(now);
            if (!CommonValidators.validLong(customerId)) {
                throw new IllegalArgumentException("Customer ID is required for new notification");
            }
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new EntityNotFoundException("Customer not found"));
            c.setCustomer(customer);
        }

        c.setTitle(dto.getTitle());
        c.setIconImage(dto.getIconImage());
        c.setDescription(dto.getDescription());
        c.setTargetId(dto.getTargetId());
        c.setRefCode(dto.getRefCode());
        if (dto.getReadStatus() != null) {
            c.setReadStatus(dto.getReadStatus());
        }
        c.setReceivedDate(now);
        CustomerNotification saved = repository.save(c);
        return new CustomerNotificationDTO(saved);
    }

    @Override
    public List<CustomerNotificationDTO> getLatestNotification(Integer limit, Long customerId) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        if (!CommonValidators.validLong(customerId)) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        List<CustomerNotification> notifications = repository.findByCustomerIdOrderByCreatedTimeDesc(customerId, PageRequest.of(0, limit));
        return notifications.stream()
                .map(CustomerNotificationDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteNotification(Long id, Long customerId) throws Exception {
        if (!CommonValidators.validLong(id)) {
            throw new IllegalArgumentException("Invalid notification ID");
        }
        if (!CommonValidators.validLong(customerId)) {
            throw new IllegalArgumentException("Invalid customer ID");
        }
        CustomerNotification c = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        if (!c.getCustomer().getId().equals(customerId)) {
            throw new SecurityException("Notification does not belong to the customer");
        }
        repository.delete(c);
    }

    @Override
    public Integer countUnread(Long customerId) {
        if (!CommonValidators.validLong(customerId)) {
            return 0;
        }
        return repository.countByCustomerIdAndReadStatus(customerId, 0);
    }
    
    @Override
    public void markAsRead(Long id) throws Exception {
        CustomerNotification n = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        n.setReadStatus(1);
        repository.save(n);
    }

    @Override
    public void markAsReadByOrderCode(String orderCode, Long customerId) {
        List<CustomerNotification> notifications = repository.findByRefCodeAndCustomerId(orderCode, customerId);
        notifications.forEach(n -> n.setReadStatus(1));
        repository.saveAll(notifications);
    }

	@Override
	public CustomerNotificationDTO getNotificationByTargetId(Long targetId) {
		CustomerNotification noti = this.repository.findByTargetId(targetId)
				.orElse(null);
		return noti == null ? null : new CustomerNotificationDTO(noti);
	}

	@Override
	public SearchResultDTO<CustomerNotificationDTO> searchNotification(NotificationSearchDTO searchDTO) {

		int pageNumber = searchDTO.getPageNo() - 1;
		if (pageNumber < 0)
			pageNumber = 0;

		Pageable pageable = PageRequest.of(pageNumber, searchDTO.getLimit(), Sort.by(Sort.Direction.DESC, "orderDate"));
		Specification<CustomerNotification> spec = NotificationSpecification.withSearchCriteria(searchDTO);

		Page<CustomerNotification> userPage = repository.findAll(spec, pageable);

		return convertToCommonSearchDTO(userPage);
	
	}
	
	private SearchResultDTO<CustomerNotificationDTO> convertToCommonSearchDTO(Page<CustomerNotification> typePage) {
		SearchResultDTO<CustomerNotificationDTO> result = new SearchResultDTO<>();

		result.setPageNo(typePage.getNumber());
		result.setLimit(typePage.getSize());
		result.setTotalPage(typePage.getTotalPages());
		result.setTotalRecords((int) typePage.getTotalElements());
		result.setPageCount(typePage.getNumberOfElements());
		result.setHasNextPage(typePage.hasNext());
		
		return result;
	}
}