package org.flexitech.projects.ecommerce.dto.city;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CitySearchDTO extends CommonSearchDTO{
	private String name;
	private String code;
	private Integer status;
	private Long stateId;
}
