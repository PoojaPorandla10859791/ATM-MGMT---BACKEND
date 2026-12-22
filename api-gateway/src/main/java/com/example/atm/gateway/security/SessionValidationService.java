package com.example.atm.gateway.security;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.atm.gateway.dto.AuthenticatedUserResponse;

import reactor.core.publisher.Mono;

@Service
public class SessionValidationService {

    private final WebClient webClient;

    public SessionValidationService(
            WebClient.Builder builder,
            @Value("${auth.service.url:http://localhost:8089}")
            String authServiceUrl) {

        this.webClient = builder
                .baseUrl(authServiceUrl)
                .build();
    }

    // Validate session and retrieve authenticated user
    public Mono<AuthenticatedUserResponse> validateSession(
            String cookieHeader) {

        if (cookieHeader == null || cookieHeader.isBlank()) {
            return Mono.empty();
        }

        return webClient.get()
                .uri("/api/auth/me")
                .header(HttpHeaders.COOKIE, cookieHeader)
                .retrieve()
                .bodyToMono(AuthenticatedUserResponse.class)
                .filter(user ->
                        user.getUserId() != null &&
                        user.getUsername() != null &&
                        user.getRole() != null
                )
                .timeout(Duration.ofSeconds(3))
                .onErrorResume(ex -> Mono.empty());
    }
}