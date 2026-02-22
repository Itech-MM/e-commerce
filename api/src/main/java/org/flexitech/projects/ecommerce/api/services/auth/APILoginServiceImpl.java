package org.flexitech.projects.ecommerce.api.services.auth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flexitech.projects.ecommerce.api.requests.LoginRequest;
import org.flexitech.projects.ecommerce.api.response.LoginResponse;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class APILoginServiceImpl implements APILoginService {

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@Value("${app.jwt.expiration-ms}")
	private long jwtExpirationMs;

	@Override
	public LoginResponse login(LoginRequest request) throws Exception {

		Customer customer = customerRepository.findByPhoneNo(request.getPhoneNum()) // to edit
				.orElseThrow(() -> new Exception("User not found!"));

		if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
			throw new Exception("Password do not match!");
		}

		// success
		Map<String, Object> claims = new HashMap<>();
		List<String> email = new ArrayList<>();
		email.add(customer.getEmail());
		claims.put("email", email); // email, name

		List<String> name = new ArrayList<>();
		name.add(customer.getName());
		claims.put("name", name);
		String token = jwtService.generateToken(claims, customer.getPhoneNo());
   	 	System.out.println("token: " + token);

		LoginResponse response = new LoginResponse();
		response.setToken(token);
		response.setCustomer(new CustomerDTO(customer));// to ask
		response.setExpiration(jwtExpirationMs);
		return response;
	}
	
	@Override
	public CustomerDTO checkToken(String token) throws Exception {
		
		String phoneNo = jwtService.extractUsername(token);
		if (phoneNo == null || phoneNo.isEmpty()) {
			throw new Exception("Invalid token!");
		}
		Customer customer = customerRepository.findByPhoneNo(phoneNo) // to edit
				.orElseThrow(() -> new Exception("User not found!"));
		return new CustomerDTO(customer); //
	}

}
