package org.flexitech.projects.ecommerce.persistence.entities.customer;
import java.sql.Date;
import java.util.Collection;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.CUSTOMER_TBL)
public class Customer extends BasedEntity implements UserDetails{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7240154455172904562L;
	private String name;
	@Column(name = "phone_no")
	private String phoneNo;
	private String email;
	@Column(name = "profile_image")
	private String profileImage;
	private String password;
	private Date dob;
	private Integer status;
	
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return null;
	}
	@Override
	public String getUsername() {
		return name;
	}

}
