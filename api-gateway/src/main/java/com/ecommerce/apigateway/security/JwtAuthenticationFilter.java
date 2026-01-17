package com.ecommerce.apigateway.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global JWT Authentication Filter for API Gateway
 * 
 * This filter:
 * 1. Intercepts all incoming requests
 * 2. Checks if the path requires authentication
 * 3. Validates JWT token for protected endpoints
 * 4. Adds user context headers (X-User-Id, X-User-Email, X-User-Role) to
 * downstream requests
 * 5. Blocks unauthorized requests
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    @Value("${gateway.public-paths:}")
    private List<String> publicPaths;

    // Header constants
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_EMAIL = "X-User-Email";
    public static final String HEADER_USER_ROLE = "X-User-Role";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        String method = request.getMethod().name();

        log.debug("Processing request: {} {}", method, path);

        // Check if path is public
        if (isPublicPath(path, method)) {
            log.debug("Public path accessed: {}", path);
            return chain.filter(exchange);
        }

        // Check for Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header for path: {}", path);
            return onUnauthorized(exchange, "Missing or invalid Authorization header");
        }

        // Extract and validate token
        String token = authHeader.substring(7);

        if (!jwtUtil.validateToken(token)) {
            log.warn("Invalid JWT token for path: {}", path);
            return onUnauthorized(exchange, "Invalid or expired token");
        }

        // Extract user info from token
        try {
            Long userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);

            log.debug("Authenticated user: {} (ID: {}, Role: {})", email, userId, role);

            // Add user context headers to downstream request
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header(HEADER_USER_ID, String.valueOf(userId))
                    .header(HEADER_USER_EMAIL, email)
                    .header(HEADER_USER_ROLE, role)
                    .build();

            // Continue with modified request
            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            log.error("Error extracting user info from token: {}", e.getMessage());
            return onUnauthorized(exchange, "Error processing token");
        }
    }

    /**
     * Check if the path is public (no authentication required)
     */
    private boolean isPublicPath(String path, String method) {
        // Auth endpoints are always public
        if (path.startsWith("/api/auth/")) {
            return true;
        }

        // GET products is public (anyone can view products)
        if (path.startsWith("/api/products") && "GET".equals(method)) {
            return true;
        }

        // Health check endpoints
        if (path.contains("/health") || path.contains("/actuator")) {
            return true;
        }

        // Check configured public paths
        if (publicPaths != null) {
            for (String publicPath : publicPaths) {
                if (path.startsWith(publicPath)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Return 401 Unauthorized response
     */
    private Mono<Void> onUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");

        String body = String.format("{\"success\":false,\"message\":\"%s\"}", message);

        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }

    @Override
    public int getOrder() {
        // Run this filter first (before other filters)
        return -100;
    }
}
