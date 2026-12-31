package backend.controls;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.IManagerLookup;
import backend.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/*
 * Design Decision (Dependency Injection & SRP Separation instead of a heavy GoF Pattern):
 *   - Rationale: With a single local Product Manager login flow, injecting IManagerLookup,
 *     PasswordEncoder and ManagerSessionManager directly resolves both Lab 12 SOLID issues (SRP and DIP)
 *     while keeping authentication transparent, fast to unit-test and simple to audit.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms (fixed). Credential verification is separated from HTTP session management
 *     (delegated to ManagerSessionManager).
 *   - DIP: Conforms (fixed). Depends on IManagerLookup and PasswordEncoder abstractions rather than
 *     concrete UserDAO and hard-coded new BCryptPasswordEncoder().
 */
/*
 * Coupling:
 *   - IManagerLookup: Data coupling. login() passes only the email to findManagerByEmail().
 *   - PasswordEncoder: Data coupling. Passes raw password and stored hash to matches().
 *   - ManagerSessionManager: Stamp coupling. Delegates session establishment, lookup and logout.
 *   - LoginRequest: Data coupling. Both fields of the request (email, password) are used.
 * Cohesion: Functional. login(), logout() and me() expose the Product Manager authentication endpoints.
 */
/**
 * Product Manager authentication endpoints. Session lifecycle details are delegated to
 * ManagerSessionManager so customer cart data in the same HTTP session is preserved on logout.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IManagerLookup managerLookup;
    private final PasswordEncoder passwordEncoder;
    private final ManagerSessionManager sessionManager;

    public AuthController(IManagerLookup managerLookup, PasswordEncoder passwordEncoder,
            ManagerSessionManager sessionManager) {
        this.managerLookup = managerLookup;
        this.passwordEncoder = passwordEncoder;
        this.sessionManager = sessionManager;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest login, HttpServletRequest request) {
        return managerLookup.findManagerByEmail(login.email())
                .filter(manager -> manager.isActive())
                .filter(manager -> login.password() != null
                        && passwordEncoder.matches(login.password(), manager.passwordHash()))
                .map(manager -> {
                    sessionManager.establishSession(request, manager.id());
                    return ResponseEntity.ok(Map.<String, Object>of("managerId", manager.id()));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        sessionManager.clearManager(session);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpSession session) {
        return sessionManager.currentManagerId(session)
                .<ResponseEntity<Map<String, Object>>>map(id -> ResponseEntity.ok(Map.of("managerId", id)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
