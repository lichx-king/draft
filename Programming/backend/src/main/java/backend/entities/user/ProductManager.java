package backend.entities.user;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. Holds the data of one Product Manager and the isActive() rule on it.
 */
/** A row of User joined with ProductManager. */
public record ProductManager(int id, String email, String passwordHash, String status) {

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
