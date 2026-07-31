package org.flexitech.projects.ecommerce.admin.controllers.customer;

import java.util.ArrayList;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class CustomerController {
	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		super();
		this.customerService = customerService;
	}

	@GetMapping("/customers")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"')")
	public String customerList(Model model) {
		model.addAttribute("customerSearchDTO", new CustomerSearchDTO());
		return "pages/customer/customer-list";
	}

	@PostMapping("/customers/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"')")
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

	@GetMapping("/customer")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"')")
	public String customerSetup(Model model, @RequestParam(required = false) Long id, HttpServletRequest request,
			@RequestParam(required = false) Boolean openItemsTab,
			@RequestParam(required = false) Boolean openItemForm) {
		CustomerDTO customer = new CustomerDTO();

		if (CommonValidators.validLong(id)) {
			try {
				customer = customerService.getCustomerById(id);
				System.out.println("name " + customer.getName() + " " + "email " + customer.getEmail() + " "
						+ "password " + customer.getPassword() + " " + "dob " + customer.getDob());
			} catch (Exception e) {
				log.error("Error on fetching customer: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		commonModel(model, customer, null, openItemsTab, openItemForm);
		Map<String, ?> inputFlashMap = RequestContextUtils.getInputFlashMap(request);
		if (inputFlashMap != null) {
			inputFlashMap.forEach(model::addAttribute);
		}
		return "pages/customer/setup";
	}

	@PostMapping("/customer")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_CUSTOMER_SEARCH+"')")
	public String manageCustomer(@Valid @ModelAttribute CustomerDTO customerDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {
		this.customerService.validateCustomerDTO(customerDTO, result);
		if (result.hasErrors()) {
			commonModel(model, customerDTO, null, false, false);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all fields!");
			return "pages/customer/setup";
		}

		try {
			customerService.manageCustomer(customerDTO);
			if (customerDTO.getId() != null) {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Customer updated successfully!");
			}
			return "redirect:/customer?id=" + customerDTO.getId(); //to ask
		} catch (Exception e) {
			log.error("Error saving customer: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, customerDTO, null, false, false);
			return "pages/customer/setup";
		}
	}

	private void commonModel(Model model, CustomerDTO customerDTO, Long itemId, Boolean openItemsTab,
			Boolean openItemForm) {
		model.addAttribute("customerDTO", customerDTO);
		model.addAttribute("statusList", ActiveStatus.getAll());
		try {
			model.addAttribute("openItemsTab", CommonUtils.getDefaultValue(openItemsTab, false));
			model.addAttribute("openItemForm", CommonUtils.getDefaultValue(openItemForm, false));
		} catch (Exception e) {
			log.error("Error loading dropdown data: {}", e.getMessage());
		}
	}
}
