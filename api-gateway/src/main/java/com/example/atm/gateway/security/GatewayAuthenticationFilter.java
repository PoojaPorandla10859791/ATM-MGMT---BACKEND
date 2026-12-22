package com.example.atm.gateway.security;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.example.atm.gateway.dto.AuthenticatedUserResponse;

import reactor.core.publisher.Mono;

@Component
public class GatewayAuthenticationFilter
        implements GlobalFilter, Ordered {

    private final SessionValidationService sessionValidationService;

    public GatewayAuthenticationFilter(
            SessionValidationService sessionValidationService) {

        this.sessionValidationService = sessionValidationService;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path = exchange.getRequest().getPath().value();
        HttpMethod method = exchange.getRequest().getMethod();

        // Authentication endpoints are handled by auth-service
        if (matchesPath(path, "/api/auth")) {
            return chain.filter(exchange);
        }

        // Gateway CSRF token endpoint
        if (path.equals("/api/gateway/csrf")
                && method == HttpMethod.GET) {
            return chain.filter(exchange);
        }

        // Audit authorization is enforced by auth-service
        if (matchesPath(path, "/api/audit-events")) {
            return chain.filter(exchange);
        }

        // Only configured ATM API paths are supported
        if (!isKnownAtmPath(path)) {
            return forbidden(exchange);
        }

        // Extract the JSESSIONID cookie
        String sessionId = exchange.getRequest()
                .getCookies()
                .getFirst("JSESSIONID") != null
                ? exchange.getRequest()
                        .getCookies()
                        .getFirst("JSESSIONID")
                        .getValue()
                : null;

        if (sessionId == null || sessionId.isBlank()) {
            return unauthorized(exchange);
        }

        String cookieHeader = "JSESSIONID=" + sessionId;

        // Validate session through Authentication Service
        return sessionValidationService
                .validateSession(cookieHeader)
                .flatMap(user -> {

                    if (!isAuthorized(path, method, user)) {
                        return forbidden(exchange);
                    }

                    return chain.filter(exchange);
                })
                .switchIfEmpty(Mono.defer(() ->
                        unauthorized(exchange)));
    }

    // Match an exact path or its child endpoints
    private boolean matchesPath(String path, String basePath) {

        return path.equals(basePath)
                || path.startsWith(basePath + "/");
    }

    // Check whether the request belongs to a known ATM API
    private boolean isKnownAtmPath(String path) {

        return matchesPath(path, "/api/atms")
                || matchesPath(path, "/api/monitoring/atms")
                || matchesPath(path, "/api/cash")
                || matchesPath(path, "/api/replenishment-requests")
                || matchesPath(path, "/api/transactions")
                || matchesPath(path, "/api/fault-tickets")
                || matchesPath(path, "/api/reconciliation")
                || matchesPath(path, "/api/reconciliation-runs")
                || matchesPath(path, "/api/alerts");
    }

    // Role-based and HTTP method-based authorization
    private boolean isAuthorized(
            String path,
            HttpMethod method,
            AuthenticatedUserResponse user) {

        if (user == null || user.getRole() == null) {
            return false;
        }

        String role = user.getRole();

        // ADMIN: All known ATM APIs
        if ("ADMIN".equals(role)) {
            return true;
        }

        // AUDITOR: Read-only access
        if ("AUDITOR".equals(role)) {

            return method == HttpMethod.GET
                    && (
                        matchesPath(path, "/api/atms")
                        || matchesPath(path, "/api/transactions")
                        || matchesPath(path, "/api/reconciliation")
                        || matchesPath(path, "/api/reconciliation-runs")
                        || matchesPath(path, "/api/alerts")
                    );
        }

        // OPERATOR: Read ATM, monitoring, and cash data
        if ("OPERATOR".equals(role)) {

            return method == HttpMethod.GET
                    && (
                        matchesPath(path, "/api/atms")
                        || matchesPath(path, "/api/monitoring/atms")
                        || matchesPath(path, "/api/cash")
                        || matchesPath(path, "/api/alerts")
                    );
        }

        // APPROVER: View and approve replenishment requests
        if ("APPROVER".equals(role)) {

            if (!matchesPath(
                    path, "/api/replenishment-requests")) {
                return false;
            }

            if (method == HttpMethod.GET) {
                return true;
            }

            return method == HttpMethod.POST
                    && path.matches(
                        "^/api/replenishment-requests/[^/]+/approve$"
                    );
        }

        // TECHNICIAN: Read and update fault tickets
        if ("TECHNICIAN".equals(role)) {

            if (!matchesPath(path, "/api/fault-tickets")) {
                return false;
            }

            return method == HttpMethod.GET
                    || method == HttpMethod.PUT
                    || method == HttpMethod.PATCH;
        }

        // Deny access to unknown roles
        return false;
    }

    // Return 401 Unauthorized
    private Mono<Void> unauthorized(ServerWebExchange exchange) {

        exchange.getResponse()
                .setStatusCode(HttpStatus.UNAUTHORIZED);

        return exchange.getResponse().setComplete();
    }

    // Return 403 Forbidden
    private Mono<Void> forbidden(ServerWebExchange exchange) {

        exchange.getResponse()
                .setStatusCode(HttpStatus.FORBIDDEN);

        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}