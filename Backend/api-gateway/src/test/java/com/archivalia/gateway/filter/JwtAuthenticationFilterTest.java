package com.archivalia.gateway.filter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    private static final String SECRET = "archivaliaSuperSecretKeyForJwtSigningMustBeAtLeast256BitsLong2026";
    private JwtAuthenticationFilter filter;

    @Mock
    private GatewayFilterChain chain;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter(SECRET);
        lenient().when(chain.filter(any())).thenReturn(Mono.empty());
    }

    private String generateToken(String userId, String role, String email, long expirationMs) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        claims.put("email", email);

        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .claims(claims)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(key)
                .compact();
    }

    @Test
    @DisplayName("Public path /api/v1/auth/login should bypass filter without token")
    void testPublicPath_AllowsThroughWithoutToken() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/v1/auth/login").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain, times(1)).filter(exchange);
    }

    @Test
    @DisplayName("Protected path /api/v1/users/me should reject with 401 when token is missing")
    void testProtectedPath_MissingToken_RejectsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/users/me").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any());
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Protected path /api/v1/users/me should allow through with valid token")
    void testProtectedPath_ValidToken_AllowsThrough() {
        String token = generateToken("USR-101", "USER", "user@archivalia.test", 3600000);
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/users/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain, times(1)).filter(any());
    }

    @Test
    @DisplayName("Admin path /api/v1/admin/dashboard should reject with 403 when user is not ADMIN")
    void testAdminPath_NonAdminRole_RejectsForbidden() {
        String userToken = generateToken("USR-101", "USER", "user@archivalia.test", 3600000);
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/admin/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any());
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Admin path /api/v1/admin/dashboard should allow through when user has ADMIN role")
    void testAdminPath_AdminRole_AllowsThrough() {
        String adminToken = generateToken("ADM-001", "ADMIN", "admin@archivalia.test", 3600000);
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/admin/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain, times(1)).filter(any());
    }
}
