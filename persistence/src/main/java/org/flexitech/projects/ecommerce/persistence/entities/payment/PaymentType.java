package org.flexitech.projects.ecommerce.persistence.entities.payment;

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
@Table(name = TableNames.PAYMENT_TYPE_TBL)
public class PaymentType extends BasedEntity{
	private String name;
	private Integer code;
	private String logo;
	@Column(name = "online_status")
	private Integer onlineStatus;
	private Integer status;
	@Column(columnDefinition = "TEXT")
	private String description;
	@Column(columnDefinition = "TEXT")
	private String instruction;
	private Integer sequence;
	@Column(name = "phone_number")
	private String phoneNumber;
	@Column(name = "account_number")
	private String accountNumber;
	@Column(name = "qr_image")
	private String qrImage;
}
