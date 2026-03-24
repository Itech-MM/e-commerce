package org.flexitech.projects.ecommerce.services.specifications.payment;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class PaymentTypeSpecification {
	public static Specification<PaymentType> withSearchCriteria(PaymentTypeSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getName())) {
				predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
						"%" + searchDTO.getName().toLowerCase() + "%"));
			}

			if (CommonValidators.validInteger(searchDTO.getCode())) {
				predicates.add(criteriaBuilder.equal(root.get("code"), searchDTO.getCode()));
			}

			if (CommonValidators.validInteger(searchDTO.getStatus())) {
				predicates.add(criteriaBuilder.equal(root.get("status"), searchDTO.getStatus()));
			}

			if (CommonValidators.validInteger(searchDTO.getOnlineStatus())) {
				predicates.add(criteriaBuilder.equal(root.get("onlineStatus"), searchDTO.getOnlineStatus()));
			}

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}
}
