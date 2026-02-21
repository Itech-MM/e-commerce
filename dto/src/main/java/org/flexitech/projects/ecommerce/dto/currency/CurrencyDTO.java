package org.flexitech.projects.ecommerce.dto.currency;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class CurrencyDTO extends CommonDTO{
	private String name;
	private String code;
	private String suffix;
	private BigDecimal rate = BigDecimal.ZERO;
	private String rateDesc;
	private Integer status;
	private String statusDesc;
	private boolean defaultCurrencyStatus;
	private String defaultCurrencyStatusDesc;
	
	public CurrencyDTO(Currency c) {
		super(c);
		this.name = c.getName();
		this.code = c.getCode();
		this.suffix = c.getSuffix();
		this.rate = c.getRate();
		this.rateDesc = CommonUtils.formatNumber(rate);
		this.status = c.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		this.defaultCurrencyStatus = ActiveStatus.ACTIVE.getCode().equals(c.getDefaultCurrencyStatus());
		this.defaultCurrencyStatusDesc = defaultCurrencyStatus ? "Default":"";
	}
}
