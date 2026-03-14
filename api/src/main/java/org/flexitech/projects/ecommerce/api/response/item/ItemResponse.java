package org.flexitech.projects.ecommerce.api.response.item;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ItemResponse {
	private Long id;
	private String name;
	@JsonProperty("name_mm")
	private String nameMm;
	private String code;
	private Integer quantity;
	private Integer status;
	private String statusDesc;
	private Integer sequence;
	@JsonProperty("original_price")
	private BigDecimal originalPrice;
	@JsonProperty("original_price_desc")
	private String originalPriceDesc;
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

	public ItemResponse copyFormDTO(ItemDTO dto) {
		id = dto.getId();
		name = dto.getName();
		sellPrice = dto.getSellPrice();
		originalPrice = dto.getOriginalPrice();
		quantity=dto.getQuantity();
		status = dto.getStatus();
		statusDesc = dto.getStatusDesc();
		originalPrice= dto.getOriginalPrice();
		originalPriceDesc=dto.getOriginalPriceDesc();
		sellPrice	= dto.getSellPrice();
		sellPriceDesc	= dto.getSellPriceDesc();
		newArrivalStatus= dto.getNewArrivalStatus();
		popularStatus	= dto.getPopularStatus();
		popularStatusDesc	= dto.getPopularStatusDesc();
		promotionStatus	= dto.getPromotionStatus();
		promotionStatusDesc		= dto.getPopularStatusDesc();
		defaultImage	= dto.getDefaultImage();
		image1	= dto.getImage1();
		image2	= dto.getImage2();
		image3	= dto.getImage3();
		image4	= dto.getImage4();
		defaultImageFile	= dto.getDefaultImageFile();
		image1File	= dto.getImage1File();
		image2File	= dto.getImage2File();
		image3File	= dto.getImage3File();
		image4File	= dto.getImage4File();
												
		return this;
	}
}
