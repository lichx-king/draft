package backend.controls;

import java.util.Optional;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/*
 * Design Decision (Dedicated Session Helper for SRP instead of a multi-class Auth Pattern):
 *   - Rationale: AIMS uses a single HTTP-session mechanism shared with the customer cart. Encapsulating
 *     manager session state (session rotation on login, selective attribute removal on logout, and
 *     lookup) in one component removes duplicated session logic from AuthController and ManagerAuthConfig
 *     without over-engineering an AuthenticationStrategy hierarchy.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Solely manages the Product Manager login state inside HttpSession.
 */
/*
 * Coupling:
 *   - HttpServletRequest, HttpSession: Stamp coupling. Rotates session ID and reads/writes MANAGER_ID.
 * Cohesion: Functional. All operations manage the single MANAGER_ID session attribute lifecycle.
 */
/** Encapsulates Product Manager session creation, lookup and selective logout while preserving cart data. */
@Component
public class ManagerSessionManager {

    /** Rotates the session ID to prevent session fixation and stores the authenticated manager ID. */
    public void establishSession(HttpServletRequest request, int managerId) {
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute(ManagerAuthConfig.MANAGER_ID, managerId);
    }

    /** Removes only the manager attribute so any customer cart in the same session remains intact. */
    public void clearManager(HttpSession session) {
        if (session != null) {
            session.removeAttribute(ManagerAuthConfig.MANAGER_ID);
        }
    }

    public Optional<Integer> currentManagerId(HttpSession session) {
        if (session == null) {
            return Optional.empty();
        }
        Object value = session.getAttribute(ManagerAuthConfig.MANAGER_ID);
        return value instanceof Integer id ? Optional.of(id) : Optional.empty();
    }

    public boolean isAuthenticated(HttpSession session) {
        return currentManagerId(session).isPresent();
    }
}
