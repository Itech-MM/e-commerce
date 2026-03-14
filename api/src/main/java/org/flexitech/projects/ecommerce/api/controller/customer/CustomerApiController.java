package org.flexitech.projects.ecommerce.api.controller.customer;

import org.flexitech.projects.ecommerce.api.requests.customer.CustomerRequest;
import org.flexitech.projects.ecommerce.api.response.BaseResponse;
import org.flexitech.projects.ecommerce.api.response.customer.CustomerResponse;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/customer")
public class CustomerApiController {
	@Autowired
	private CustomerService customerService;

	// update
	@PutMapping("/customer/edit/{id}")
	public ResponseEntity<BaseResponse<?>> updateCustomer(@PathVariable("id") Long id,
			@RequestBody CustomerRequest request) {

		BaseResponse<CustomerResponse> response = new BaseResponse<>();

		try {
			// 1. Fetch existing customer
			CustomerDTO existingCustomer = customerService.getCustomerById(id);
			if (existingCustomer == null) {
				response.setStatusCode(-1);
				response.setSuccess(false);
				response.setMessage("Customer not found with ID: " + id);
				return ResponseEntity.internalServerError().body(response);
			}

			existingCustomer.setName(request.getName());
			existingCustomer.setPhoneNo(request.getPhoneNo());
			existingCustomer.setEmail(request.getEmail());
			existingCustomer.setProfileImage(request.getProfileImage());
			existingCustomer.setPassword(request.getPassword());
			existingCustomer.setDob(request.getDob());
			existingCustomer.setCustomerImageFile(request.getCustomerImageFile());
			CustomerDTO updtCustomer = customerService.manageCustomer(existingCustomer);
			// 4. Set response
			response.setData(new CustomerResponse().copyFormDTO(updtCustomer));
			response.setStatusCode(1);
			response.setSuccess(true);
			response.setMessage("Customer updated successfully!");
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			response.setStatusCode(-1);
			response.setSuccess(false);
			response.setMessage("Error updating Customer: " + e.getMessage());
			return ResponseEntity.internalServerError().body(response);
		}
	}
}