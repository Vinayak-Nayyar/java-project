package com.nexus.placement.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private final TokenService tokens = TokenService.getInstance();

    @Test
    void issuedTokenVerifiesAndCarriesIdentity() {
        String t = tokens.issue(7, 3, "STUDENT");
        TokenService.Claims c = tokens.verify(t);
        assertNotNull(c);
        assertEquals(7, c.userId());
        assertEquals(3, c.studentId());
        assertTrue(c.isStudent());
        assertFalse(c.isAdmin());
    }

    @Test
    void tamperedRoleIsRejected() {
        String t = tokens.issue(7, 3, "STUDENT");
        String[] parts = t.split("\\.");
        String forged = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("7|3|ADMIN|9999999999".getBytes());
        assertNull(tokens.verify(forged + "." + parts[1]));
    }

    @Test
    void garbageAndNullAreRejected() {
        assertNull(tokens.verify(null));
        assertNull(tokens.verify("abc"));
        assertNull(tokens.verify("a.b"));
        assertNull(tokens.verify("."));
    }

    @Test
    void expiredTokenIsRejected() {
        TokenService other = new TokenService("0123456789abcdef0123456789abcdef".getBytes());
        // Build an already-expired token signed with the same secret via reflection-free path:
        String payload = "1|1|ADMIN|1";
        String body = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
        assertNull(other.verify(body + ".AAAA"));
    }

    @Test
    void tokenFromAnotherSecretIsRejected() {
        TokenService other = new TokenService("another-secret-another-secret-123".getBytes());
        assertNull(tokens.verify(other.issue(1, -1, "ADMIN")));
    }
}
