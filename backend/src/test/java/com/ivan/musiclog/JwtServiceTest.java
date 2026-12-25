package com.ivan.musiclog;

import com.ivan.musiclog.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();

        String secret = Base64.getEncoder().encodeToString(
                "clave-super-secreta-para-tests-con-mas-de-32-bytes"
                        .getBytes(StandardCharsets.UTF_8)
        );

        setField("secretKey", secret);
        setField("jwtExpiration", 86_400_000L);
    }

    private void setField(String name, Object value) throws Exception {
        Field field = JwtService.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(jwtService, value);
    }

    private UserDetails userDetails(String username) {
        return org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("encodedPassword123")
                .authorities("USER")
                .build();
    }

    @Test
    void generateTokenShouldExposeUsernameAsSubjectAndFutureExpiration() {

        String token = jwtService.generateToken(userDetails("ivan"));

        assertNotNull(token);
        assertEquals("ivan", jwtService.extractUsername(token));

        Date expiration = jwtService.extractClaim(token, Claims::getExpiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void isTokenValidShouldReturnTrueForMatchingUser() {

        String token = jwtService.generateToken(userDetails("ivan"));

        assertTrue(jwtService.isTokenValid(token, userDetails("ivan")));
    }

    @Test
    void isTokenValidShouldReturnFalseForDifferentUser() {

        String token = jwtService.generateToken(userDetails("ivan"));

        assertFalse(jwtService.isTokenValid(token, userDetails("otro")));
    }

    @Test
    void isTokenValidShouldReturnFalseWhenTokenIsExpired() throws Exception {

        setField("jwtExpiration", -1_000L);
        String token = jwtService.generateToken(userDetails("ivan"));

        assertFalse(jwtService.isTokenValid(token, userDetails("ivan")));
    }

    @Test
    void rejectsJweTokenBeforeParsing() {
        String jwe = "eyJhbGciOiJSU0EtT0FFUCIsImVuYyI6IkExMjhHQ00iLCJ6aXAiOiJERUYifQ"
                + ".encryptedKey.iv.ciphertext.tag";

        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername(jwe));
    }

    @Test
    void rejectsOversizedToken() {
        String oversized = "a".repeat(2049);

        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername(oversized));
    }

    @Test
    void rejectsTokenWithEmptyParts() {
        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername("a..b"));
        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername(".b.c"));
        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername("a.b."));
    }
}
