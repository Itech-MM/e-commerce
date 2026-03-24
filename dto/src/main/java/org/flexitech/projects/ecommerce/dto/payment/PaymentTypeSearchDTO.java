package org.flexitech.projects.ecommerce.dto.payment;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentTypeSearchDTO extends CommonSearchDTO{
	private String name;
	private Integer status;
	private Integer code;
	private Integer onlineStatus;
}
