package org.flexitech.projects.ecommerce.services.customer;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.customer.CustomerSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {
	private final CustomerRepository customerRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;
	private final PasswordEncoder passwordEncoder;

	public CustomerServiceImpl(CustomerRepository customerRepository, ImageUtils imageUtils,
			AuthenticationService authenticationService, PasswordEncoder passwordEncoder) {
		super();
		this.imageUtils = imageUtils;
		this.customerRepository = customerRepository;
		this.authenticationService = authenticationService;
		this.passwordEncoder = passwordEncoder;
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

	@Override
	public void validateCustomerDTO(CustomerDTO customerDTO, BindingResult bindingResult) {
		if (CommonValidators.validString(customerDTO.getName())
				&& customerRepository.existsByNameIgnoringId(customerDTO.getName(), customerDTO.getId())) {
			bindingResult.rejectValue("name", "Unique.customerDTO.name");
		}
		if (CommonValidators.validString(customerDTO.getPhoneNo())
				&& customerRepository.existsByPhoneNoIgnoringId(customerDTO.getPhoneNo(), customerDTO.getId())) {
			bindingResult.rejectValue("phoneNo", "Unique.customerDTO.phoneNo");
		}
		if (CommonValidators.validString(customerDTO.getEmail())
				&& customerRepository.existsByEmailIgnoringId(customerDTO.getEmail(), customerDTO.getId())) {
			bindingResult.rejectValue("email", "Unique.customerDTO.email");
		}
	}

	@Override
	public CustomerDTO manageCustomer(CustomerDTO dto) throws Exception {
		Customer customer = null;
		User user = authenticationService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(dto.getId())) {
			// Update existing customer
			customer = customerRepository.findById(dto.getId())
					.orElseThrow(() -> new Exception("Customer doesn't exist with id: " + dto.getId()));
			customer.setUpdatedBy(user);
			customer.setUpdatedTime(current);
		} else {
			// Create new customer
			customer = new Customer();
			customer.setCreatedBy(user);
			customer.setCreatedTime(current);
		}

		// Set basic fields
		customer.setName(dto.getName());
		customer.setPhoneNo(dto.getPhoneNo());
		customer.setEmail(dto.getEmail());
		// customer.setProfileImage(dto.getProfileImage());
		if (CommonValidators.validString(dto.getPassword()))
			customer.setPassword(passwordEncoder.encode(dto.getPassword()));
		customer.setDob(dto.getDob());
		customer.setStatus(dto.getStatus());

		Customer savedCustomer = customerRepository.save(customer);
		if (CommonValidators.validateFile(dto.getCustomerImageFile())) {
			if (CommonValidators.validString(savedCustomer.getProfileImage())) {
				imageUtils.deleteImage(savedCustomer.getProfileImage());
			}

			String imagePath = imageUtils.uploadImage(dto.getCustomerImageFile(), "customer", savedCustomer.getId());
			savedCustomer.setProfileImage(imagePath);
			;
			savedCustomer = this.customerRepository.save(savedCustomer);
		}
		return resolvedImagePath(savedCustomer);
	}
	
	@Override
	public CustomerDTO registerCustomer(CustomerDTO dto) throws Exception {
	    Customer customer = new Customer();
	    customer.setCreatedTime(new Date());
	    customer.setName(dto.getName());
	    customer.setPhoneNo(dto.getPhoneNo());
	    customer.setEmail(dto.getEmail());
	    if (CommonValidators.validString(dto.getPassword())) {
	        customer.setPassword(passwordEncoder.encode(dto.getPassword()));
	    }
	    customer.setDob(dto.getDob());
	    customer.setStatus(ActiveStatus.ACTIVE.getCode());

	    Customer savedCustomer = customerRepository.save(customer);

	    if (CommonValidators.validateFile(dto.getCustomerImageFile())) {
	        String imagePath = imageUtils.uploadImage(dto.getCustomerImageFile(), "customer", savedCustomer.getId());
	        savedCustomer.setProfileImage(imagePath);
	        savedCustomer = customerRepository.save(savedCustomer);
	    }

	    return resolvedImagePath(savedCustomer);
	}
	
}