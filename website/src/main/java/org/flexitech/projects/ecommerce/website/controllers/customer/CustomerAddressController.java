package org.flexitech.projects.ecommerce.website.controllers.customer;

import java.util.Collections;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.AddressType;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.customer_address.CustomerAddressDTO;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.city.CityService;
import org.flexitech.projects.ecommerce.services.customer_address.CustomerAddressService;
import org.flexitech.projects.ecommerce.services.state.StateService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/customer/address")
@RequiredArgsConstructor
public class CustomerAddressController {

    private final CustomerAddressService addressService;

    private final CustomerAuthenticationService authService;

    private final MessageSource messageSource;
    
    private final StateService stateService;
    
    private final CityService cityService;

    @GetMapping
    public String listAddresses(Model model) throws Exception {
        Long customerId = authService.getCurrentCustomerId();
        List<CustomerAddressDTO> addresses = addressService.getAddressesByCustomer(customerId);
        model.addAttribute("addresses", addresses);
        model.addAttribute("addressTypeList", AddressType.getAll());
        model.addAttribute("stateList", stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode()));
        return "pages/customer/address/list";
    }

    @PostMapping
    @ResponseBody
    public BaseResponse<CustomerAddressDTO> manageAddress(@RequestBody CustomerAddressDTO dto) {
        try {
            Long customerId = authService.getCurrentCustomerId();
            CustomerAddressDTO saved = addressService.manageAddress(dto, customerId);
            String message = messageSource.getMessage("customer.address.success", null, "Success", LocaleContextHolder.getLocale());
            return new BaseResponse<>(true, HttpStatus.OK.value(), message, saved, null);
        } catch (Exception e) {
            String errorMsg = messageSource.getMessage("customer.address.error", null, "Error", LocaleContextHolder.getLocale());
            return new BaseResponse<>(false, HttpStatus.BAD_REQUEST.value(), errorMsg, null, null);
        }
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public BaseResponse<Void> deleteAddress(@PathVariable Long id) {
        try {
            Long customerId = authService.getCurrentCustomerId();
            CustomerAddressDTO address = addressService.getAddressById(id);
            if (!address.getCustomerId().equals(customerId)) {
                String errorMsg = messageSource.getMessage("customer.address.not.owner", null, "Not your address", LocaleContextHolder.getLocale());
                return new BaseResponse<>(false, HttpStatus.BAD_REQUEST.value(), errorMsg, null, null);
            }
            addressService.deleteAddress(id);
            String message = messageSource.getMessage("customer.address.delete.success", null, "Deleted", LocaleContextHolder.getLocale());
            return new BaseResponse<>(true, HttpStatus.OK.value(), message, null, null);
        } catch (Exception e) {
            String errorMsg = messageSource.getMessage("customer.address.error", null, "Error", LocaleContextHolder.getLocale());
            return new BaseResponse<>(false, HttpStatus.BAD_REQUEST.value(), errorMsg, null, null);
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public BaseResponse<CustomerAddressDTO> getAddress(@PathVariable Long id) {
        try {
            Long customerId = authService.getCurrentCustomerId();
            CustomerAddressDTO address = addressService.getAddressById(id);
            if (!address.getCustomerId().equals(customerId)) {
                String errorMsg = messageSource.getMessage("customer.address.not.owner", null, "Not your address", LocaleContextHolder.getLocale());
                return new BaseResponse<>(false, HttpStatus.BAD_REQUEST.value(), errorMsg, null, null);
            }
            return new BaseResponse<>(true, HttpStatus.OK.value(), "", address, null);
        } catch (Exception e) {
            String errorMsg = messageSource.getMessage("customer.address.error", null, "Error", LocaleContextHolder.getLocale());
            return new BaseResponse<>(false, HttpStatus.BAD_REQUEST.value(), errorMsg, null, null);
        }
    }

    @PutMapping("/{id}/default")
    @ResponseBody
    public BaseResponse<CustomerAddressDTO> setDefaultAddress(@PathVariable Long id) {
        try {
            Long customerId = authService.getCurrentCustomerId();
            CustomerAddressDTO updated = addressService.setDefaultAddress(id, customerId);
            String message = messageSource.getMessage("customer.address.default.success", null, "Default updated", LocaleContextHolder.getLocale());
            return new BaseResponse<>(true, HttpStatus.OK.value(), message, updated, null);
        } catch (Exception e) {
            String errorMsg = messageSource.getMessage("customer.address.error", null, "Error", LocaleContextHolder.getLocale());
            return new BaseResponse<>(false, HttpStatus.BAD_REQUEST.value(), errorMsg, null, null);
        }
    }
    
    @GetMapping("/cities")
    @ResponseBody
    public List<CityDTO> getCitiesByState(@RequestParam("stateId") Long stateId) {
        return cityService.getCityByState(stateId, ActiveStatus.ACTIVE.getCode());
    }
    
    @GetMapping("/list")
    @ResponseBody
    public BaseResponse<List<CustomerAddressDTO>> getCustomerAddressList(){
    	Long customerId = authService.getCurrentCustomerId();
    	if(!CommonValidators.validLong(customerId)) {
    		return BaseResponse.success(Collections.emptyList(), "", HttpStatus.OK.value());
    	}
    	
    	return BaseResponse.success(addressService.getAddressesByCustomer(customerId), "",HttpStatus.OK.value());
    }
}