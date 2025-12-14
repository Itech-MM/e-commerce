package org.flexitech.projects.ecommerce.dto.customer;

import java.sql.Date;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CustomerSearchDTO extends CommonSearchDTO {
	private String name;
	private String phoneNo;
	private String email;

	private String profileImage;

	private String password;
	private Date dob;
	private Integer status;
}
