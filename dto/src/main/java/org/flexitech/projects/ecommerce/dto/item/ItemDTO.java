package org.flexitech.projects.ecommerce.dto.item;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.color.ColorTemplateDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateItemDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemDTO extends CommonDTO {

	@NotBlank
	private String name;
	@NotBlank
	private String nameMm;
	@NotBlank
	private String code;
	@NotNull
	private Integer quantity;
	@NotNull
	private Integer status;
	private String statusDesc;
	@NotNull
	@Min(1)
	private Integer sequence;
	@NotNull
	private BigDecimal originalPrice;
	private String originalPriceDesc;
	@NotNull
	private BigDecimal sellPrice;
	private String sellPriceDesc;

	private Integer newArrivalStatus;
	private String newArrivalStatusDesc;
	private Integer popularStatus;
	private String popularStatusDesc;
	private Integer promotionStatus;
	private String promotionStatusDesc;

	private String defaultImage;
	private String image1;
	private String image2;
	private String image3;
	private String image4;

	@NotNull
	private MultipartFile defaultImageFile;
	private MultipartFile image1File;
	private MultipartFile image2File;
	private MultipartFile image3File;
	private MultipartFile image4File;

	private ProductDTO productDTO;
	private Long productId;

	private ColorTemplateDTO colorTemplateDTO;
	private Long colorTemplateId;

	private SizeTemplateItemDTO sizeTemplateItemDTO;
	private Long sizeTemplateItemId;
	
	private Long brandId;
	private String brandName;
	private String brandNameMm;
	private String brandLogo;
	
	private boolean hasPromotion;
	private String promotionLabel;
	private Integer discountPercent;
	private BigDecimal discountAmount;
	private String discountAmountDesc;
	private Integer rewardType;
	private String freeGiftSku;
	private Integer freeGiftQuantity;

	public ItemDTO(Item item) {
		super(item);

		if (item == null) {
			return;
		}

		this.name = item.getName();
		this.nameMm = item.getNameMm();
		this.code = item.getCode();
		this.quantity = item.getQuantity();
		this.status = item.getStatus();
		this.sequence = item.getSequence();

		this.originalPrice = item.getOriginalPrice();
		this.sellPrice = item.getSellPrice();

		this.originalPriceDesc = CommonUtils.formatNumber(originalPrice);
		this.sellPriceDesc = CommonUtils.formatNumber(sellPrice);

		this.newArrivalStatus = item.getNewArrivalStatus();
		this.popularStatus = item.getPopularStatus();
		this.promotionStatus = item.getPromotionStatus();

		this.statusDesc = ActiveStatus.getDescByCode(status);
		this.newArrivalStatusDesc = mapFlagDesc(newArrivalStatus, "New Arrival");
		this.popularStatusDesc = mapFlagDesc(popularStatus, "Popular");
		this.promotionStatusDesc = mapFlagDesc(promotionStatus, "Promotion");

		this.defaultImage = item.getDefaultImage();
		this.image1 = item.getImage1();
		this.image2 = item.getImage2();
		this.image3 = item.getImage3();
		this.image4 = item.getImage4();

		if (item.getProduct() != null) {
			this.productDTO = new ProductDTO(item.getProduct());
			this.productId = item.getProduct().getId();
			if(item.getProduct().getBrand() != null) {
				this.brandId = item.getProduct().getBrand().getId();
				this.brandName = item.getProduct().getBrand().getName();
				this.brandLogo = item.getProduct().getBrand().getLogoImage();
				this.brandNameMm = item.getProduct().getBrand().getNameMM();
			}
		}

		if (item.getColor() != null) {
			this.colorTemplateDTO = new ColorTemplateDTO(item.getColor());
			this.colorTemplateId = item.getColor().getId();
		}

		if (item.getSize() != null) {
			this.sizeTemplateItemDTO = new SizeTemplateItemDTO(item.getSize());
			this.sizeTemplateItemId = item.getSize().getId();
		}
	}

	private String mapFlagDesc(Integer flag, String label) {
		if (flag == null)
			return null;
		return flag == 1 ? label + "" : label + " Disabled";
	}
}
