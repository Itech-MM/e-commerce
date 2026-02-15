package org.flexitech.projects.ecommerce.persistence.entities.zone;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = TableNames.ZONE_TBL)
@Getter
@Setter
public class Zone extends BasedEntity{
	private String name;
	private String code;
	private Integer status;
	@Column(name = "delivery_fee")
	private BigDecimal deliveryFee;
}
