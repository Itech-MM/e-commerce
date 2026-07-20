package org.flexitech.projects.ecommerce.services.specifications.notification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.notification.NotificationSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.notification.CustomerNotification;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class NotificationSpecification {

	public static Specification<CustomerNotification> withSearchCriteria(NotificationSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getStartDate())) {
				Date startDate = DateUtils.stringToDate(searchDTO.getStartDate(),
						CommonConstants.STANDARD_DB_DATE_FORMAT);
				predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("receivedDate"), startDate));
			}

			if (CommonValidators.validString(searchDTO.getEndDate())) {
				Date endDate = DateUtils.stringToDate(searchDTO.getEndDate(), CommonConstants.STANDARD_DB_DATE_FORMAT);
				predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("receivedDate"), endDate));
			}

			if (CommonValidators.validLong(searchDTO.getCustomerId())) {
				Join<Object, Object> customerJoin = root.join("customer", JoinType.LEFT);

				if (CommonValidators.validLong(searchDTO.getCustomerId()))
					predicates.add(criteriaBuilder.equal(customerJoin.get("id"), searchDTO.getCustomerId()));			
			}
	
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}

}
