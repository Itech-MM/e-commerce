package org.flexitech.projects.ecommerce.services.order;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.order.ConfirmOrderRequestDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;

public interface OrderService {
	OrderDTO getOrderByCode(String code) throws Exception;
	OrderDTO confirmOrder(ConfirmOrderRequestDTO requestDTO, Long customerId) throws Exception;
	
	SearchResultDTO<OrderDTO> searchCustomerOrder(OrderSearchDTO searchDTO);
	
	List<OrderDTO> getRecentOrderByCustomer(Long customerId);
	
	Integer countCustomerOrders(Long customerId);
}
