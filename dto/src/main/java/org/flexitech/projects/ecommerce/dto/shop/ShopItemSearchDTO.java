package org.flexitech.projects.ecommerce.dto.shop;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ShopItemSearchDTO extends CommonSearchDTO{
	private String searchTerm;
	private Long shopId;
	private Long productId;
	private Integer status;
}
