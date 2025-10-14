package org.flexitech.projects.ecommerce.services.auth;

import org.flexitech.projects.ecommerce.persistence.common.AuthUser;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthenticationService implements UserDetailsService {

	private final UserRepository userRepository;

	public AuthenticationService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		log.debug("Logging in user...");
		User user = userRepository.findByPhoneNumber(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found!"));
		log.debug("user is logged!");
		return new AuthUser(user);
	}

	public User getLoggedInUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (!authentication.isAuthenticated()) {
			log.error("User is not logged in!");
			return null;
		}
		if (authentication.getPrincipal() instanceof AuthUser authUser) {
			return authUser.getUser();
		}
		return null;
	}
}
