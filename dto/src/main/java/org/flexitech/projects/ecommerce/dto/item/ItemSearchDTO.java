package org.flexitech.projects.ecommerce.dto.item;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ItemSearchDTO extends CommonSearchDTO {
	private String name;
	private String code;
	private Long productId;
	private Integer newArrivalStatus;
	private Integer popularStatus;
	private Integer promotionStatus;
	private Integer status;
	private Long colorId;
	private Long productCategoryId;
	private Integer excludePromotionItem;
	
}
