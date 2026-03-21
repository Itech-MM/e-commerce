package org.flexitech.projects.ecommerce.services.customer_address;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.customer_address.CustomerAddressDTO;

public interface CustomerAddressService {
	CustomerAddressDTO manageAddress(CustomerAddressDTO dto, Long customerId) throws Exception;
    void deleteAddress(Long id) throws Exception;
    CustomerAddressDTO getAddressById(Long id) throws Exception;
    List<CustomerAddressDTO> getAddressesByCustomer(Long customerId);
    CustomerAddressDTO setDefaultAddress(Long id, Long customerId);
    CustomerAddressDTO getDefaultAddressByCustomer(Long customerId) throws Exception;
    
    Long countCustomerAddressByCustomer(Long customerId);
}
