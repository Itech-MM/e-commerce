package org.flexitech.projects.ecommerce.admin.controllers.customer;

import java.util.ArrayList;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class CustomerController {
	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		//super();
		this.customerService = customerService;
	}

	@GetMapping("/customers")
	public String customerList(Model model) {
		model.addAttribute("customerSearchDTO", new CustomerSearchDTO());
		return "pages/customer/customer-list";
	}


	@PostMapping("/customers/search")
	@ResponseBody
	public SearchResultDTO<CustomerDTO> searchCustomerAjax(@RequestBody CustomerSearchDTO searchDTO) {
		try {
			System.out.println("name " + searchDTO.getName() + " " + "email " + searchDTO.getEmail() + " " + "password "
					+ searchDTO.getPassword() + " " + "dob " + searchDTO.getDob());
			return customerService.searchCustomer(searchDTO);
		} catch (Exception e) {
			log.error("Error searching customer: {}", ExceptionUtils.getStackTrace(e));
			SearchResultDTO<CustomerDTO> errorResult = new SearchResultDTO<>();
			errorResult.setResults(new ArrayList<>());
			errorResult.setTotalRecords(0);
			errorResult.setPageNo(1);
			errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
			return errorResult;
		}
	}
}
