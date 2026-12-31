package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import backend.daos.IManagerLookup;
import backend.dto.LoginRequest;
import backend.entities.user.ProductManager;

/*
 * Testing strategy for AuthController.login() (black-box, equivalence partitioning).
 *
 * email:    not registered | registered
 * status:   ACTIVE | not ACTIVE (LOCKED)
 * password: null | wrong | correct
 *
 * Only the combination registered + ACTIVE + correct logs in; every other partition returns 401
 * and must not create a session. me() and logout() are partitioned on whether a manager is logged in.
 * IManagerLookup is mocked, so no database is needed.
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String EMAIL = "manager@aims.test";
    private static final String PASSWORD = "manager123";
    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private static String passwordHash;

    @Mock
    private IManagerLookup managerLookup;

    private AuthController controller;

    @BeforeAll
    static void hashPassword() {
        passwordHash = ENCODER.encode(PASSWORD);
    }

    @BeforeEach
    void setUp() {
        controller = new AuthController(managerLookup, ENCODER, new ManagerSessionManager());
    }

    private static ProductManager manager(String status) {
        return new ProductManager(7, EMAIL, passwordHash, status);
    }

    private ResponseEntity<Map<String, Object>> login(String email, String password, MockHttpServletRequest request) {
        return controller.login(new LoginRequest(email, password), request);
    }

    // covers email = not registered
    @Test
    @DisplayName("UT001 login with an unknown email returns 401")
    void ut001_loginUnknownEmail() {
        when(managerLookup.findManagerByEmail("nobody@aims.test")).thenReturn(Optional.empty());
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertEquals(HttpStatus.UNAUTHORIZED, login("nobody@aims.test", PASSWORD, request).getStatusCode());
        assertNull(request.getSession(false));
    }

    // covers status = LOCKED, password = correct
    @Test
    @DisplayName("UT002 login to a locked account returns 401 even with the right password")
    void ut002_loginLockedAccount() {
        when(managerLookup.findManagerByEmail(EMAIL)).thenReturn(Optional.of(manager("LOCKED")));
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertEquals(HttpStatus.UNAUTHORIZED, login(EMAIL, PASSWORD, request).getStatusCode());
        assertNull(request.getSession(false));
    }

    // covers status = ACTIVE, password = wrong
    @Test
    @DisplayName("UT003 login with a wrong password returns 401")
    void ut003_loginWrongPassword() {
        when(managerLookup.findManagerByEmail(EMAIL)).thenReturn(Optional.of(manager("ACTIVE")));
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertEquals(HttpStatus.UNAUTHORIZED, login(EMAIL, "wrong-password", request).getStatusCode());
        assertNull(request.getSession(false));
    }

    // covers password = null
    @Test
    @DisplayName("UT004 login with a null password returns 401 without throwing")
    void ut004_loginNullPassword() {
        when(managerLookup.findManagerByEmail(EMAIL)).thenReturn(Optional.of(manager("ACTIVE")));
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertEquals(HttpStatus.UNAUTHORIZED, login(EMAIL, null, request).getStatusCode());
        assertNull(request.getSession(false));
    }

    // covers email = registered, status = ACTIVE, password = correct
    @Test
    @DisplayName("UT005 login with correct credentials returns the manager id and stores it in the session")
    void ut005_loginSuccess() {
        when(managerLookup.findManagerByEmail(EMAIL)).thenReturn(Optional.of(manager("ACTIVE")));
        MockHttpServletRequest request = new MockHttpServletRequest();

        ResponseEntity<Map<String, Object>> response = login(EMAIL, PASSWORD, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(7, response.getBody().get("managerId"));
        assertNotNull(request.getSession(false));
        assertEquals(7, request.getSession(false).getAttribute(ManagerAuthConfig.MANAGER_ID));
    }

    // covers me() with no manager in the session
    @Test
    @DisplayName("UT006 me without login returns 401")
    void ut006_meNotLoggedIn() {
        assertEquals(HttpStatus.UNAUTHORIZED, controller.me(new MockHttpSession()).getStatusCode());
    }

    // covers me() with a manager in the session
    @Test
    @DisplayName("UT007 me after login returns the manager id")
    void ut007_meLoggedIn() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(ManagerAuthConfig.MANAGER_ID, 1);

        ResponseEntity<Map<String, Object>> response = controller.me(session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().get("managerId"));
    }

    // covers logout(): the manager id goes, other session data (the cart) stays
    @Test
    @DisplayName("UT008 logout removes the manager id but keeps the session")
    void ut008_logout() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(ManagerAuthConfig.MANAGER_ID, 1);
        session.setAttribute("cart", "kept");

        assertEquals(HttpStatus.NO_CONTENT, controller.logout(session).getStatusCode());
        assertNull(session.getAttribute(ManagerAuthConfig.MANAGER_ID));
        assertEquals("kept", session.getAttribute("cart"));
    }
}
