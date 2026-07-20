package org.flexitech.projects.ecommerce.dto.notification;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NotificationSearchDTO extends CommonSearchDTO {
	private String startDate;
	private String endDate;
	private Long customerId;
}
