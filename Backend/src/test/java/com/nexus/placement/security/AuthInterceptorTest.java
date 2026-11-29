package com.nexus.placement.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class AuthInterceptorTest {

    private final AuthInterceptor interceptor = new AuthInterceptor();
    private final TokenService tokens = TokenService.getInstance();

    private int call(String method, String path, String token) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest(method, path);
        if (token != null) req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();
        boolean allowed = interceptor.preHandle(req, res, new Object());
        return allowed ? 200 : res.getStatus();
    }

    @Test
    void publicEndpointsNeedNoToken() throws Exception {
        assertEquals(200, call("GET", "/api/jobs", null));
        assertEquals(200, call("GET", "/api/jobs/filters", null));
        assertEquals(200, call("GET", "/api/jobs/abc123def", null));
        assertEquals(200, call("POST", "/api/auth/login", null));
        assertEquals(200, call("GET", "/api/external-jobs", null));
    }

    @Test
    void protectedEndpointsRequireToken() throws Exception {
        assertEquals(401, call("GET", "/api/applications/student/1", null));
        assertEquals(401, call("PUT", "/api/applications/5/status", null));
        assertEquals(401, call("GET", "/api/jobs/eligible/1", null));
        assertEquals(401, call("GET", "/api/admin/stats", "not-a-token"));
    }

    @Test
    void studentCannotUseAdminEndpoints() throws Exception {
        String t = tokens.issue(10, 4, "STUDENT");
        assertEquals(403, call("PUT", "/api/applications/5/status", t));
        assertEquals(403, call("POST", "/api/jobs", t));
        assertEquals(403, call("DELETE", "/api/companies/2", t));
        assertEquals(403, call("GET", "/api/students", t));
        assertEquals(403, call("GET", "/api/admin/stats", t));
        assertEquals(403, call("GET", "/api/applications/job/3", t));
    }

    @Test
    void studentCanOnlyReachOwnRecords() throws Exception {
        String t = tokens.issue(10, 4, "STUDENT");
        assertEquals(200, call("GET", "/api/applications/student/4", t));
        assertEquals(403, call("GET", "/api/applications/student/5", t));
        assertEquals(200, call("PUT", "/api/students/profile/10", t));
        assertEquals(403, call("PUT", "/api/students/profile/11", t));
        assertEquals(403, call("GET", "/api/students/9", t));
        assertEquals(200, call("GET", "/api/jobs/eligible/4", t));
        assertEquals(403, call("GET", "/api/jobs/eligible/9", t));
    }

    @Test
    void adminCanUseAdminEndpoints() throws Exception {
        String t = tokens.issue(1, -1, "ADMIN");
        assertEquals(200, call("PUT", "/api/applications/5/status", t));
        assertEquals(200, call("GET", "/api/admin/stats", t));
        assertEquals(200, call("POST", "/api/jobs", t));
    }
}
