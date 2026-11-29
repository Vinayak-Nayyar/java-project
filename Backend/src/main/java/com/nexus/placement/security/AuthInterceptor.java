package com.nexus.placement.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Enforces authentication and role/ownership rules on every /api request.
 * The role and ids always come from the verified token, never from the request body.
 */
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CLAIMS_ATTR = "nexus.claims";

    private static final Pattern STUDENT_PROFILE = Pattern.compile("^/api/students/profile/(\\d+)$");
    private static final Pattern STUDENT_BY_ID = Pattern.compile("^/api/students/(\\d+)$");
    private static final Pattern APPS_OF_STUDENT = Pattern.compile("^/api/applications/student/(\\d+)$");
    private static final Pattern ELIGIBLE = Pattern.compile("^/api/jobs/eligible/(\\d+)$");
    private static final Pattern RESUME_OF_STUDENT = Pattern.compile("^/api/students/(\\d+)/resume(/.*)?$");

    /** Claims of the current request, or null on public endpoints without a valid token. */
    public static TokenService.Claims claims(HttpServletRequest request) {
        return (TokenService.Claims) request.getAttribute(CLAIMS_ATTR);
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res, @NonNull Object handler)
            throws IOException {
        String method = req.getMethod();
        if ("OPTIONS".equals(method)) return true;

        String path = req.getRequestURI();
        String header = req.getHeader("Authorization");
        TokenService.Claims claims = null;
        if (header != null && header.startsWith("Bearer ")) {
            claims = TokenService.getInstance().verify(header.substring(7).trim());
            if (claims != null) req.setAttribute(CLAIMS_ATTR, claims);
        }

        if (isPublic(method, path)) return true;

        if (claims == null) {
            return deny(res, 401, "Authentication required or session expired. Please log in again.");
        }
        if (claims.isAdmin()) return true;

        if (isAdminOnly(method, path)) {
            return deny(res, 403, "This action is restricted to administrators.");
        }

        // Student ownership checks: a student may only touch their own records.
        java.util.regex.Matcher m;
        if ((m = STUDENT_PROFILE.matcher(path)).matches()) {
            return owns(res, Integer.parseInt(m.group(1)) == claims.userId());
        }
        if ((m = STUDENT_BY_ID.matcher(path)).matches()) {
            return owns(res, Integer.parseInt(m.group(1)) == claims.studentId());
        }
        if ((m = APPS_OF_STUDENT.matcher(path)).matches()) {
            return owns(res, Integer.parseInt(m.group(1)) == claims.studentId());
        }
        if ((m = ELIGIBLE.matcher(path)).matches()) {
            return owns(res, Integer.parseInt(m.group(1)) == claims.studentId());
        }
        if ((m = RESUME_OF_STUDENT.matcher(path)).matches()) {
            return owns(res, Integer.parseInt(m.group(1)) == claims.studentId());
        }
        return true;
    }

    private static boolean owns(HttpServletResponse res, boolean ok) throws IOException {
        return ok || deny(res, 403, "You can only access your own records.");
    }

    static boolean isPublic(String method, String path) {
        if (path.equals("/api/hello")) return true;
        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) return true;
        if (!"GET".equals(method)) return false;
        if (path.equals("/api/jobs") || path.equals("/api/jobs/filters") || path.equals("/api/jobs/campus")) return true;
        if (path.equals("/api/skills") || path.equals("/api/companies")) return true;
        if (path.startsWith("/api/external-jobs")) return true;
        // single job detail (Naukri uniq id or campus id), but not /jobs/eligible/**
        return path.matches("^/api/jobs/[^/]+$") || path.matches("^/api/companies/\\d+$")
                || path.matches("^/api/companies/\\d+/jobs$");
    }

    static boolean isAdminOnly(String method, String path) {
        if (path.startsWith("/api/admin/")) return true;
        if (path.equals("/api/external-jobs/sync")) return true;
        if ("GET".equals(method) && path.equals("/api/students")) return true;
        if (path.startsWith("/api/companies") && !"GET".equals(method)) return true;
        if (path.equals("/api/jobs") && "POST".equals(method)) return true;
        if (path.matches("^/api/jobs/\\d+$") && ("PUT".equals(method) || "DELETE".equals(method))) return true;
        if (path.matches("^/api/applications/job/\\d+$")) return true;
        return path.matches("^/api/applications/\\d+/status$");
    }

    private static boolean deny(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"success\":false,\"status\":" + status + ",\"message\":\"" + message + "\"}");
        return false;
    }
}
