package org.flexitech.projects.ecommerce.dto.item;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ItemSearchDTO extends CommonSearchDTO{
	private String name;
}
