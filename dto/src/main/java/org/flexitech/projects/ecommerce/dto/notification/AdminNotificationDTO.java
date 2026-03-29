package org.flexitech.projects.ecommerce.dto.notification;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.notification.AdminNotification;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AdminNotificationDTO extends CommonDTO {
	private String title;
	private String iconImage;
	private String description;
	private Long targetId;
	private String refCode;
	private Integer readStatus;
	private String receivedDate;
	

	public AdminNotificationDTO(AdminNotification a) {
		super(a);
		if (a != null) {
			this.title = a.getTitle();
			this.iconImage = a.getIconImage();
			this.description = a.getDescription();
			this.targetId = a.getTargetId();
			this.refCode = a.getRefCode();
			this.readStatus = a.getReadStatus();
			if(a.getReceivedDate() != null)
				this.receivedDate = DateUtils.getRelativeTime(a.getReceivedDate(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
		}
	}
}