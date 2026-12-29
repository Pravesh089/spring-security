package com.example.springsecuritysec2.config;

import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class ProjectSecurityConfig {

	@Bean
	@Order(SecurityFilterProperties.BASIC_AUTH_ORDER)
	SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) {
		System.err.println("INSIDE THE USER SPECIFIED BEAN!!");
		http.authorizeHttpRequests((requests) -> requests
				.requestMatchers("/myAccount", "/updateAccount", "/myBalance", "/myCards", "/myLoans").authenticated()
				.requestMatchers("/notices", "/contact", "/error").permitAll());
		http.formLogin(withDefaults());
		http.httpBasic(withDefaults());
//		http.formLogin(formLoginConfigurer -> formLoginConfigurer.disable());
//		http.httpBasic(httpSecurityHttpBasicConfigurer -> httpSecurityHttpBasicConfigurer.disable());
		return http.build();
	}

}
