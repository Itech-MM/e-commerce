package org.flexitech.projects.ecommerce.dto.banner;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.BannerType;
import org.flexitech.projects.ecommerce.commons.enums.PlatformType;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.persistence.entities.banner.Banner;
import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BannerDTO extends CommonDTO {
	private String name;
	private MultipartFile image;
	private String imageUrl;
	private MultipartFile mobileViewImage;
	private String mobileViewImageUrl;
	private Integer type;
	private String typeDesc;

	private Integer platformType;
	private String platformTypeDesc;

	private String link;

	private Integer sequence;

	private ProductDTO product;
	private Long productId;

	public BannerDTO(Banner b) {
		super(b);
		this.name = b.getName();
		this.imageUrl = b.getImageUrl();
		this.mobileViewImageUrl = b.getMobileViewImageUrl();
		this.type = b.getType();
		this.typeDesc = BannerType.getDescByCode(type);
		this.platformType = b.getPlatformType();
		this.platformTypeDesc = PlatformType.getDescByCode(platformType);
		this.link = b.getLink();
		this.sequence = b.getSequence();
		if (CommonValidators.isValidObject(b.getProduct())) {
			this.product = new ProductDTO(b.getProduct());
			this.productId = product.getId();
		}
	}

}
