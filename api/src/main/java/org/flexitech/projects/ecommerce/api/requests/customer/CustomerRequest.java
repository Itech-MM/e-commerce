package org.flexitech.projects.ecommerce.api.requests.customer;

import java.sql.Date;

import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class CustomerRequest {

	private String name;

	private String phoneNo;

	private String email;

	private String profileImage;

	private String password;

	private Date dob;
	private Integer status;
	private MultipartFile customerImageFile;

	public CustomerDTO convertToDTO() {
		CustomerDTO dto = new CustomerDTO();
		dto.setName(name);
		dto.setPhoneNo(phoneNo);
		dto.setEmail(email);
		dto.setProfileImage(profileImage);
		dto.setPassword(password);
		return dto;
	}
}
