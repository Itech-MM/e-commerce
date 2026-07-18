package org.flexitech.projects.ecommerce.dto.promotion;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class PromotionSearchDTO extends CommonSearchDTO{
	private String name;
	private String startTime;
	private String endTime;
	private Integer promotionStatus;
	private Integer onlyActivePromotionStatus;
}
