package com.nexus.placement.security;

import com.nexus.placement.util.AppLogger;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Issues and verifies signed, expiring login tokens (HMAC-SHA256).
 * Token format: base64url(payload) + "." + base64url(signature)
 * payload: userId|studentId|ROLE|expiryEpochSeconds
 *
 * The signing secret comes from the NEXUS_AUTH_SECRET environment variable.
 * If it is missing, a random secret is generated at startup, so tokens stop
 * working after a restart (acceptable for local development, logged as a warning).
 */
public final class TokenService {

    public static final long TTL_SECONDS = 8 * 60 * 60; // 8 hours

    /** Verified identity extracted from a token. */
    public record Claims(int userId, int studentId, String role, long expiresAt) {
        public boolean isAdmin() { return "ADMIN".equals(role); }
        public boolean isStudent() { return "STUDENT".equals(role); }
    }

    private static final TokenService INSTANCE = new TokenService(resolveSecret());

    private final byte[] secret;

    TokenService(byte[] secret) {
        this.secret = secret;
    }

    public static TokenService getInstance() {
        return INSTANCE;
    }

    private static byte[] resolveSecret() {
        String env = System.getenv("NEXUS_AUTH_SECRET");
        if (env != null && env.trim().length() >= 16) {
            return env.trim().getBytes(StandardCharsets.UTF_8);
        }
        AppLogger.warning("[TokenService] NEXUS_AUTH_SECRET is not set (or shorter than 16 chars). "
                + "Using a random per-run secret: users must log in again after every backend restart.");
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        return random;
    }

    public String issue(int userId, int studentId, String role) {
        long exp = System.currentTimeMillis() / 1000 + TTL_SECONDS;
        String payload = userId + "|" + studentId + "|" + role + "|" + exp;
        String body = b64(payload.getBytes(StandardCharsets.UTF_8));
        return body + "." + b64(sign(body));
    }

    /** Returns verified claims, or null when the token is missing, tampered with, or expired. */
    public Claims verify(String token) {
        if (token == null) return null;
        int dot = token.indexOf('.');
        if (dot <= 0 || dot == token.length() - 1) return null;
        String body = token.substring(0, dot);
        byte[] given;
        try {
            given = Base64.getUrlDecoder().decode(token.substring(dot + 1));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (!MessageDigest.isEqual(sign(body), given)) return null;
        try {
            String payload = new String(Base64.getUrlDecoder().decode(body), StandardCharsets.UTF_8);
            String[] p = payload.split("\\|");
            if (p.length != 4) return null;
            long exp = Long.parseLong(p[3]);
            if (exp < System.currentTimeMillis() / 1000) return null;
            String role = p[2];
            if (!"ADMIN".equals(role) && !"STUDENT".equals(role)) return null;
            return new Claims(Integer.parseInt(p[0]), Integer.parseInt(p[1]), role, exp);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private byte[] sign(String body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC unavailable", e);
        }
    }

    private static String b64(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }
}
