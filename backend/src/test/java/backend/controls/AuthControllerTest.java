package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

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

import backend.daos.UserDAO;
import backend.dto.LoginRequest;

/**
 * Sample unit test: the DAO is mocked, so no MySQL is needed. Name each test after its
 * test case ID in the Test Plan.
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserDAO userDAO;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthController(userDAO);
    }

    @Test
    @DisplayName("UT001 login with an unknown email returns 401")
    void ut001_loginUnknownEmail() {
        when(userDAO.findManagerByEmail("nobody@aims.test")).thenReturn(Optional.empty());
        MockHttpServletRequest request = new MockHttpServletRequest();

        ResponseEntity<Map<String, Object>> response = controller
                .login(new LoginRequest("nobody@aims.test", "manager123"), request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(request.getSession(false));
    }

    @Test
    @DisplayName("UT002 me without login returns 401")
    void ut002_meNotLoggedIn() {
        assertEquals(HttpStatus.UNAUTHORIZED, controller.me(new MockHttpSession()).getStatusCode());
    }

    @Test
    @DisplayName("UT003 me after login returns the manager id")
    void ut003_meLoggedIn() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(ManagerAuthConfig.MANAGER_ID, 1);

        ResponseEntity<Map<String, Object>> response = controller.me(session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().get("managerId"));
    }

    @Test
    @DisplayName("UT004 logout removes the manager id but keeps the session")
    void ut004_logout() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(ManagerAuthConfig.MANAGER_ID, 1);
        session.setAttribute("cart", "kept");

        controller.logout(session);

        assertNull(session.getAttribute(ManagerAuthConfig.MANAGER_ID));
        assertEquals("kept", session.getAttribute("cart"));
    }
}
