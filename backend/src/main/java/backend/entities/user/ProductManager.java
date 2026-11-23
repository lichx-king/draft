package backend.entities.user;

/** A row of User joined with ProductManager. */
public record ProductManager(int id, String email, String passwordHash, String status) {

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
