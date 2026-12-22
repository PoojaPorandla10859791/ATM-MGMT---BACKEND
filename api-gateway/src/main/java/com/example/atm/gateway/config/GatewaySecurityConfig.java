package com.example.atm.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher;

@Configuration
public class GatewaySecurityConfig {

    @Bean
    public CookieServerCsrfTokenRepository gatewayCsrfTokenRepository() {

        CookieServerCsrfTokenRepository repository =
                CookieServerCsrfTokenRepository.withHttpOnlyFalse();

        // Separate gateway CSRF cookie
        repository.setCookieName("GATEWAY-XSRF-TOKEN");

        // Separate gateway CSRF header
        repository.setHeaderName("X-GATEWAY-XSRF-TOKEN");

        repository.setCookiePath("/");

        return repository;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            CookieServerCsrfTokenRepository gatewayCsrfTokenRepository) {

        return http

                .authorizeExchange(exchange -> exchange

                        .pathMatchers("/api/auth/**")
                        .permitAll()

                        .pathMatchers(
                                "/api/audit-events",
                                "/api/audit-events/**")
                        .permitAll()

                        // Gateway CSRF endpoint
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/gateway/csrf")
                        .permitAll()

                        .anyExchange()
                        .permitAll()
                )

                .csrf(csrf -> csrf

                        .csrfTokenRepository(
                                gatewayCsrfTokenRepository
                        )

                        .requireCsrfProtectionMatcher(exchange -> {

                            String path = exchange.getRequest()
                                    .getPath()
                                    .value();

                            // Auth service handles its own CSRF
                            if (path.startsWith("/api/auth/")) {
                                return ServerWebExchangeMatcher
                                        .MatchResult.notMatch();
                            }

                            HttpMethod method =
                                    exchange.getRequest().getMethod();

                            boolean requiresCsrf =
                                    method == HttpMethod.POST ||
                                    method == HttpMethod.PUT ||
                                    method == HttpMethod.PATCH ||
                                    method == HttpMethod.DELETE;

                            if (requiresCsrf) {
                                return ServerWebExchangeMatcher
                                        .MatchResult.match();
                            }

                            return ServerWebExchangeMatcher
                                    .MatchResult.notMatch();
                        })
                )

                .build();
    }
}