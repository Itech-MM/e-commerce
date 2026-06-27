package org.flexitech.projects.ecommerce.website.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.client.endpoint.DefaultOAuth2TokenRequestParametersConverter;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class CustomTokenRequestParametersConverter implements Converter<OAuth2AuthorizationCodeGrantRequest, MultiValueMap<String, String>> {

    private final DefaultOAuth2TokenRequestParametersConverter<OAuth2AuthorizationCodeGrantRequest> defaultConverter = 
            new DefaultOAuth2TokenRequestParametersConverter<>();

    @Override
    public MultiValueMap<String, String> convert(OAuth2AuthorizationCodeGrantRequest grantRequest) {
        MultiValueMap<String, String> originalParameters = defaultConverter.convert(grantRequest);
        
        MultiValueMap<String, String> modifiedParameters = new LinkedMultiValueMap<>();
        if (originalParameters != null) {
            modifiedParameters.putAll(originalParameters);
        }

        if (!"tiktok".equals(grantRequest.getClientRegistration().getRegistrationId())) {
            return modifiedParameters;
        }

        String clientId = grantRequest.getClientRegistration().getClientId();
        String clientSecret = grantRequest.getClientRegistration().getClientSecret();

        modifiedParameters.remove("client_id");
        modifiedParameters.remove("client_secret");
        
        modifiedParameters.add("client_key", clientId);
        modifiedParameters.add("client_secret", clientSecret);

        return modifiedParameters;
    }
}