package backend.dto;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. Carries the two fields of the login form.
 */
public record LoginRequest(String email, String password) {
}
