package org.flexitech.projects.ecommerce.services.cart;

import java.math.BigDecimal;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.exceptions.CartItemNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.CustomerNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.ItemNotFoundException;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.cart.CartRequestDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;

public interface CartService {
    List<CartDTO> getActiveCustomerCart(Long customerId);
    List<CartDTO> getActiveCartByIds(List<Long> ids, Long customerId);
    CartDTO manageCart(CartRequestDTO request, Long customerId) throws ItemNotFoundException, CustomerNotFoundException;
    Integer countCartByCustomer(Long customerId);
    CartDTO updateCartItem(Long customerId, Long itemId, Integer newQuantity) throws ItemNotFoundException, CartItemNotFoundException;
    void removeCartItem(Long customerId, Long itemId) throws CartItemNotFoundException;
    BigDecimal getCartTotal(Long customerId);
    
    boolean isCartContainMultipleStore(List<Long> ids, Long customerId);
}
