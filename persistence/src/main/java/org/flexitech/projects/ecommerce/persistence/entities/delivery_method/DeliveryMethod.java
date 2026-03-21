package org.flexitech.projects.ecommerce.persistence.entities.delivery_method;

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
@Table(name = TableNames.DELIVERY_METHOD_TBL)
public class DeliveryMethod extends BasedEntity{
	
	private String name;
	private String code;
	private Integer status;
	
	@Column(name = "order_fee_status")
	private Integer orderFeeStatus;
	
	@Column(name = "icon_image")
	private String iconImage;
	
}
