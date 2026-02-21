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
	
	@ManyToOne
	@JoinColumn(name = "currency_id")
	private Currency currency;
	
}
