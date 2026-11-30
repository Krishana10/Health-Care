package com.ankit.HealthCare_Backend.JWT;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Base64;

import com.ankit.HealthCare_Backend.Config.AppProperties;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtServiceTest {

    @Test
    void acceptsStandardBase64SigningKeys() {
        assertTokenWorks(Base64.getEncoder().encodeToString(new byte[32]));
    }

    @Test
    void acceptsBase64UrlSigningKeys() {
        byte[] secretBytes = new byte[32];
        java.util.Arrays.fill(secretBytes, (byte) 0xFF);
        String secret = Base64.getUrlEncoder().withoutPadding().encodeToString(secretBytes);

        assertTokenWorks(secret);
    }

    private void assertTokenWorks(String secret) {
        AppProperties properties = new AppProperties();
        properties.getJwt().setSecret(secret);
        JwtService jwtService = new JwtService(properties);
        UserDetails user = User.withUsername("test@example.test")
                .password("unused-test-hash")
                .authorities("ROLE_ADMIN")
                .build();

        String token = jwtService.generateToken(user);

        assertEquals(user.getUsername(), jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }
}
