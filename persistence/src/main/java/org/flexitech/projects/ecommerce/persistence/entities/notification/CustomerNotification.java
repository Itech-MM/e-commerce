package org.flexitech.projects.ecommerce.persistence.entities.notification;

import java.util.Date;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.CUSTOMER_NOTIFICATION_TBL)
public class CustomerNotification extends BasedEntity{

	private String title;
	@Column(name = "icon_image")
	private String iconImage;
	private String description;
	
	@Column(name = "received_date")
	private Date receivedDate;
	
	@Column(name = "target_id")
	private Long targetId;
	
	@Column(name = "ref_code")
	private String refCode;
	
	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;
	

	@Column(name = "read_status")
	private Integer readStatus;
}