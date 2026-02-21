package org.flexitech.projects.ecommerce.persistence.entities.currency;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.CURRENCY_TBL)
public class Currency extends BasedEntity {

	private String name;
	private String code;
	private String suffix;
	private BigDecimal rate;
	private Integer status;
	@Column(name = "default_currency_status")
	private Integer defaultCurrencyStatus;

}
