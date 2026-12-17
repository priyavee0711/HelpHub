package com.helphub.web;

import com.helphub.model.Need;
import com.helphub.model.Role;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Small helper for reading the logged-in user from the session and checking permissions. */
public final class Auth {
    public static final String USER_ID = "userId";
    public static final String USER_NAME = "userName";
    public static final String USER_ROLE = "userRole";

    private Auth() { }

    public static boolean loggedIn(HttpSession session) { return session.getAttribute(USER_ID) != null; }
    public static Long userId(HttpSession session) { return (Long) session.getAttribute(USER_ID); }
    public static Role role(HttpSession session) { return (Role) session.getAttribute(USER_ROLE); }

    /** Only lets the given role continue; everyone else gets a 403 page. */
    public static void requireRole(HttpSession session, Role role) {
        if (role(session) != role) {
            throw forbidden();
        }
    }

    /** True if the logged-in user is the organisation that owns this need. */
    public static boolean ownsNeed(HttpSession session, Need need) {
        return role(session) == Role.ORGANISATION
                && need.getOrganisation().getId().equals(userId(session));
    }

    public static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to do that.");
    }

    public static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "We could not find that page or record.");
    }
}
