package com.example.orderservice.infrastructure.security;

import com.example.common.security.KeycloakJwtConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/vouchers/public/**").permitAll()
                        .requestMatchers("/internal/**", "/v3/api-docs/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(wsAwareBearerTokenResolver())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(KeycloakJwtConverter.create())))
                .build();
    }

    private BearerTokenResolver wsAwareBearerTokenResolver() {
        DefaultBearerTokenResolver headerResolver = new DefaultBearerTokenResolver();
        DefaultBearerTokenResolver queryResolver = new DefaultBearerTokenResolver();
        queryResolver.setAllowUriQueryParameter(true);

        return request -> {
            String headerToken = headerResolver.resolve(request);
            if (headerToken != null) {
                return headerToken;
            }
            if ("/api/orders/ws".equals(request.getRequestURI())) {
                String token = request.getParameter("token");
                return (token != null && !token.isBlank()) ? token : queryResolver.resolve(request);
            }
            return null;
        };
    }
}
