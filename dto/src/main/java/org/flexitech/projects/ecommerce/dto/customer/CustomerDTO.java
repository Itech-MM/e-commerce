package org.flexitech.projects.ecommerce.dto.customer;

import java.util.Date;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.AccountSource;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO extends CommonDTO {

	private String name;

	private String phoneNo;

	private String email;

	private String profileImage;

	private String password;

	@DateTimeFormat(pattern = CommonConstants.STANDARD_DB_DATE_FORMAT)
	private Date dob;
	private Integer status;
    private MultipartFile customerImageFile;
    
	private String externalAuthProvider;
	
	private String externalAuthId;
	
	private String oauthProfileImageUrl;
	
	private boolean allowanceApply = false;
	
	private Integer accountSourceType;
	private String accountSourceTypeDesc;

	public CustomerDTO(Customer c) {
		super(c);
		this.name = c.getName();
		this.phoneNo = c.getPhoneNo();
		this.email = c.getEmail();
		this.profileImage = c.getProfileImage();
		this.password = c.getPassword();
		this.dob = c.getDob();
		this.status = c.getStatus();
		this.externalAuthId = c.getExternalAuthId();
		this.externalAuthProvider = c.getExternalAuthProvider();
		this.accountSourceType = c.getAccountSourceType();
		this.accountSourceTypeDesc = AccountSource.getDescByCode(accountSourceType);
		
	}

}
