package com.example.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${springdoc.swagger-ui.enabled:false}") boolean swaggerEnabled) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    // Hồ sơ cửa hàng & sản phẩm của chính chủ shop phải xác thực
                    auth.requestMatchers("/api/catalog/stores/me", "/api/catalog/products/me").authenticated()
                            // Khách vãng lai vẫn xem được danh mục, cửa hàng, sản phẩm, voucher công khai và media
                            .requestMatchers(HttpMethod.GET, "/api/catalog/**", "/api/vouchers/public/**", "/demo-media/**").permitAll()
                            // Cho phép đăng ký, đăng nhập và /error không cần token
                            .requestMatchers("/api/auth/**", "/error").permitAll();
                    if (swaggerEnabled) {
                        auth.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll();
                    }
                    // Các API còn lại (bao gồm WebSocket /api/orders/ws) yêu cầu JWT hợp lệ từ Keycloak
                    auth.anyRequest().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(wsAwareBearerTokenResolver())
                        .jwt(Customizer.withDefaults()))
                .build();
    }

    /** Cho phép lấy ?token=... khi handshake WebSocket từ trình duyệt (vốn không gửi được Authorization header). */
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
