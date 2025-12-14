package org.flexitech.projects.ecommerce.services.customer;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;

public interface CustomerService {
	CustomerDTO getCustomerById(Long id) throws Exception;
	SearchResultDTO<CustomerDTO> searchCustomer(CustomerSearchDTO searchDTO) throws Exception;

}
