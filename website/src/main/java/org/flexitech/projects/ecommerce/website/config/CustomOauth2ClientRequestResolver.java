package org.flexitech.projects.ecommerce.website.config;

import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.web.util.UriComponentsBuilder;
import jakarta.servlet.http.HttpServletRequest;

public class CustomOauth2ClientRequestResolver implements OAuth2AuthorizationRequestResolver {

	private final OAuth2AuthorizationRequestResolver defaultResolver;
	private final ClientRegistrationRepository clientRegistrationRepository;

	public CustomOauth2ClientRequestResolver(ClientRegistrationRepository clientRegistrationRepository) {
		this.defaultResolver = new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository,
				"/oauth2/authorization");
		this.clientRegistrationRepository = clientRegistrationRepository;
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
		return customizeRequest(this.defaultResolver.resolve(request));
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
		return customizeRequest(this.defaultResolver.resolve(request, clientRegistrationId));
	}

	private OAuth2AuthorizationRequest customizeRequest(OAuth2AuthorizationRequest authRequest) {
		if (authRequest == null) {
			return null;
		}

		String registrationId = (String) authRequest.getAttribute("registration_id");

		if ("tiktok".equals(registrationId)) {
			return customizeTikTokRequest(authRequest, registrationId);
		}
		if ("facebook".equals(registrationId)) {
			return customizeFacebookRequest(authRequest, registrationId);
		}

		return authRequest;
	}

	private OAuth2AuthorizationRequest customizeTikTokRequest(OAuth2AuthorizationRequest authRequest,
			String registrationId) {
		ClientRegistration clientRegistration = this.clientRegistrationRepository.findByRegistrationId(registrationId);
		if (clientRegistration == null) {
			return authRequest;
		}

		String baseUri = clientRegistration.getProviderDetails().getAuthorizationUri();
		String commaSeparatedScopes = String.join(",", authRequest.getScopes());

		String customTikTokUri = UriComponentsBuilder.fromUriString(baseUri)
				.queryParam("client_key", authRequest.getClientId()).queryParam("response_type", "code")
				.queryParam("scope", commaSeparatedScopes).queryParam("redirect_uri", authRequest.getRedirectUri())
				.queryParam("state", authRequest.getState()).build().toUriString();

		return OAuth2AuthorizationRequest.from(authRequest).authorizationRequestUri(customTikTokUri).build();
	}

	private OAuth2AuthorizationRequest customizeFacebookRequest(OAuth2AuthorizationRequest authRequest,
			String registrationId) {
		ClientRegistration clientRegistration = this.clientRegistrationRepository.findByRegistrationId(registrationId);
		if (clientRegistration == null) {
			return authRequest;
		}

		String uri = UriComponentsBuilder.fromUriString(authRequest.getAuthorizationRequestUri())
				.queryParam("auth_type", "rerequest").build(true).toUriString();

		return OAuth2AuthorizationRequest.from(authRequest).authorizationRequestUri(uri).build();
	}
}