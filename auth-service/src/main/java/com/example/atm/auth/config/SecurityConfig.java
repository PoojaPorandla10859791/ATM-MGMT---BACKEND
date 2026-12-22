package com.example.atm.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Configuration
public class SecurityConfig {
	private final AuditLogoutHandler auditLogoutHandler;

	public SecurityConfig(AuditLogoutHandler auditLogoutHandler) {
	    this.auditLogoutHandler = auditLogoutHandler;
	}

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/csrf"
                ).permitAll()

                .requestMatchers(
                    "/actuator/health",
                		"/error"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/audit-events"
                ).hasAnyRole("ADMIN", "AUDITOR")

                .anyRequest().authenticated()
            )

            .csrf(csrf -> csrf
            	    .csrfTokenRepository(
            	        CookieCsrfTokenRepository.withHttpOnlyFalse()
            	    )
            	    .csrfTokenRequestHandler(
            	        new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler()
            	    )
            	)
            .logout(logout -> logout
            	    .logoutUrl("/api/auth/logout")

            	    // Record logout before clearing the session
            	    .addLogoutHandler(auditLogoutHandler)

            	    .invalidateHttpSession(true)
            	    .clearAuthentication(true)
            	    .deleteCookies("JSESSIONID", "XSRF-TOKEN")

            	    .logoutSuccessHandler((request, response, authentication) -> {
            	        response.setStatus(200);
            	    })
            	);
            	

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @RestController
    public static class CsrfController {

        @GetMapping("/api/auth/csrf")
        public CsrfToken csrf(CsrfToken token) {
            return token;
        }
    }
}