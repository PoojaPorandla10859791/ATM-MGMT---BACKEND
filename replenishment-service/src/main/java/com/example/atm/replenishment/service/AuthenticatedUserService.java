package com.example.atm.replenishment.service;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.replenishment.dto.AuthenticatedUserResponse;

@Service
public class AuthenticatedUserService {

    private final RestClient restClient;

    public AuthenticatedUserService(
            RestClient.Builder builder,
            @Value("${auth.service.url:http://localhost:8089}")
            String authServiceUrl) {

        this.restClient = builder
                .baseUrl(authServiceUrl)
                .build();
    }

    // Validate session using the Authentication Service
    public AuthenticatedUserResponse getAuthenticatedUser(
            String sessionId) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication session is required");
        }

        try {
            AuthenticatedUserResponse user = restClient.get()
                    .uri("/api/auth/me")
                    .header(
                            HttpHeaders.COOKIE,
                            "JSESSIONID=" + sessionId)
                    .retrieve()
                    .body(AuthenticatedUserResponse.class);

            if (user == null
                    || user.getUserId() == null
                    || user.getUsername() == null
                    || user.getUsername().isBlank()
                    || user.getRole() == null
                    || user.getRole().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid authentication session");
            }

            return user;

        } catch (ResponseStatusException ex) {
            throw ex;

        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Session validation failed");
        }
    }
}