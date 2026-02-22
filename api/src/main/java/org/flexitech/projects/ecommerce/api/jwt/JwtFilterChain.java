package org.flexitech.projects.ecommerce.api.jwt;

import java.io.IOException;

import org.flexitech.projects.ecommerce.api.services.auth.JwtService;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilterChain extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	AuthenticationService authService;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private ObjectMapper mapper;

	public JwtFilterChain(JwtUtil jwtUtil, AuthenticationService authService, JwtService jwtService,
			ObjectMapper mapper) {

		this.jwtUtil = jwtUtil;
		this.authService = authService;
		this.jwtService = jwtService;
		mapper = new ObjectMapper();
	}

	// @Autowired
	// private ObjectMapper mapper;

	/*
	 * @Override protected void doFilterInternal(HttpServletRequest request,
	 * HttpServletResponse response, FilterChain filterChain) throws
	 * ServletException, IOException {
	 * 
	 * String token = getAccessToken(request);
	 * 
	 * if (token == null) { token = request.getParameter("u_token"); }
	 * 
	 * if (token == null || token.trim().isEmpty()) { filterChain.doFilter(request,
	 * response); return; }
	 * 
	 * if (!jwtUtil.validateAccessToken(token)) { filterChain.doFilter(request,
	 * response); return; }
	 * 
	 * setAuthenticationContext(token, request); filterChain.doFilter(request,
	 * response); }
	 */

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		final String authHeader = request.getHeader("Authorization");

		try {
			if (authHeader != null && authHeader.startsWith("Bearer ")) {
				final String jwt = authHeader.substring(7);
				final String userEmail = jwtService.extractUsername(jwt);
				if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
					UserDetails userDetails = authService.loadUserByUsername(userEmail);

					// Validate token
					if (jwtService.validateToken(jwt, userDetails)) {
						// Set authentication in context
						UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
								userDetails, null, userDetails.getAuthorities());
						authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
						SecurityContextHolder.getContext().setAuthentication(authToken);
						System.out.println("token" + authToken);
					} else {
						return; // stop filter chain
					}
				}
			} else {

				return; // stop filter chain
			}

			filterChain.doFilter(request, response);

		} catch (Exception e) {
			e.printStackTrace();
			// sendErrorResponse(response, "Invalid JWT token");
		}
	}

	private String getAccessToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");

		if (header == null)
			return null;
		String token = header.split(" ")[1].trim();
		return token;
	}

	private void setAuthenticationContext(String token, HttpServletRequest request) {
		UserDetails userDetails = getUserDetails(token);

		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
				userDetails.getAuthorities());

		authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}

	public Customer getUserDetails(String token) {
		Customer userDetails = new Customer();
		Claims claims = jwtUtil.parseClaims(token);
		String subject = (String) claims.get(Claims.SUBJECT);
		String[] jwtSubject = subject.split(",");
		userDetails.setId(Long.parseLong(jwtSubject[0]));
		userDetails.setPhoneNo(jwtSubject[1]);
		return userDetails;
	}

}