package com.example.atm.auth.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.auth.dto.LoginRequest;
import com.example.atm.auth.dto.LoginResponse;
import com.example.atm.auth.entity.AppUser;
import com.example.atm.auth.repository.AppUserRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final AuditLoggingService auditLoggingService;

    public AuthService(
            AuthenticationManager authenticationManager,
            AppUserRepository userRepository,
            AuditLoggingService auditLoggingService) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.auditLoggingService = auditLoggingService;
    }

    // Authenticate credentials
    public Authentication authenticate(LoginRequest request) {

        if (request == null ||
                request.getUsername() == null ||
                request.getUsername().isBlank() ||
                request.getPassword() == null ||
                request.getPassword().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username and password are required");
        }

        String username = request.getUsername().trim();

        try {

            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            request.getPassword()));

        } catch (AuthenticationException ex) {

            // Record failed login attempt
            auditLoggingService.logEvent(
                    username,
                    "LOGIN",
                    "USER",
                    null,
                    "Invalid username or password",
                    "FAILURE"
            );

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password");
        }
    }

    // Record successful login and prepare response
    @Transactional
    public LoginResponse completeLogin(Authentication authentication) {

        AppUser user = findUser(authentication.getName());

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Record successful login
        auditLoggingService.logEvent(
                user.getUsername(),
                "LOGIN",
                "USER",
                String.valueOf(user.getUserId()),
                "User logged in successfully",
                "SUCCESS"
        );

        return buildResponse(user, "Login successful");
    }

    // Retrieve authenticated user
    @Transactional(readOnly = true)
    public LoginResponse getCurrentUser(Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated");
        }

        AppUser user = findUser(authentication.getName());

        return buildResponse(user, "Authenticated user");
    }

    private AppUser findUser(String username) {

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));
    }

    private LoginResponse buildResponse(
            AppUser user, String message) {

        LoginResponse response = new LoginResponse();

        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setMessage(message);

        return response;
    }
}