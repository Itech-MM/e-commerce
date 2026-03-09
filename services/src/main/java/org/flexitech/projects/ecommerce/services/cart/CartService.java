package org.flexitech.projects.ecommerce.services.cart;

import java.util.List;

import org.flexitech.projects.ecommerce.commons.exceptions.CustomerNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.ItemNotFoundException;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.cart.CartRequestDTO;

public interface CartService {
	List<CartDTO> getActiveCustomerCart(Long customerId);
	CartDTO manageCart(CartRequestDTO request, Long customerId) throws ItemNotFoundException, CustomerNotFoundException;
	Integer countCartByCustomer(Long customerId);
}
