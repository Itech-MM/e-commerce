package org.flexitech.projects.ecommerce.services.specifications.discount;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.discount.CouponSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.discount.Coupon;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class CouponSpecification {
	public static Specification<Coupon> withSearchCriteria(CouponSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getName())) {
				predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
						"%" + searchDTO.getName().toLowerCase() + "%"));
			}

			if (CommonValidators.validString(searchDTO.getStartDate())) {
				Date startDate = DateUtils.stringToDate(searchDTO.getStartDate(),
						CommonConstants.STANDARD_DB_DATE_FORMAT);
				predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startDate"), startDate));
			}

			if (CommonValidators.validString(searchDTO.getEndDate())) {
				Date endDate = DateUtils.stringToDate(searchDTO.getEndDate(), CommonConstants.STANDARD_DB_DATE_FORMAT);
				predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("endDate"), endDate));
			}

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}
}
