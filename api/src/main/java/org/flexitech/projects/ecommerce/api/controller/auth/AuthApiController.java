package org.flexitech.projects.ecommerce.api.controller.auth;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.api.requests.LoginRequest;
import org.flexitech.projects.ecommerce.api.requests.customer.CustomerRequest;
import org.flexitech.projects.ecommerce.api.response.BaseResponse;
import org.flexitech.projects.ecommerce.api.response.LoginResponse;
import org.flexitech.projects.ecommerce.api.response.customer.CustomerResponse;
import org.flexitech.projects.ecommerce.api.services.auth.APILoginService;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/auth")
@Slf4j
public class AuthApiController {
	@Autowired
	private APILoginService apiLoginService;
	
	@Autowired
	private CustomerService customerService;

	@PostMapping("/login")
	public ResponseEntity<BaseResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest request,
			BindingResult result) {
		BaseResponse<LoginResponse> response = new BaseResponse<>();
		log.debug("Long api start ...");
		if (result.hasErrors()) {
			response.setSuccess(false);
			response.setStatusCode(-1);
			return ResponseEntity.badRequest().body(response);
		}

		try {
			response.setSuccess(true);
			response.setStatusCode(1);
			response.setData(this.apiLoginService.login(request));
		} catch (Exception e) {
			response.setStatusCode(-1);
			response.setSuccess(false);
			log.error("error :: {}", ExceptionUtils.getStackTrace(e));
			return ResponseEntity.internalServerError().body(response);
		}
		log.debug("Login API ended.");
		return ResponseEntity.ok().body(response);
	}

	// create
	@PostMapping("/Register")
	public ResponseEntity<BaseResponse<?>> createCustomer(@RequestBody CustomerRequest request) {
		BaseResponse<CustomerResponse> response = new BaseResponse<CustomerResponse>();
		log.debug("Register api tart ...");
		try {
			CustomerDTO saved = customerService.manageCustomer(request.convertToDTO());
			log.debug("Customer Login start ...");
			response.setData(new CustomerResponse().copyFormDTO(saved));
			response.setStatusCode(1);
			response.setSuccess(true);
			response.setMessage("Create customer success!");
		} catch (Exception e) {
			response.setStatusCode(-1);
			response.setSuccess(false);
			response.setMessage(e.getMessage());
			log.debug("Login api start error ...");
			return ResponseEntity.internalServerError().body(response);
		}
		log.debug("Login api start error ...");
		return ResponseEntity.ok(response);
	}
}
