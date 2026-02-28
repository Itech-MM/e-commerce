package org.flexitech.projects.ecommerce.api.requests.item;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ItemRequest {
	@NotBlank(message = "Name cannot be empty!")
	private String name;
	@NotBlank(message = "NameNmm cannot be empty!")
	@JsonProperty("name_mm")
	private String nameMm;
	@NotBlank(message = "Code cannot be empty!")
	private String code;
	@NotNull(message = "Quantity cannot be empty!")
	private Integer quantity;
	@NotNull(message = "Status cannot be empty!")
	private Integer status;
	private String statusDesc;
	@NotNull(message = "Sequence cannot be empty!")
	@Min(1)
	private Integer sequence;
	@NotNull(message = "Original Price cannot be empty!")
	@JsonProperty("original_price")
	private BigDecimal originalPrice;
	@JsonProperty("original_price_desc")
	private String originalPriceDesc;
	@NotNull(message = "Sell Price cannot be empty!")
	@JsonProperty("sell_price")
	private BigDecimal sellPrice;
	@JsonProperty("sell_price_desc")
	private String sellPriceDesc;

	@JsonProperty("new_arrival_status")
	private Integer newArrivalStatus;
	@JsonProperty("new_arrival_status_desc")
	private String newArrivalStatusDesc;
	@JsonProperty("popular_status")
	private Integer popularStatus;
	@JsonProperty("popular_status_desc")
	private String popularStatusDesc;
	@JsonProperty("promotion_status")
	private Integer promotionStatus;
	@JsonProperty("promotion_status_desc")
	private String promotionStatusDesc;

	@JsonProperty("default_image")
	private String defaultImage;
	private String image1;
	private String image2;
	private String image3;
	private String image4;

	@NotNull
	@JsonProperty("default_image_file")
	private MultipartFile defaultImageFile;
	@JsonProperty("image1_file")
	private MultipartFile image1File;
	@JsonProperty("image2_file")
	private MultipartFile image2File;
	@JsonProperty("image3_file")
	private MultipartFile image3File;
	@JsonProperty("image4_file")
	private MultipartFile image4File;

	private ProductDTO productDTO;
	private Long productId;
	public ItemDTO convertToDTO() {
		ItemDTO dto = new ItemDTO();
		dto.setName(name);
		dto.setSellPrice(sellPrice);
		dto.setOriginalPrice(originalPrice);
		dto.setQuantity(quantity);
		dto.setStatus(status);
		dto.setStatusDesc(statusDesc);
		dto.setProductDTO(productDTO);
		dto.setProductId(productId);
		return dto;
	}
}
