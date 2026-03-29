package org.flexitech.projects.ecommerce.dto.order;

import java.util.Date;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.OrderStatus;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RealtimeOrderDTO {
	private Long orderId;
	private String code;
    private String status;
    private String orderDateTime;
    private String timestamp;
    private Integer type; // 1 = new, 2 = update, 3 = delete
    private Long customerId;
    private Long notificationId;
    
    public RealtimeOrderDTO(OrderDTO order, Integer type) {
    	this.orderId = order.getId();
    	this.code = order.getOrderCodeNumber();
    	this.status = OrderStatus.getDescByCode(order.getOrderStatus());
    	if(order.getOrderDate() != null) {
    		this.orderDateTime = DateUtils.dateToString(order.getOrderDate(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
    	}
    	this.timestamp = DateUtils.getRelativeTime(new Date(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
    	this.type = type;
    	this.customerId = order.getCustomerId();
    }
}
