package org.flexitech.projects.ecommerce.website.filters;

import java.io.IOException;

import org.flexitech.projects.ecommerce.dto.auth.Oauth2UserDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WebsiteRequestFilter extends OncePerRequestFilter {

	private final CustomerService customerService;
	
	@Value("${image.context.path}")
	private String imageContextPath;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
	        throws ServletException, IOException {

	    String requestURI = request.getRequestURI();
	    String contextPath = request.getContextPath();

	    boolean isCompletionPage = requestURI.startsWith(contextPath + "/complete-registration");
	    boolean isLoginPage = requestURI.startsWith(contextPath + "/login");
	    boolean isLogout = requestURI.startsWith(contextPath + "/logout");
	    boolean isStaticResource = requestURI.startsWith(contextPath + "/css") 
	            || requestURI.startsWith(contextPath + "/js")
	            || requestURI.startsWith(contextPath + "/images") 
	            || requestURI.startsWith(contextPath + "/webjars")
	            || requestURI.startsWith(contextPath + "/plugins")
	            || requestURI.startsWith(contextPath + "/fonts")
	            || requestURI.startsWith(contextPath + imageContextPath);

	    boolean isOAuth2 = requestURI.startsWith(contextPath + "/oauth2");

	    if (isCompletionPage || isLoginPage || isLogout || isStaticResource || isOAuth2) {
	        filterChain.doFilter(request, response);
	        return;
	    }

	    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	    if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
	        filterChain.doFilter(request, response);
	        return;
	    }

	    Object principal = auth.getPrincipal();
	    if (principal instanceof Oauth2UserDTO) {
	        Oauth2UserDTO oauthUser = (Oauth2UserDTO) principal;
	        Long customerId = oauthUser.getUserId();
	        try {
	            CustomerDTO customer = customerService.getCustomerById(customerId);
	            if (customer.getPhoneNo() == null || customer.getPhoneNo().trim().isEmpty()) {
	                response.sendRedirect(contextPath + "/complete-registration");
	                return;
	            }
	        } catch (Exception e) {
	            response.sendRedirect(contextPath + "/login?error");
	            return;
	        }
	    }

	    filterChain.doFilter(request, response);
	}
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
	    String servletPath = request.getServletPath();
	    
	    return servletPath.startsWith("/css/") 
	        || servletPath.startsWith("/js/") 
	        || servletPath.startsWith("/images/") 
	        || servletPath.startsWith("/webjars/")
	        || servletPath.startsWith("/plugins/")
	        || servletPath.startsWith("/login")
	        || servletPath.startsWith("/logout")
	        || servletPath.startsWith("/oauth2")
	        || servletPath.startsWith("/fonts")
	        || servletPath.startsWith(imageContextPath)
	        || servletPath.startsWith("/complete-registration");
	}


}
