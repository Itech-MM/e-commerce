package org.flexitech.projects.ecommerce.services.specifications.order;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.order.Order;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class OrderSpecification {
	public static Specification<Order> withSearchCriteria(OrderSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getCode())) {
				predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("orderCodeNumber")),
						"%" + searchDTO.getCode().toLowerCase() + "%"));
			}

			if (CommonValidators.validString(searchDTO.getStartDate())) {
				Date startDate = DateUtils.stringToDate(searchDTO.getStartDate(),
						CommonConstants.STANDARD_DB_DATE_FORMAT);
				predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("orderDate"), startDate));
			}

			if (CommonValidators.validString(searchDTO.getEndDate())) {
				Date endDate = DateUtils.stringToDate(searchDTO.getEndDate(), CommonConstants.STANDARD_DB_DATE_FORMAT);
				predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("orderDate"), endDate));
			}

			if (CommonValidators.validLong(searchDTO.getCustomerId())
					|| CommonValidators.validString(searchDTO.getCustomerName())) {
				Join<Object, Object> customerJoin = root.join("customer", JoinType.LEFT);

				if (CommonValidators.validLong(searchDTO.getCustomerId()))
					predicates.add(criteriaBuilder.equal(customerJoin.get("id"), searchDTO.getCustomerId()));

				if (CommonValidators.validString(searchDTO.getCustomerName())) {
					String search = "%" + searchDTO.getCustomerName() + "%";
					Predicate name = criteriaBuilder.like(customerJoin.get("name"), search);
					Predicate email = criteriaBuilder.like(customerJoin.get("email"), search);
					Predicate phone = criteriaBuilder.like(customerJoin.get("phone"), search);
					predicates.add(criteriaBuilder.or(name, email, phone));
				}
			}

			if (CommonValidators.validString(searchDTO.getItemName())) {
				Join<Object, Object> orderItemsJoin = root.join("orderItems", JoinType.INNER);
				Join<Object, Object> itemJoin = orderItemsJoin.join("item", JoinType.INNER);

				String searchPattern = "%" + searchDTO.getItemName().toLowerCase() + "%";

				Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(itemJoin.get("name")),
						searchPattern);
				Predicate codePredicate = criteriaBuilder.like(criteriaBuilder.lower(itemJoin.get("code")),
						searchPattern);

				predicates.add(criteriaBuilder.or(namePredicate, codePredicate));
			}

			if (CommonValidators.validInteger(searchDTO.getOrderStatus())) {
				predicates.add(criteriaBuilder.equal(root.get("orderStatus"), searchDTO.getOrderStatus()));
			}
			if (CommonValidators.validInteger(searchDTO.getPaymentStatus())) {
				predicates.add(criteriaBuilder.equal(root.get("paymentStatus"), searchDTO.getPaymentStatus()));
			}
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}
}
