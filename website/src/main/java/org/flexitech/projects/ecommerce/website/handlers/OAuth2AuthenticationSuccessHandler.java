package org.flexitech.projects.ecommerce.website.handlers;

import java.io.IOException;

import org.flexitech.projects.ecommerce.dto.auth.Oauth2UserDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {

		String contextPath = request.getContextPath();
		Object principal = authentication.getPrincipal();
		
		String state = request.getParameter("state");
		String shareRedirectUrl = null;

		if (state != null && state.contains("::")) {
			String[] tokenParts = state.split("::", 2);
			if (tokenParts.length > 1) {
				shareRedirectUrl = tokenParts[1];
			}
		}

		if (principal instanceof Oauth2UserDTO) {
			Oauth2UserDTO oauthUser = (Oauth2UserDTO) principal;
			if (oauthUser.isNeedsPhone()) {
				if (shareRedirectUrl != null) {
					HttpSession session = request.getSession(true);
					session.setAttribute("SHARE_REDIRECT_URL", shareRedirectUrl);
				}
				response.sendRedirect(contextPath + "/complete-registration");
				return;
			}
		}

		if (shareRedirectUrl != null) {
			response.sendRedirect(shareRedirectUrl);
			return;
		}

		response.sendRedirect(contextPath + "/");
	}
}