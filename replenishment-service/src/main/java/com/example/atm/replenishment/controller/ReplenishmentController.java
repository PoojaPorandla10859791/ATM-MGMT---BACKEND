package com.example.atm.replenishment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.replenishment.dto.AuthenticatedUserResponse;
import com.example.atm.replenishment.dto.CreateReplenishmentRequest;
import com.example.atm.replenishment.dto.ReplenishmentResponse;
import com.example.atm.replenishment.dto.ScheduleReplenishmentRequest;
import com.example.atm.replenishment.dto.VerifyReplenishmentRequest;
import com.example.atm.replenishment.service.AuthenticatedUserService;
import com.example.atm.replenishment.service.ReplenishmentService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/replenishment-requests")
public class ReplenishmentController {

    private final ReplenishmentService replenishmentService;
    private final AuthenticatedUserService authenticatedUserService;

    public ReplenishmentController(
            ReplenishmentService replenishmentService,
            AuthenticatedUserService authenticatedUserService) {

        this.replenishmentService = replenishmentService;
        this.authenticatedUserService = authenticatedUserService;
    }

    // API 1: Create request
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReplenishmentResponse createRequest(
            @Valid @RequestBody CreateReplenishmentRequest request,
            HttpServletRequest httpRequest) {

        AuthenticatedUserResponse user =
                getAuthenticatedUser(httpRequest);

        return replenishmentService.createRequest(
                request,
                user.getUsername(),
                user.getRole());
    }

    // API 2: List requests
    @GetMapping
    public List<ReplenishmentResponse> getAllRequests() {

        return replenishmentService.getAllRequests();
    }

    // API 3: Get request by ID
    @GetMapping("/{id}")
    public ReplenishmentResponse getRequestById(
            @PathVariable Long id) {

        return replenishmentService.getRequestById(id);
    }

    // API 4: Approve request
    @PostMapping("/{id}/approve")
    public ReplenishmentResponse approveRequest(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        AuthenticatedUserResponse user =
                getAuthenticatedUser(httpRequest);

        return replenishmentService.approveRequest(
                id,
                user.getUsername(),
                user.getRole());
    }

    // API 5: Schedule request
    @PostMapping("/{id}/schedule")
    public ReplenishmentResponse scheduleRequest(
            @PathVariable Long id,
            @Valid @RequestBody ScheduleReplenishmentRequest request,
            HttpServletRequest httpRequest) {

        AuthenticatedUserResponse user =
                getAuthenticatedUser(httpRequest);

        return replenishmentService.scheduleRequest(
                id,
                request,
                user.getUsername(),
                user.getRole());
    }

    // API 6: Dispatch request
    @PostMapping("/{id}/dispatch")
    public ReplenishmentResponse dispatchRequest(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        AuthenticatedUserResponse user =
                getAuthenticatedUser(httpRequest);

        return replenishmentService.dispatchRequest(
                id,
                user.getUsername(),
                user.getRole());
    }

    // API 7: Verify cash loading
    @PostMapping("/{id}/verify")
    public ReplenishmentResponse verifyRequest(
            @PathVariable Long id,
            @Valid @RequestBody VerifyReplenishmentRequest request,
            HttpServletRequest httpRequest) {

        AuthenticatedUserResponse user =
                getAuthenticatedUser(httpRequest);

        return replenishmentService.verifyRequest(
                id,
                request,
                user.getUsername(),
                user.getRole());
    }

    // API 8: Cancel request
    @PostMapping("/{id}/cancel")
    public ReplenishmentResponse cancelRequest(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        AuthenticatedUserResponse user =
                getAuthenticatedUser(httpRequest);

        return replenishmentService.cancelRequest(
                id,
                user.getUsername(),
                user.getRole());
    }

    // Validate user session through Authentication Service
    private AuthenticatedUserResponse getAuthenticatedUser(
            HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication session is required");
        }

        for (Cookie cookie : cookies) {

            if ("JSESSIONID".equals(cookie.getName())) {
                return authenticatedUserService
                        .getAuthenticatedUser(cookie.getValue());
            }
        }

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Authentication session is required");
    }
}