package org.flexitech.projects.ecommerce.services.auth;

import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.auth.Oauth2UserDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CustomerAuthenticationService implements UserDetailsService {

	private final CustomerRepository customerRepository;
	private final ImageUtils imageUtils;

	public CustomerAuthenticationService(CustomerRepository customerRepository, ImageUtils imageUtils) {
		this.customerRepository = customerRepository;
		this.imageUtils = imageUtils;

	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return this.customerRepository.findByPhoneNo(username)
				.orElseThrow(() -> new UsernameNotFoundException(username));
	}

	public void authenticateCustomer(CustomerDTO customerDTO) throws Exception {
		Customer userDetail = this.customerRepository.findById(customerDTO.getId())
				.orElseThrow(() -> new Exception("User not found!"));
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetail, null,
				userDetail.getAuthorities());

		log.info("Authentication successful for user: {}", authentication.getName());
		log.debug("Authentication details: {}", authentication);

		SecurityContextHolder.getContext().setAuthentication(authentication);
	}

	public CustomerDTO getLoggedCustomer() {
	    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	    
	    if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
	        log.error("User is not logged in!");
	        return null;
	    }

	    Object principal = authentication.getPrincipal();

	    if (principal instanceof Customer authUser) {
	        return resolvedImagePath(authUser);
	    }

	    if (principal instanceof Oauth2UserDTO oauthUser) {
	        Long customerId = oauthUser.getUserId(); 
	        
	        return customerRepository.findById(customerId)
	                .map(customer -> resolvedImagePath(customer))
	                .orElse(null);
	    }

	    log.error("Unknown principal type: {}", principal.getClass().getName());
	    return null;
	}

	public Long getCurrentCustomerId() {
		return getLoggedCustomer() != null ? getLoggedCustomer().getId() : null;
	}
	
	private CustomerDTO resolvedImagePath(Customer c) {

		CustomerDTO cust = new CustomerDTO(c);
		cust.setProfileImage(imageUtils.getImageUrl(cust.getProfileImage()));
		return cust;
	}

}
