package org.flexitech.projects.ecommerce.services.auth;

import java.util.List;
import java.util.Map;

import org.flexitech.projects.ecommerce.dto.auth.Oauth2UserDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.services.customer.CustomerService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class Oauth2UserService extends DefaultOAuth2UserService {
	private final CustomerService customerService;

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuth2User = super.loadUser(userRequest);
		Map<String, Object> attributes = oAuth2User.getAttributes();
		String provider = userRequest.getClientRegistration().getRegistrationId();
		String externalId = extractExternalId(provider, attributes);
		String email = (String) attributes.get("email");
		String name = (String) attributes.get("name");
		String pictureUrl = extractPictureUrl(provider, attributes);
		CustomerDTO customer = customerService.findByEmail(email).orElseGet(() -> {
			CustomerDTO newCustomer = new CustomerDTO();
			newCustomer.setEmail(email);
			newCustomer.setName(name);
			newCustomer.setExternalAuthId(externalId);
			newCustomer.setExternalAuthProvider(provider);
			newCustomer.setOauthProfileImageUrl(pictureUrl);
			try {
				return customerService.registerCustomer(newCustomer);
			} catch (Exception e) {
				throw new OAuth2AuthenticationException("Registration failed");
			}
		});
		boolean needsPhone = (customer.getPhoneNo() == null || customer.getPhoneNo().trim().isEmpty());

		return new Oauth2UserDTO(
				List.of(new SimpleGrantedAuthority("ROLE_USER")), attributes, userRequest.getClientRegistration()
						.getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName(),
				customer.getId(), needsPhone);
	}

	@SuppressWarnings("unchecked")
	private String extractPictureUrl(String provider, Map<String, Object> attributes) {
		if ("google".equals(provider)) {
			return (String) attributes.get("picture");
		} else if ("facebook".equals(provider)) {
			Map<String, Object> pictureData = (Map<String, Object>) attributes.get("picture");
			if (pictureData != null) {
				return (String) pictureData.get("url");
			}
		}
		return null;
	}

	private String extractExternalId(String provider, Map<String, Object> attributes) {
		if ("google".equals(provider)) {
			return (String) attributes.get("sub");
		} else if ("facebook".equals(provider) || "github".equals(provider)) {
			return String.valueOf(attributes.get("id"));
		}
		return null;
	}
}
