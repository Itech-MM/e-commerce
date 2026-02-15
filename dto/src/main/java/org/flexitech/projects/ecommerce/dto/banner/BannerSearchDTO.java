package org.flexitech.projects.ecommerce.dto.banner;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BannerSearchDTO extends CommonSearchDTO{
	private String name;
	private Integer type;
	private Integer platformType;
}
