package com.krit.leave_planner_backend.service;

import com.krit.leave_planner_backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-secret-that-is-longer-than-32-characters";

    @Test
    void tokenCarriesTheUser() {
        JwtService service = new JwtService(SECRET, Duration.ofHours(1));

        Claims claims = service.extractClaims(service.generateToken(user(1)));

        assertThat(claims.getSubject()).isEqualTo("user@demo.com");
        assertThat(claims.get("userId", Integer.class)).isEqualTo(7);
        assertThat(claims.get("manager", Boolean.class)).isTrue();
    }

    @Test
    void missingManagerAccessMeansNotAManager() {
        JwtService service = new JwtService(SECRET, Duration.ofHours(1));

        Claims claims = service.extractClaims(service.generateToken(user(null)));

        assertThat(claims.get("manager", Boolean.class)).isFalse();
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService service = new JwtService(SECRET, Duration.ofMinutes(-1));
        String token = service.generateToken(user(0));

        assertThatThrownBy(() -> service.extractClaims(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtService service = new JwtService(SECRET, Duration.ofHours(1));
        String forged = new JwtService("another-secret-that-is-also-32-characters", Duration.ofHours(1))
                .generateToken(user(1));

        assertThatThrownBy(() -> service.extractClaims(forged)).isInstanceOf(JwtException.class);
    }

    @Test
    void shortSecretStopsTheApp() {
        assertThatThrownBy(() -> new JwtService("too-short", Duration.ofHours(1)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }

    private static User user(Integer managerAccess) {
        User user = new User();
        user.setId(7);
        user.setEmail("user@demo.com");
        user.setManagerAccess(managerAccess);
        return user;
    }
}
