package org.flexitech.projects.ecommerce.services.specifications.city;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.city.CitySearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class CitySpecification {
	public static Specification<City> searchCity(CitySearchDTO searchDTO) {
		return (root, query, builder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getName())) {
				predicates.add(
						builder.like(builder.lower(root.get("name")), "%" + searchDTO.getName().toLowerCase() + "%"));
			}

			if (CommonValidators.validString(searchDTO.getCode())) {
				predicates.add(builder.equal(builder.lower(root.get("code")), searchDTO.getCode().toLowerCase()));
			}
			if (CommonValidators.validLong(searchDTO.getStateId())) {
				Join<Object, Object> stateJoin = root.join("state", JoinType.LEFT);
				predicates.add(builder.equal(stateJoin.get("id"), searchDTO.getStateId()));
			}
			
			if (searchDTO.getStatus() != null) {
				predicates.add(builder.equal(root.get("status"), searchDTO.getStatus()));
			}

			return builder.and(predicates.toArray(new Predicate[0]));
		};

	}
}
