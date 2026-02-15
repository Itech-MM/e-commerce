package org.flexitech.projects.ecommerce.dto.zone;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.zone.Zone;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ZoneDTO extends CommonDTO {
	@NotBlank
	private String name;
	@NotBlank
	private String code;

	private Integer status;
	private String statusDesc;

	@Min(0)
	private BigDecimal deliveryFee;
	private String deliveryFeeDesc;
	
	public ZoneDTO(Zone z) {
		super(z);
		this.name = z.getName();
		this.code = z.getCode();
		this.status = z.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		this.deliveryFee = z.getDeliveryFee();
		this.deliveryFeeDesc = CommonUtils.formatNumber(deliveryFee);
	}

}
