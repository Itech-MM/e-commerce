package org.flexitech.projects.ecommerce.dto.shop;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ShopItemBulkUpdateDTO {
	@NotEmpty
	private List<ShopItemDTO> items;
	@NotNull
	private Long shopId;
}
