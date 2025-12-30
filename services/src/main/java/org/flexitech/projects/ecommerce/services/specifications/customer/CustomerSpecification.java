package org.flexitech.projects.ecommerce.services.specifications.customer;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class CustomerSpecification {
	public static Specification<Customer> searchCustomer(CustomerSearchDTO searchDTO) {

		/*
		 * if (CommonValidators.validString(searchDTO.getDob())) {} Date dobDate =
		 * searchDTO.getDob(); // returns Date String dateFormat = "yyyy-MM-dd";
		 * 
		 * SimpleDateFormat sdf = new SimpleDateFormat(dateFormat); String dobString =
		 * sdf.format(dobDate);
		 */

		return (root, query, builder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getName())) {
				predicates.add(
						builder.like(builder.lower(root.get("name")), "%" + searchDTO.getName().toLowerCase() + "%"));
			}
			if (CommonValidators.validString(searchDTO.getPhoneNo())) {
				predicates.add(builder.like(builder.lower(root.get("phoneNo")), "%" + searchDTO.getPhoneNo() + "%"));
			}
			if (CommonValidators.validString(searchDTO.getEmail())) {
				predicates.add(
						builder.like(builder.lower(root.get("email")), "%" + searchDTO.getEmail().toLowerCase() + "%"));
			}
			if (CommonValidators.validString(searchDTO.getPassword())) {
				predicates.add(builder.like(builder.lower(root.get("password")), "%" + searchDTO.getPassword() + "%"));
			}
			if (CommonValidators.isValidObject(searchDTO.getDob())) {
				predicates.add(builder.equal(root.get("dob"), searchDTO.getDob()));

			}

			if (CommonValidators.validInteger(searchDTO.getStatus())) {
				predicates.add(builder.equal(root.get("status"), searchDTO.getStatus()));
			}

			return builder.and(predicates.toArray(new Predicate[0]));
		};
	}
}