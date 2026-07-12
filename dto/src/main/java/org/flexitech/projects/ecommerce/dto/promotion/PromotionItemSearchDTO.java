package org.flexitech.projects.ecommerce.dto.promotion;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class PromotionItemSearchDTO extends CommonSearchDTO{
	private String name; // item name
	private Long categoryId; // item -> product -> productCategory.id
	private Long promotionId;
}
