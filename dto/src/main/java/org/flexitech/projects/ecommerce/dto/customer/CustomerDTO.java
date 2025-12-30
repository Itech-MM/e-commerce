package org.flexitech.projects.ecommerce.dto.customer;

import java.sql.Date;

import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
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

	private Date dob;
	private Integer status;
    private MultipartFile customerImageFile;

	public CustomerDTO(Customer c) {
		super(c);
		this.name = c.getName();
		this.phoneNo = c.getPhoneNo();
		this.email = c.getEmail();
		this.profileImage = c.getProfileImage();
		this.password = c.getPassword();
		this.dob = c.getDob();
		this.status = c.getStatus();
	}

}
