package com.example.atm.auth.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

import com.example.atm.auth.service.AuditLoggingService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuditLogoutHandler implements LogoutHandler {

    private final AuditLoggingService auditLoggingService;

    public AuditLogoutHandler(
            AuditLoggingService auditLoggingService) {

        this.auditLoggingService = auditLoggingService;
    }

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {

        if (authentication != null &&
                authentication.isAuthenticated()) {

            auditLoggingService.logEvent(
                    authentication.getName(),
                    "LOGOUT",
                    "USER",
                    null,
                    "User logged out successfully",
                    "SUCCESS"
            );
        }
    }
}