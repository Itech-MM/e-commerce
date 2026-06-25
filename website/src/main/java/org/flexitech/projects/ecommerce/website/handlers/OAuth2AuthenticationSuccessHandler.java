package org.flexitech.projects.ecommerce.website.handlers;

import java.io.IOException;

import org.flexitech.projects.ecommerce.dto.auth.Oauth2UserDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String contextPath = request.getContextPath(); // "/ecommerce-website"
        Object principal = authentication.getPrincipal();
        if (principal instanceof Oauth2UserDTO) {
            Oauth2UserDTO oauthUser = (Oauth2UserDTO) principal;
            if (oauthUser.isNeedsPhone()) {
                response.sendRedirect(contextPath + "/complete-registration");
                return;
            }
        }
        response.sendRedirect(contextPath + "/");
    }
}
