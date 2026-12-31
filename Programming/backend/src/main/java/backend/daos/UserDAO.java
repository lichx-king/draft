package backend.daos;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import backend.entities.user.ProductManager;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only finds managers.
 *   - DIP: Conforms. Implements IManagerLookup so callers do not depend on this concrete JDBC class.
 */
/*
 * Coupling:
 *   - IManagerLookup: Data coupling. Takes only email.
 *   - ProductManager: Stamp coupling. Returns the whole manager record built from one row.
 * Cohesion: Functional. One query: find a Product Manager by email.
 */
@Repository
public class UserDAO implements IManagerLookup {

    private final JdbcTemplate jdbcTemplate;

    public UserDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<ProductManager> findManagerByEmail(String email) {
        return jdbcTemplate.query(
                "SELECT u.id, u.email, u.passwordHash, u.status FROM User u "
                        + "JOIN ProductManager pm ON pm.user_id = u.id WHERE u.email = ?",
                (rs, rowNum) -> new ProductManager(
                        rs.getInt("id"), rs.getString("email"), rs.getString("passwordHash"), rs.getString("status")),
                email).stream().findFirst();
    }
}
