package org.flexitech.projects.ecommerce.services.auth;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.flexitech.projects.ecommerce.commons.enums.AccountSource;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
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
        String name = extractName(provider, attributes);
        String pictureUrl = extractPictureUrl(provider, attributes);

        Optional<CustomerDTO> existingCustomer = Optional.empty();
        if (email != null) {
            existingCustomer = customerService.findByEmail(email);
        } else {
            existingCustomer = customerService.findByExternalAuthIdAndExternalAuthProvider(externalId, provider);
        }

        CustomerDTO customer = existingCustomer.orElseGet(() -> {
            CustomerDTO newCustomer = new CustomerDTO();
            newCustomer.setEmail(email);
            newCustomer.setName(name);
            newCustomer.setExternalAuthId(externalId);
            newCustomer.setExternalAuthProvider(provider);
            newCustomer.setOauthProfileImageUrl(pictureUrl);
            newCustomer.setAccountSourceType(getAccountSource(provider));
            newCustomer.setStatus(ActiveStatus.ACTIVE.getCode());
            
            try {
                return customerService.registerCustomer(newCustomer);
            } catch (Exception e) {
                throw new OAuth2AuthenticationException("Registration failed");
            }
        });

        boolean needsPhone = (customer.getPhoneNo() == null || customer.getPhoneNo().trim().isEmpty());

        return new Oauth2UserDTO(
                List.of(new SimpleGrantedAuthority("ROLE_USER")), 
                attributes, 
                userRequest.getClientRegistration().getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName(),
                customer.getId(), 
                needsPhone,
                customer.getName()
        		);
    }

    @SuppressWarnings("unchecked")
	private String extractName(String provider, Map<String, Object> attributes) {
        if ("tiktok".equals(provider)) {
            Map<String, Object> data = (Map<String, Object>) attributes.get("data");
            if (data != null) {
                Map<String, Object> user = (Map<String, Object>) data.get("user");
                if (user != null) {
                    return (String) user.get("display_name");
                }
            }
            return "TikTok User";
        }
        return (String) attributes.get("name");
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
        } else if ("tiktok".equals(provider)) {
            Map<String, Object> data = (Map<String, Object>) attributes.get("data");
            if (data != null) {
                Map<String, Object> user = (Map<String, Object>) data.get("user");
                if (user != null) {
                    return (String) user.get("avatar_url");
                }
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private String extractExternalId(String provider, Map<String, Object> attributes) {
        if ("google".equals(provider)) {
            return (String) attributes.get("sub");
        } else if ("facebook".equals(provider) || "github".equals(provider)) {
            return String.valueOf(attributes.get("id"));
        } else if ("tiktok".equals(provider)) {
            Map<String, Object> data = (Map<String, Object>) attributes.get("data");
            if (data != null) {
                Map<String, Object> user = (Map<String, Object>) data.get("user");
                if (user != null) {
                    return (String) user.get("open_id");
                }
            }
        }
        return null;
    }
    
    private Integer getAccountSource(String provider) {
    	switch(provider) {
    		case "google":
    			return AccountSource.GOOGLE.getCode();
    		case "facebook":
    			return AccountSource.FACEBOOK.getCode();
    		case "tiktok":
    			return AccountSource.TIKTOK.getCode();
    		default: 
    			return AccountSource.NORMAL.getCode();
    	}
    }
}
