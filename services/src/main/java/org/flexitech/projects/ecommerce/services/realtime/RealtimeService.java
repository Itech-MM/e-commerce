package org.flexitech.projects.ecommerce.services.realtime;

import org.flexitech.projects.ecommerce.dto.order.OrderDTO;

public interface RealtimeService {
	void sendOrderConfirmNoti(OrderDTO order);
	void sendOrderStatusUpdateNoti(OrderDTO order);
}
