package com.re.bookmanagement.interceptor;

import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.web.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AuthorizationInterceptor implements HandlerInterceptor {
    private static final AntPathMatcher matcher = new AntPathMatcher();

    
    private static final List<String> PUBLIC_PATHS = List.of(
            "/login",
            "/register",
            "/auth/login",
            "/auth/register",
            "/access-denied",
            "/assets/**",
            "/css/**",
            "/js/**",
            "/images/**"
    );

    
    private static final Map<Role, List<String>> ROLE_PATHS = new LinkedHashMap<>();

    static {
        ROLE_PATHS.put(Role.CUSTOMER, List.of("/customer/**"));
        ROLE_PATHS.put(Role.STAFF, List.of("/staff/**"));
        ROLE_PATHS.put(Role.ADMIN, List.of("/admin/**"));
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = getPathWithinApp(request);

        if (isPublic(path)) {
            return true;
        }

        
        if (matcher.match("/profile/**", path)) {
            HttpSession session = request.getSession(false);
            if (!SessionAuth.isLoggedIn(session)) {
                response.sendRedirect(request.getContextPath() + "/login");
                return false;
            }
            return true;
        }

        
        Role requiredAreaRole = requiredAreaRole(path);
        if (requiredAreaRole == null) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (!SessionAuth.isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        Role userRole = SessionAuth.getRole(session);
        if (userRole == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        if (!isRoleAllowed(userRole, path)) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return false;
        }

        return true;
    }

    private boolean isRoleAllowed(Role role, String path) {
        List<String> patterns = ROLE_PATHS.get(role);
        if (patterns == null) return false;
        for (String p : patterns) {
            if (matcher.match(p, path)) return true;
        }
        return false;
    }

    private boolean isPublic(String path) {
        for (String p : PUBLIC_PATHS) {
            if (matcher.match(p, path)) return true;
        }
        return false;
    }

    private Role requiredAreaRole(String path) {
        if (matcher.match("/customer/**", path)) return Role.CUSTOMER;
        if (matcher.match("/staff/**", path)) return Role.STAFF;
        if (matcher.match("/admin/**", path)) return Role.ADMIN;
        return null;
    }

    private String getPathWithinApp(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            return uri.substring(ctx.length());
        }
        return uri;
    }
}
