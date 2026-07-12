package org.flexitech.projects.ecommerce.services.specifications.promotion;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class PromotionItemSpecification {

	public static Specification<PromotionItem> withSearchCriteria(PromotionItemSearchDTO searchDTO) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (searchDTO == null) {
				return criteriaBuilder.conjunction();
			}

			if (CommonValidators.validLong(searchDTO.getPromotionId())) {
				predicates.add(criteriaBuilder.equal(root.get("promotion").get("id"), searchDTO.getPromotionId()));
			}

			if (CommonValidators.validString(searchDTO.getName())) {
				Join<PromotionItem, Item> itemJoin = root.join("item", JoinType.INNER);
				predicates.add(criteriaBuilder.like(criteriaBuilder.lower(itemJoin.get("name")),
						"%" + searchDTO.getName().toLowerCase() + "%"));
			}

			if (CommonValidators.validLong(searchDTO.getCategoryId())) {
				Join<PromotionItem, Item> itemJoin = root.join("item", JoinType.INNER);
				Join<Item, Product> productJoin = itemJoin.join("product", JoinType.INNER);
				Join<Product, ProductCategory> categoryJoin = productJoin.join("productCategory", JoinType.INNER);
				Join<ProductCategory, ProductCategory> parentCategoryJoin = categoryJoin.join("parent", JoinType.LEFT);
				Join<ProductCategory, ProductCategory> grandParentCategoryJoin = parentCategoryJoin.join("parent",
						JoinType.LEFT);

				predicates.add(
						criteriaBuilder.or(criteriaBuilder.equal(categoryJoin.get("id"), searchDTO.getCategoryId()),
								criteriaBuilder.equal(parentCategoryJoin.get("id"), searchDTO.getCategoryId()),
								criteriaBuilder.equal(grandParentCategoryJoin.get("id"), searchDTO.getCategoryId())));
			}

			query.distinct(true);

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}
}