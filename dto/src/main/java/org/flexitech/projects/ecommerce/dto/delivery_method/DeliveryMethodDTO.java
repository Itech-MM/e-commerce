package org.flexitech.projects.ecommerce.dto.delivery_method;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.delivery_method.DeliveryMethod;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DeliveryMethodDTO extends CommonDTO{
	private String name;
	private String code;
	private Integer status;
	private String statusDesc;
	private String iconImage;
	private Boolean orderFee;
	private MultipartFile iconImageFile;
	
	public DeliveryMethodDTO(DeliveryMethod m) {
		super(m);
		
		this.name = m.getName();
		this.code = m.getCode();
		this.status = m.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		this.iconImage = m.getIconImage();
		this.orderFee = CommonValidators.validInteger(m.getOrderFeeStatus()) && ActiveStatus.ACTIVE.getCode().equals(m.getOrderFeeStatus());
	}
	
}
