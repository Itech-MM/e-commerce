package org.flexitech.projects.ecommerce.dto.order;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderSearchDTO extends CommonSearchDTO{
	private String startDate;
	private String endDate;
	private String code;
	private Long customerId;
}
