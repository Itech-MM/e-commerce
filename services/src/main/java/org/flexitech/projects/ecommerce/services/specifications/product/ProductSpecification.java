package org.flexitech.projects.ecommerce.services.specifications.product;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class ProductSpecification {

    public static Specification<Product> searchProducts(ProductSearchDTO searchDTO) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (CommonValidators.validLong(searchDTO.getExcludeId())) {
                predicates.add(builder.notEqual(root.get("id"), searchDTO.getExcludeId()));
            }

            if (CommonValidators.validString(searchDTO.getName())) {
                predicates.add(builder.like(
                    builder.lower(root.get("name")),
                    "%" + searchDTO.getName().toLowerCase() + "%"
                ));
            }

            if (CommonValidators.validString(searchDTO.getCode())) {
                predicates.add(builder.equal(
                    builder.lower(root.get("code")),
                    searchDTO.getCode().toLowerCase()
                ));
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

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
