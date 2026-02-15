package org.flexitech.projects.ecommerce.services.specifications.banner;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.banner.Banner;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class BannerSpecification {
	public static Specification<Banner> withSearchCriteria(BannerSearchDTO searchDTO) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (CommonValidators.validString(searchDTO.getName())) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")),
                    "%" + searchDTO.getName().toLowerCase() + "%"
                ));
            }
            
            if (CommonValidators.validInteger(searchDTO.getType())) {
                predicates.add(criteriaBuilder.equal(
                    root.get("type"),
                    searchDTO.getType()
                ));
            }
            
            if (CommonValidators.validInteger(searchDTO.getPlatformType())) {
                predicates.add(criteriaBuilder.equal(
                    root.get("platformType"),
                    searchDTO.getPlatformType()
                ));
            }
            
            if(CommonValidators.validInteger(searchDTO.getStatus())) {
            	predicates.add(criteriaBuilder.equal(
                        root.get("status"),
                        searchDTO.getStatus()
                    ));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
