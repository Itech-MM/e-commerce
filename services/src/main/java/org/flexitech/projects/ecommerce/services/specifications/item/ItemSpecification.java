package org.flexitech.projects.ecommerce.services.specifications.item;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public class ItemSpecification {
	public static Specification<Item> searchItems(ItemSearchDTO searchDTO) {
		return (root, query, builder) -> {

			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validString(searchDTO.getName())) {
				predicates.add(
						builder.like(builder.lower(root.get("name")), "%" + searchDTO.getName().toLowerCase() + "%"));
			}

			if (CommonValidators.validString(searchDTO.getCode())) {
				predicates.add(builder.equal(builder.lower(root.get("code")), searchDTO.getCode().toLowerCase()));
			}

			if (CommonValidators.validLong(searchDTO.getProductId())) {
				predicates.add(builder.equal(root.get("product").get("id"), searchDTO.getProductId()));
			}

			if (CommonValidators.validLong(searchDTO.getProductCategoryId())) {
				Join<Object, Object> productJoin = root.join("product", JoinType.INNER);
				Join<Object, Object> categoryJoin = productJoin.join("productCategory", JoinType.INNER);
				Join<Object, Object> parentCategoryJoin = categoryJoin.join("parent", JoinType.LEFT);
				Join<Object, Object> grandParentCategoryJoin = parentCategoryJoin.join("parent", JoinType.LEFT);

				predicates.add(builder.or(
					builder.equal(categoryJoin.get("id"), searchDTO.getProductCategoryId()),
					builder.equal(parentCategoryJoin.get("id"), searchDTO.getProductCategoryId()),
					builder.equal(grandParentCategoryJoin.get("id"), searchDTO.getProductCategoryId())
				));
			}

			if (CommonValidators.validInteger(searchDTO.getNewArrivalStatus())) {
				predicates.add(builder.equal(root.get("newArrivalStatus"), searchDTO.getNewArrivalStatus()));
			}

			if (CommonValidators.validInteger(searchDTO.getPopularStatus())) {
				predicates.add(builder.equal(root.get("popularStatus"), searchDTO.getPopularStatus()));
			}

			if (CommonValidators.validInteger(searchDTO.getPromotionStatus())) {
				predicates.add(builder.equal(root.get("promotionStatus"), searchDTO.getPromotionStatus()));
			}

			if (CommonValidators.validInteger(searchDTO.getStatus())) {
				predicates.add(builder.equal(root.get("status"), searchDTO.getStatus()));
			}

			if (CommonValidators.validLong(searchDTO.getColorId())) {
				Join<Object, Object> colorJoin = root.join("color", JoinType.LEFT);
				predicates.add(builder.equal(colorJoin.get("id"), searchDTO.getColorId()));
			}

			if (CommonValidators.validInteger(searchDTO.getExcludePromotionItem())
					&& ActiveStatus.ACTIVE.getCode().equals(searchDTO.getExcludePromotionItem())) {
				Subquery<Integer> subquery = query.subquery(Integer.class);
				Root<PromotionItem> subRoot = subquery.from(PromotionItem.class);
				subquery.select(builder.literal(1));
				subquery.where(builder.equal(subRoot.get("item"), root));
				predicates.add(builder.not(builder.exists(subquery)));
			}

			return builder.and(predicates.toArray(new Predicate[0]));
		};
	}
}
