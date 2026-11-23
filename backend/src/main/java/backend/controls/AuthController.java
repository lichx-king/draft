package backend.controls;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.UserDAO;
import backend.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Product Manager login, kept in the HTTP session. Logging out removes only the
 * manager id because the same session also holds the customer's cart.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserDAO userDAO;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest login, HttpServletRequest request) {
        return userDAO.findManagerByEmail(login.email())
                .filter(manager -> manager.isActive())
                .filter(manager -> login.password() != null
                        && passwordEncoder.matches(login.password(), manager.passwordHash()))
                .map(manager -> {
                    HttpSession session = request.getSession();
                    request.changeSessionId();
                    session.setAttribute(ManagerAuthConfig.MANAGER_ID, manager.id());
                    return ResponseEntity.ok(Map.<String, Object>of("managerId", manager.id()));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.removeAttribute(ManagerAuthConfig.MANAGER_ID);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpSession session) {
        Object managerId = session.getAttribute(ManagerAuthConfig.MANAGER_ID);
        return managerId == null
                ? ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
                : ResponseEntity.ok(Map.of("managerId", managerId));
    }
}
