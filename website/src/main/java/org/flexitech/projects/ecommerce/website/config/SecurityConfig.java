package org.flexitech.projects.ecommerce.website.config;

import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.auth.Oauth2UserService;
import org.flexitech.projects.ecommerce.website.filters.WebsiteRequestFilter;
import org.flexitech.projects.ecommerce.website.handlers.OAuth2AuthenticationSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.endpoint.RestClientAuthorizationCodeTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final CustomerAuthenticationService authenticationService;

	private final Oauth2UserService oauth2UserService;

	@Lazy
	private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;

	@Lazy
	private final WebsiteRequestFilter requestFilter;

	private final PasswordEncoder passwordEncoder;

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http, ClientRegistrationRepository clientRegistrationRepository)
			throws Exception {

		CustomOauth2ClientRequestResolver authRequestResolver = new CustomOauth2ClientRequestResolver(
				clientRegistrationRepository);

		RestClientAuthorizationCodeTokenResponseClient tokenResponseClient = new RestClientAuthorizationCodeTokenResponseClient();
		tokenResponseClient.setParametersConverter(new CustomTokenRequestParametersConverter());

		http.csrf(cs -> cs.disable())
				.authorizeHttpRequests(authz -> authz
						.requestMatchers("/**", "/error", "/plugins/**", "/fonts/**", "/css/**", "/js/**", "/images/**",
								"/ws/**", "/ws/info/**", "/realtime/**")
						.permitAll().requestMatchers("/complete-registration").authenticated().anyRequest()
						.authenticated())

				.oauth2Login(oauth2 -> oauth2.loginPage("/login")
						.authorizationEndpoint(authz -> authz.authorizationRequestResolver(authRequestResolver))
						.tokenEndpoint(token -> token.accessTokenResponseClient(tokenResponseClient))
						.userInfoEndpoint(userInfo -> userInfo.userService(oauth2UserService))
						.successHandler(oAuth2AuthenticationSuccessHandler).failureUrl("/login?error"))

				.formLogin(form -> form.loginPage("/login").usernameParameter("phoneNumber")
						.defaultSuccessUrl("/", true).failureUrl("/login?error").permitAll())
				.logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
				.addFilterBefore(requestFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(authenticationService);
		authenticationProvider.setPasswordEncoder(passwordEncoder);
		return authenticationProvider;
	}

}
