package com.re.bookmanagement.web;

import jakarta.servlet.http.HttpSession;

public final class SessionUpdater {
    private SessionUpdater() {}

    public static void updateFullName(HttpSession session, String newFullName) {
        if (session == null) return;

        
        if (session.getAttribute(SessionKeys.FULL_NAME) != null) {
            session.setAttribute(SessionKeys.FULL_NAME, newFullName);
        }

        
        Object su = session.getAttribute(SessionKeys.SESSION_USER);
        if (su instanceof SessionUser sessionUser) {
            SessionUser updated = new SessionUser(
                    sessionUser.getUserId(),
                    sessionUser.getEmail(),
                    newFullName,
                    sessionUser.getRole()
            );
            session.setAttribute(SessionKeys.SESSION_USER, updated);
        }
    }
}

