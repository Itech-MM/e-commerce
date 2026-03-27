package org.flexitech.projects.ecommerce.services.order;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.order.ConfirmOrderRequestDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;
import org.springframework.validation.BindingResult;

public interface OrderService {
	OrderDTO getOrderByCode(String code) throws Exception;
	OrderDTO getOrderById(Long id) throws Exception;
	OrderDTO confirmOrder(ConfirmOrderRequestDTO requestDTO, Long customerId) throws Exception;
	
	void validateOrderBeforeUpdate(OrderDTO dto, BindingResult result);
	
	OrderDTO updateOrder(OrderDTO orderDTO) throws Exception;
	
	SearchResultDTO<OrderDTO> searchOrder(OrderSearchDTO searchDTO);
	
	List<OrderDTO> getRecentOrderByCustomer(Long customerId);
	
	Integer countCustomerOrders(Long customerId);
}
