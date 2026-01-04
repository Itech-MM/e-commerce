package org.flexitech.projects.ecommerce.dto.zone;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ZoneSearchDTO extends CommonSearchDTO{
	private String name;
	private String code;
	private Integer status;
	private Long stateId;
	private Long cityId;
}
