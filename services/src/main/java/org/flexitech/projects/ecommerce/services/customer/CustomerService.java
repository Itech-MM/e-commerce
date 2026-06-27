package org.flexitech.projects.ecommerce.services.customer;

import java.util.Optional;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.springframework.validation.BindingResult;

public interface CustomerService {
	CustomerDTO getCustomerById(Long id) throws Exception;
	SearchResultDTO<CustomerDTO> searchCustomer(CustomerSearchDTO searchDTO) throws Exception;
	void validateCustomerDTO(CustomerDTO customerDTO, BindingResult bindingResult);
	CustomerDTO manageCustomer(CustomerDTO dto) throws Exception;
	CustomerDTO registerCustomer(CustomerDTO dto) throws Exception;
	Optional<CustomerDTO> findByEmail(String email);
	Optional<CustomerDTO> findByExternalAuthIdAndExternalAuthProvider(String externalId, String provider);
}
