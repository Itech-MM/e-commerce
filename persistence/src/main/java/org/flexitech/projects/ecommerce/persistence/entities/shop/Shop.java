package org.flexitech.projects.ecommerce.persistence.entities.shop;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.SHOP_TBL)
public class Shop extends BasedEntity{

	private String name;
	@Column(name = "display_name")
	private String displayName;
	private String address;
	@Column(name = "contact_phone")
	private String contactPhone;
	@Column(name = "contact_person")
	private String contactPerson;
	private String contactEmail;
	private String mapUrl;
	private String logo;
	
	@Column(name = "detail_image1")
	private String detailImage1;
	@Column(name = "detail_image2")
	private String detailImage2;
	@Column(name = "detail_image3")
	private String detailImage3;
	
	@Column(name = "default_shop_status")
	private Integer defaultShopStatus;
	
	@Column(name = "facebook_link")
	private String facebookLink;
	
	@Column(name = "instagram_link")
	private String instagramLink;
	
	@Column(name = "tiktok_link")
	private String tiktokLink;
	
	@Column(name = "viber_phone_number")
	private String viberPhoneNumber;
	
	@Column(name = "service_charge_percent")
	private Integer serviceChargePercent;
	
	@Column(name = "tax_amount_percent")
	private Integer taxAmountPercent;
	
	@ManyToOne
	@JoinColumn(name = "currency_id")
	private Currency currency;
	
}
