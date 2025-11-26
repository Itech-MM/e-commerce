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
	private final CustomerService customerService = null;

	/*@GetMapping("/customer")
	public String customerSetup(Model model, @RequestParam(required = false) Long id, HttpServletRequest request,
			@RequestParam(required = false) Boolean openItemsTab,
			@RequestParam(required = false) Boolean openItemForm) {
		CustomerDTO customer = new CustomerDTO();

		if (CommonValidators.validLong(id)) {
			try {
				customer = customerService.getCustomerById(id);
			} catch (Exception e) {
				log.error("Error on fetching customer: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		commonModel(model, customer, null, openItemsTab, openItemForm);


		return "pages/product/setup";
	}

	private void commonModel(Model model, CustomerDTO customerDTO, Long itemId, Boolean openItemsTab,
			Boolean openItemForm) {
		model.addAttribute("customerDTO", customerDTO);
		model.addAttribute("statusList", ActiveStatus.getAll());
		model.addAttribute("openItemsTab", CommonUtils.getDefaultValue(openItemsTab, false));
		model.addAttribute("openItemForm", CommonUtils.getDefaultValue(openItemForm, false));
	}*/

	@GetMapping("/customers")
	public String productList(Model model) {
		model.addAttribute("customerSearchDTO", new CustomerSearchDTO());
		return "pages/customer/list";
	}

	@PostMapping("/customers/search")
	@ResponseBody
	public SearchResultDTO<CustomerDTO> searchCustomerAjax(@RequestBody CustomerSearchDTO searchDTO) {
		try {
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
