package com.project.red.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
  private static final String[] PUBLIC_PATHS = {
    "/error",
    "/api/signup",
    "/actuator/health/**",
    "/actuator/info",
    "/actuator/modulith",
    "/swagger-ui.html",
    "/swagger-ui/**",
    "/v3/api-docs/**"
  };

  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http, AuthenticationEntryPoint authenticationEntryPoint) throws Exception {
    return http.csrf(CsrfConfigurer::disable)
        .authorizeHttpRequests(
            it -> it.requestMatchers(PUBLIC_PATHS).permitAll().anyRequest().authenticated())
        .exceptionHandling(it -> it.authenticationEntryPoint(authenticationEntryPoint))
        .build();
  }
}
