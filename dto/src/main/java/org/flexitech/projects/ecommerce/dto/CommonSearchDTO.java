package org.flexitech.projects.ecommerce.dto;

import org.flexitech.projects.ecommerce.commons.CommonConstants;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommonSearchDTO {
	private Integer pageNo;
	private Integer limit = CommonConstants.ROW_PER_PAGE;
	private Integer status;
}
