package org.flexitech.projects.ecommerce.dto.notification;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.persistence.entities.notification.CustomerNotification;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CustomerNotificationDTO extends CommonDTO {
    private String title;
    private String iconImage;
    private String description;
    private Long targetId;
    private String refCode;
    private CustomerDTO customer;
    private Long customerId;
    private Integer readStatus;
    private String receivedDate;

    public CustomerNotificationDTO(CustomerNotification c) {
        super(c);
        if (c != null) {
            this.title = c.getTitle();
            this.iconImage = c.getIconImage();
            this.description = c.getDescription();
            this.targetId = c.getTargetId();
            this.refCode = c.getRefCode();
            this.customerId = c.getCustomer() != null ? c.getCustomer().getId() : null;
            if (c.getCustomer() != null) {
                this.customer = new CustomerDTO(c.getCustomer());
            }
            this.readStatus = c.getReadStatus();
            if(c.getReceivedDate() != null)
				this.receivedDate = DateUtils.getRelativeTime(c.getReceivedDate(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
        }
    }
}