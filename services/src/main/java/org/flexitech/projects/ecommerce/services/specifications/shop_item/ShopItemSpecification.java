package org.flexitech.projects.ecommerce.services.specifications.shop_item;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class ShopItemSpecification {
	public static Specification<ShopItem> withSearchCriteria(ShopItemSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (searchDTO != null) {
				if (CommonValidators.validLong(searchDTO.getShopId())) {
					predicates.add(criteriaBuilder.equal(root.get("shop").get("id"), searchDTO.getShopId()));
				}

				if (CommonValidators.validLong(searchDTO.getProductId())) {
					predicates.add(
							criteriaBuilder.equal(root.get("item").get("product").get("id"), searchDTO.getProductId()));
				}

				if (CommonValidators.validInteger(searchDTO.getStatus())) {
					predicates.add(criteriaBuilder.equal(root.get("status"), searchDTO.getStatus()));
				}

				if (CommonValidators.validString(searchDTO.getSearchTerm())) {
					String term = "%" + searchDTO.getSearchTerm().toLowerCase() + "%";
					Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("item").get("name")),
							term);
					Predicate codePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("item").get("code")),
							term);
					Predicate nameMmPredicate = criteriaBuilder
							.like(criteriaBuilder.lower(root.get("item").get("nameMm")), term);
					Predicate searchTermPredicate = criteriaBuilder.or(namePredicate, codePredicate, nameMmPredicate);
					predicates.add(searchTermPredicate);
				}
			}

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}
	
	public static Specification<ShopItem> hasItemWithMinQuantity(Long itemId, Integer requiredQty) {
        return (root, query, cb) -> cb.and(
            cb.equal(root.get("item").get("id"), itemId),
            cb.greaterThanOrEqualTo(root.get("quantity"), requiredQty),
            cb.equal(root.get("status"), 1)
        );
    }
}
