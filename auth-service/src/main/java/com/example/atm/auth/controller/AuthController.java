package com.example.atm.auth.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import com.example.atm.auth.dto.LoginRequest;
import com.example.atm.auth.dto.LoginResponse;
import com.example.atm.auth.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final HttpSessionSecurityContextRepository
            securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // API 1: Login
    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        // Authenticate username and password
        Authentication authentication =
                authService.authenticate(request);

        // Create or retrieve the HTTP session
        HttpSession session = httpRequest.getSession(true);

        // Rotate the session ID to prevent session fixation
        httpRequest.changeSessionId();

        // Create a new security context
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        // Store authentication in current request context
        SecurityContextHolder.setContext(context);

        // Persist authentication in HTTP session
        securityContextRepository.saveContext(
                context,
                httpRequest,
                httpResponse
        );

        // Return authenticated user details
        return authService.completeLogin(authentication);
    }

    // API 2: Get currently authenticated user
    @GetMapping("/me")
    public LoginResponse getCurrentUser(
            Authentication authentication) {

        return authService.getCurrentUser(authentication);
    }
}