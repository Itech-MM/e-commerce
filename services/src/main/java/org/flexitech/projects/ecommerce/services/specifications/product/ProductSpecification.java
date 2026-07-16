package org.flexitech.projects.ecommerce.services.specifications.product;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public class ProductSpecification {

	public static Specification<Product> searchProducts(ProductSearchDTO searchDTO) {
		return (root, query, builder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (CommonValidators.validLong(searchDTO.getExcludeId())) {
				predicates.add(builder.notEqual(root.get("id"), searchDTO.getExcludeId()));
			}

			if (CommonValidators.validString(searchDTO.getName())) {
				String searchTerm = "%" + searchDTO.getName().toLowerCase() + "%";

				Predicate namePredicate = builder.like(builder.lower(root.get("name")), searchTerm);
				Predicate nameMmPredicate = builder.like(builder.lower(root.get("nameMm")), searchTerm);

				predicates.add(builder.or(namePredicate, nameMmPredicate));
			}

			if (CommonValidators.validString(searchDTO.getCode())) {
				predicates.add(builder.equal(builder.lower(root.get("code")), searchDTO.getCode().toLowerCase()));
			}

			if (CommonValidators.validLong(searchDTO.getBrandId())) {
				Join<Object, Object> brandJoin = root.join("brand", JoinType.LEFT);
				predicates.add(builder.equal(brandJoin.get("id"), searchDTO.getBrandId()));
			}

			if (CommonValidators.validLong(searchDTO.getProductCategoryId())) {
				Join<Object, Object> categoryJoin = root.join("productCategory", JoinType.LEFT);
				predicates.add(builder.equal(categoryJoin.get("id"), searchDTO.getProductCategoryId()));
			}

			if (CommonValidators.validLong(searchDTO.getProductTypeId())) {
				Join<Object, Object> typeJoin = root.join("productType", JoinType.LEFT);
				predicates.add(builder.equal(typeJoin.get("id"), searchDTO.getProductTypeId()));
			}

			if (searchDTO.getStatus() != null) {
				predicates.add(builder.equal(root.get("status"), searchDTO.getStatus()));
			}

			if (searchDTO.getBrandIds() != null && !searchDTO.getBrandIds().isEmpty()) {
				predicates.add(root.get("brand").get("id").in(searchDTO.getBrandIds()));
			}

			if (searchDTO.getCategoryIds() != null && !searchDTO.getCategoryIds().isEmpty()) {
				predicates.add(root.get("productCategory").get("id").in(searchDTO.getCategoryIds()));
			}

			if (searchDTO.getMinPrice() != null) {
				predicates.add(builder.greaterThanOrEqualTo(root.get("price"), searchDTO.getMinPrice()));
			}
			if (searchDTO.getMaxPrice() != null) {
				predicates.add(builder.lessThanOrEqualTo(root.get("price"), searchDTO.getMaxPrice()));
			}
			
			if (searchDTO.isExcludeZeroItem()) {
			    Subquery<Long> itemSubquery = query.subquery(Long.class);
			    Root<Item> itemRoot = itemSubquery.from(Item.class);
			    itemSubquery.select(itemRoot.get("id"));

			    Predicate belongsToProduct = builder.equal(itemRoot.get("product"), root);
			    Predicate isActive = builder.equal(itemRoot.get("status"), ActiveStatus.ACTIVE.getCode());

			    itemSubquery.where(builder.and(belongsToProduct, isActive));

			    predicates.add(builder.exists(itemSubquery));
			}

			return builder.and(predicates.toArray(new Predicate[0]));
		};
	}
}
