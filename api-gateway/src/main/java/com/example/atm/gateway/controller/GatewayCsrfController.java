package com.example.atm.gateway.controller;

import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@RestController
public class GatewayCsrfController {

    @GetMapping("/api/gateway/csrf")
    public Mono<CsrfToken> getCsrfToken(
            ServerWebExchange exchange) {

        Mono<CsrfToken> csrfToken =
                exchange.getAttribute(
                        CsrfToken.class.getName()
                );

        if (csrfToken == null) {
            return Mono.error(
                    new IllegalStateException(
                            "CSRF token is not available"
                    )
            );
        }

        return csrfToken;
    }
}