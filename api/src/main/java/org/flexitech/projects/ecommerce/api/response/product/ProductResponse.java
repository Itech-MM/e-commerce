package org.flexitech.projects.ecommerce.api.response.product;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.dto.product.ProductDTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ProductResponse {
	private Long id; // for update
	private String name;
	@JsonProperty("name_mm")
	private String nameMm;
	private String code;
	private String description;
	private BigDecimal price;
	@JsonProperty("price_desc")
	private String priceDesc;
	@JsonProperty("product_image")
	private String productImage;
	private Integer sequence;
	private Integer status;

	private String specification;

	public ProductResponse copyFormDTO(ProductDTO dto) {
		id = dto.getId();
		name = dto.getName();
		nameMm = dto.getNameMm();
		code = dto.getCode();
		description = dto.getDescription();
		price = dto.getPrice();
		priceDesc = dto.getPriceDesc();
		productImage = dto.getProductImage();
		sequence = dto.getSequence();
		status = dto.getStatus();
		specification = dto.getSpecification();
		return this;
	}

}
