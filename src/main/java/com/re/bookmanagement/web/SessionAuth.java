package com.re.bookmanagement.web;

import com.re.bookmanagement.model.entity.Role;
import jakarta.servlet.http.HttpSession;

public final class SessionAuth {
    private SessionAuth() {}

    public static boolean isLoggedIn(HttpSession session) {
        return session != null && (getRole(session) != null) && (getUserId(session) != null);
    }

    public static Long getUserId(HttpSession session) {
        if (session == null) return null;

        Object v = session.getAttribute(SessionKeys.USER_ID);
        if (v instanceof Long l) return l;
        if (v instanceof Integer i) return i.longValue();
        if (v instanceof String s) {
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException ignored) {
            }
        }

        
        Object su = session.getAttribute(SessionKeys.SESSION_USER);
        if (su instanceof SessionUser sessionUser) {
            return sessionUser.getUserId();
        }

        return null;
    }

    public static Role getRole(HttpSession session) {
        if (session == null) return null;

        Object v = session.getAttribute(SessionKeys.ROLE);
        if (v instanceof Role r) return r;
        if (v instanceof String s) {
            try {
                return Role.valueOf(s);
            } catch (IllegalArgumentException ignored) {
            }
        }

        
        Object su = session.getAttribute(SessionKeys.SESSION_USER);
        if (su instanceof SessionUser sessionUser) {
            return sessionUser.getRole();
        }

        return null;
    }
}

