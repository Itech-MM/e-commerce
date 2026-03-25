package org.flexitech.projects.ecommerce.dto.discount;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CouponSearchDTO extends CommonSearchDTO{
	private String name;
	private String startDate;
	private String endDate;
}
