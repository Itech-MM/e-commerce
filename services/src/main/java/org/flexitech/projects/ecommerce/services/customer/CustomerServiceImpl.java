package org.flexitech.projects.ecommerce.services.customer;

import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.customer.CustomerSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {
	private final CustomerRepository customerRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;

	public CustomerServiceImpl(CustomerRepository customerRepository, ImageUtils imageUtils,
			AuthenticationService authenticationService) {
		super();
		this.imageUtils = imageUtils;
		this.customerRepository = customerRepository;
		this.authenticationService = authenticationService;
	}

	@Override
	public CustomerDTO getCustomerById(Long id) throws Exception {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new Exception("Customer not found with id: " + id));

		return resolvedImagePath(customer);
	}

	@Override
	public SearchResultDTO<CustomerDTO> searchCustomer(CustomerSearchDTO searchDTO) throws Exception {
		Specification<Customer> specification = CustomerSpecification.searchCustomer(searchDTO);
		System.out.println("name spec"+searchDTO.getName()+" "+"email spec "+searchDTO.getEmail()+" "+"password spec "+searchDTO.getPassword()+" "+ "dob spec "+searchDTO.getDob());

		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;

		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;

		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("createdTime").descending());
		Page<Customer> pageResult = customerRepository.findAll(specification, pageable);
		List<CustomerDTO> dtoList = pageResult.getContent().stream().map(p -> resolvedImagePath(p))
				.collect(Collectors.toList());

		SearchResultDTO<CustomerDTO> result = new SearchResultDTO<>();
		result.setPageNo(pageNo + 1);
		result.setLimit(limit);
		result.setTotalRecords((int) pageResult.getTotalElements());
		result.setTotalPage(pageResult.getTotalPages());
		result.setResults(dtoList);
		result.setPageCount(dtoList.size());
		result.setHasNextPage(pageResult.hasNext());

		return result;
	}

	private CustomerDTO resolvedImagePath(Customer c) {

		CustomerDTO cust = new CustomerDTO(c);
		cust.setProfileImage(imageUtils.getImageUrl(cust.getProfileImage()));
		return cust;
	}
	
	
}
