package org.flexitech.projects.ecommerce.api.response.customer;

import java.util.Date;

import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerResponse {
	private Long id;
	private String name;

	private String phoneNo;

	private String email;

	private String profileImage;

	 @JsonIgnore
	private String password;

	private Date dob;
	private Integer status;
    private MultipartFile customerImageFile;
    public CustomerResponse copyFormDTO(CustomerDTO dto) {
    	id = dto.getId();
    	name=dto.getName();
    	phoneNo=dto.getPhoneNo();
    	email = dto.getEmail();
    	profileImage=dto.getProfileImage();
		password = dto.getPassword();
		dob=dto.getDob();
		status=dto.getStatus();
		customerImageFile=dto.getCustomerImageFile();
    	return this;
    }
}
