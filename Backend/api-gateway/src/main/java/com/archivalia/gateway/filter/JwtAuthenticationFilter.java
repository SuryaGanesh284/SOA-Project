package com.archivalia.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final SecretKey key;

    // Publicly accessible paths that do not require authentication
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/v1/auth/",
            "/actuator/",
            "/eureka/"
    );

    // Routes that strictly require a valid JWT Bearer token
    private static final List<String> STRICT_PROTECTED_PATHS = List.of(
            "/api/v1/users/",
            "/api/v1/admin/"
    );

    public JwtAuthenticationFilter(
            @Value("${jwt.secret:archivaliaSuperSecretKeyForJwtSigningMustBeAtLeast256BitsLong2026}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // 1. Always allow CORS preflight requests
        if (HttpMethod.OPTIONS.equals(method)) {
            return chain.filter(exchange);
        }

        // 2. Allow openly accessible public endpoints
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        // 3. If Authorization header is provided, validate the token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                // Check expiration
                if (claims.getExpiration() != null && claims.getExpiration().before(new Date())) {
                    log.warn("JWT token expired for path: {}", path);
                    return onError(exchange, HttpStatus.UNAUTHORIZED, "JWT token has expired");
                }

                String userId = claims.get("userId", String.class);
                String role = claims.get("role", String.class);
                String email = claims.getSubject();

                // Check admin-only route authorization at the gateway perimeter
                if (path.startsWith("/api/v1/admin/") && !"ADMIN".equalsIgnoreCase(role)) {
                    log.warn("Forbidden: User {} with role {} attempted access to admin endpoint: {}", userId, role, path);
                    return onError(exchange, HttpStatus.FORBIDDEN, "Access forbidden: Requires ADMIN authority");
                }

                // Inject verified user metadata into downstream request headers
                ServerHttpRequest.Builder requestBuilder = request.mutate();
                if (userId != null) {
                    requestBuilder.header("X-User-Id", userId);
                }
                if (role != null) {
                    requestBuilder.header("X-User-Role", role);
                }
                if (email != null) {
                    requestBuilder.header("X-User-Email", email);
                }

                return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
            } catch (Exception ex) {
                log.warn("Invalid JWT signature or format on path {}: {}", path, ex.getMessage());
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Invalid JWT credentials: " + ex.getMessage());
            }
        }

        // 4. If no Authorization header is present:
        // Check if the route strictly requires authentication
        boolean isStrictProtected = isStrictProtectedPath(path);
        boolean isStateMutation = HttpMethod.POST.equals(method) || HttpMethod.PUT.equals(method) || HttpMethod.DELETE.equals(method);

        // Require auth for strict protected paths or state-mutating actions (checkout, return, payments, fine creation)
        if (isStrictProtected || (isStateMutation && !path.startsWith("/api/v1/auth/"))) {
            log.warn("Unauthorized: Missing Bearer token for protected route: {} {}", method, path);
            return onError(exchange, HttpStatus.UNAUTHORIZED, "Authorization Bearer token is required for this endpoint");
        }

        // 5. Allow public read access (e.g. GET /api/v1/books, GET /api/v1/copies)
        return chain.filter(exchange);
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private boolean isStrictProtectedPath(String path) {
        return STRICT_PROTECTED_PATHS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status, String errorMessage) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String path = exchange.getRequest().getURI().getPath();

        String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                errorMessage.replace("\"", "\\\""),
                path
        );

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return -100; // High precedence so security executes before downstream routing
    }
}
