package org.flexitech.projects.ecommerce.dto.payment;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentOnlineStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentTypeCode;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentTypeDTO extends CommonDTO {
	
	@NotNull
	private String name;
	@NotNull
	private Integer code;
	private String codeDesc;
	private String logo;
	@NotNull
	private Integer onlineStatus;
	private String onlineStatusDesc;
	@NotNull
	private Integer status;
	private String statusDesc;
	private String description;
	@NotNull
	private String instruction;
	@NotNull
	private Integer sequence;
	private String phoneNumber;
	private String accountNumber;
	private String qrImage;
	
	private MultipartFile logoFile;
	private MultipartFile qrImageFile;
	
	public PaymentTypeDTO(PaymentType p) {
		super(p);
		this.name = p.getName();
		this.code = p.getCode();
		this.description = p.getDescription();
		this.status = p.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		this.code = p.getCode();
		this.codeDesc = PaymentTypeCode.getDescByCode(code);
		this.onlineStatus = p.getOnlineStatus();
		this.onlineStatusDesc = PaymentOnlineStatus.getDescByCode(onlineStatus);
		this.sequence = p.getSequence();
		this.instruction = p.getInstruction();
		this.phoneNumber = p.getPhoneNumber();
		this.accountNumber = p.getAccountNumber();
		this.logo = p.getLogo();
		this.qrImage = p.getQrImage();
	}
	
}
