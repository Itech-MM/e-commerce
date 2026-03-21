package org.flexitech.projects.ecommerce.dto.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartRequestDTO {
	@NotNull
	private Long itemId;
	@Min(1)
	private Integer quantity;
	private Long shopId;
}
