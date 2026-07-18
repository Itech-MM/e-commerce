package org.flexitech.projects.ecommerce.services.specifications.promotion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.Promotion;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class PromotionSpecification {
	public static Specification<Promotion> withSearchCriteria(PromotionSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getName())) {
				String searchPattern = "%" + searchDTO.getName().toLowerCase() + "%";
				Predicate nameEnPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
						searchPattern);
				Predicate nameMmPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("nameMm")),
						searchPattern);
				predicates.add(criteriaBuilder.or(nameEnPredicate, nameMmPredicate));
			}

			if (CommonValidators.validString(searchDTO.getStartTime())) {
				Date startDate = DateUtils.stringToDate(searchDTO.getStartTime(),
						CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
				if (startDate != null) {
					predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startTime"), startDate));
				}
			}

			if (CommonValidators.validString(searchDTO.getEndTime())) {
				Date endDate = DateUtils.stringToDate(searchDTO.getEndTime(),
						CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
				if (endDate != null) {
					predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("endTime"), endDate));
				}
			}

			if (CommonValidators.validInteger(searchDTO.getPromotionStatus())) {
				predicates.add(criteriaBuilder.equal(root.get("promotionStatus"), searchDTO.getPromotionStatus()));
			}
			
			if (CommonValidators.validInteger(searchDTO.getOnlyActivePromotionStatus())) {
	            Date now = new Date();
	            
	            predicates.add(criteriaBuilder.equal(root.get("promotionStatus"), ActiveStatus.ACTIVE.getCode()));
	            
	            predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("startTime"), now));
	            
	            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("endTime"), now));
	        }

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}
}
