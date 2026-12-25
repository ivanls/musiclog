package com.ivan.musiclog.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitFilterTest {

    private final AtomicLong now = new AtomicLong(1_000_000L);
    private final RateLimitFilter filter = new RateLimitFilter(new ObjectMapper(), now::get);

    private MockHttpServletResponse post(String path, String ip) throws Exception {
        return send("POST", path, ip, null);
    }

    private MockHttpServletResponse get(String path, String ip) throws Exception {
        return send("GET", path, ip, null);
    }

    private MockHttpServletResponse patch(String path, String ip) throws Exception {
        return send("PATCH", path, ip, null);
    }

    private MockHttpServletResponse send(
            String method, String path, String remoteAddr, String forwardedFor) throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRemoteAddr(remoteAddr);
        if (forwardedFor != null) {
            request.addHeader("X-Forwarded-For", forwardedFor);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void blocksLoginAfterTenAttemptsPerIp() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertEquals(200, post("/auth/login", "1.1.1.1").getStatus());
        }

        MockHttpServletResponse blocked = post("/auth/login", "1.1.1.1");

        assertEquals(429, blocked.getStatus());
        assertEquals("60", blocked.getHeader("Retry-After"));
        assertTrue(blocked.getContentAsString().contains("Demasiados intentos"));
    }

    @Test
    void registerAllowsFiveAndUsesSeparateBucket() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertEquals(200, post("/auth/register", "2.2.2.2").getStatus());
        }
        assertEquals(429, post("/auth/register", "2.2.2.2").getStatus());

        // El límite de registro no afecta al login
        assertEquals(200, post("/auth/login", "2.2.2.2").getStatus());
    }

    @Test
    void ipIsIndependentAndWindowResets() throws Exception {
        for (int i = 0; i < 10; i++) {
            post("/auth/login", "3.3.3.3");
        }
        assertEquals(429, post("/auth/login", "3.3.3.3").getStatus());
        assertEquals(200, post("/auth/login", "4.4.4.4").getStatus());

        now.addAndGet(60_000L);
        assertEquals(200, post("/auth/login", "3.3.3.3").getStatus());
    }

    @Test
    void retryAfterCountsDown() throws Exception {
        for (int i = 0; i < 10; i++) {
            post("/auth/login", "5.5.5.5");
        }

        now.addAndGet(30_000L);
        MockHttpServletResponse blocked = post("/auth/login", "5.5.5.5");

        assertEquals(429, blocked.getStatus());
        assertEquals("30", blocked.getHeader("Retry-After"));
    }

    @Test
    void usesRightmostForwardedForIp() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertEquals(200, send("POST", "/auth/register", "10.0.0.1",
                    "9.9.9.9, 6.6.6.6").getStatus());
        }

        // Misma IP real al final, aunque cambie lo que manda el cliente
        assertEquals(429, send("POST", "/auth/register", "10.0.0.1",
                "8.8.8.8, 6.6.6.6").getStatus());

        // Otra IP real no está bloqueada
        assertEquals(200, send("POST", "/auth/register", "10.0.0.1",
                "6.6.6.6, 7.7.7.7").getStatus());
    }

    @Test
    void ignoresOtherRoutesAndMethods() throws Exception {
        for (int i = 0; i < 20; i++) {
            assertEquals(200, post("/api/spotify/search", "8.8.8.8").getStatus());
            assertEquals(200, send("GET", "/auth/login", "8.8.8.8", null).getStatus());
        }
    }

    @Test
    void blocksSpotifyAfterSixtyRequestsAcrossDifferentIds() throws Exception {
        for (int i = 0; i < 60; i++){
            assertEquals(200, get("/api/spotify/albums/id-" + i, "6.6.6.6"). getStatus());
        }
        MockHttpServletResponse blocked = get("/api/spotify/search?q=test", "6.6.6.6");
        assertEquals(429, blocked.getStatus());
        assertEquals("60", blocked.getHeader("Retry-After"));
        assertTrue(blocked.getContentAsString().contains("Demasiados intentos"));
    }

    @Test
    void spotifyLimitIsSeparatePerIpAndFromAuth() throws Exception {
        for (int i = 0; i < 60; i++){
            assertEquals(200, get("/api/spotify/albums/id-" + i, "6.6.6.6"). getStatus());
        }
        MockHttpServletResponse blocked = get("/api/spotify/search?q=test", "6.6.6.6");
        assertEquals(429, blocked.getStatus());
        assertEquals("60", blocked.getHeader("Retry-After"));
        assertTrue(blocked.getContentAsString().contains("Demasiados intentos"));

        MockHttpServletResponse getRequest = get("/api/spotify/albums/x", "7.7.7.7");
        assertEquals(200, getRequest.getStatus());

        MockHttpServletResponse postRequest = post("/auth/login", "6.6.6.6");
        assertEquals(200, postRequest.getStatus());
    }

    @Test
    void doesNotMatchLookalikePaths() throws Exception {
        for (int i = 0; i < 70; i++){
            assertEquals(200, get("/api/spotifyfoo/albums/id-" + i, "6.6.6.6"). getStatus());
        }
        MockHttpServletResponse blocked = get("/api/spotify/search?q=test", "6.6.6.6");
        assertEquals(200, get("/api/spotify/search?q=test", "6.6.6.6").getStatus());
    }

    @Test
    void blocksPasswordChangeAfterFiveAttemptsPerIp() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertEquals(200, patch("/auth/me/password", "9.9.9.9").getStatus());
        }

        MockHttpServletResponse blocked = patch("/auth/me/password", "9.9.9.9");
        assertEquals(429, blocked.getStatus());
        assertEquals("60", blocked.getHeader("Retry-After"));
        assertTrue(blocked.getContentAsString().contains("Demasiados intentos"));

        // El límite de cambio de contraseña no afecta al login
        assertEquals(200, post("/auth/login", "9.9.9.9").getStatus());
    }
}