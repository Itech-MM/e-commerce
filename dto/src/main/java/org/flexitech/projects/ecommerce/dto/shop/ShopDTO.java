package org.flexitech.projects.ecommerce.dto.shop;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.currency.CurrencyDTO;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ShopDTO extends CommonDTO {
	private String name;
	private String displayName;
	private String address;
	private String contactPhone;
	private String contactPerson;
	private String contactEmail;
	private String mapUrl;
	private String logo;
	
	private String detailImage1;
	private String detailImage2;
	private String detailImage3;

	private Boolean defaultShop;

	private CurrencyDTO currencyDTO;
	private Long currencyId;

	private MultipartFile logoFile;
	
	private MultipartFile detailImage1File;
	private MultipartFile detailImage2File;
	private MultipartFile detailImage3File;

	private String facebookLink;

	private String instagramLink;

	private String tiktokLink;

	private String viberPhoneNumber;
	
	private Integer serviceChargePercent;
	
	private Integer taxAmountPercent;

	public ShopDTO(Shop s) {
		super(s);
		this.name = s.getName();
		this.displayName = s.getDisplayName();
		this.address = s.getAddress();
		this.contactPerson = s.getContactPerson();
		this.contactPhone = s.getContactPhone();
		this.contactEmail = s.getContactEmail();
		this.mapUrl = s.getMapUrl();
		this.logo = s.getLogo();
		
		this.detailImage1 = s.getDetailImage1();
		this.detailImage2 = s.getDetailImage2();
		this.detailImage3 = s.getDetailImage3();

		this.defaultShop = CommonValidators.validInteger(s.getDefaultShopStatus())
				&& ActiveStatus.ACTIVE.getCode().equals(s.getDefaultShopStatus());

		this.facebookLink = s.getFacebookLink();
		this.instagramLink = s.getInstagramLink();
		this.tiktokLink = s.getTiktokLink();
		this.viberPhoneNumber = s.getViberPhoneNumber();
		this.serviceChargePercent = s.getServiceChargePercent();
		this.taxAmountPercent = s.getTaxAmountPercent();
		if (CommonValidators.isValidObject(s.getCurrency())) {
			currencyDTO = new CurrencyDTO(s.getCurrency());
			currencyId = s.getCurrency().getId();
		}

	}
}
