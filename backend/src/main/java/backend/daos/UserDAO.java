package backend.daos;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import backend.entities.user.ProductManager;

@Repository
public class UserDAO {

    private final JdbcTemplate jdbcTemplate;

    public UserDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<ProductManager> findManagerByEmail(String email) {
        return jdbcTemplate.query(
                "SELECT u.id, u.email, u.passwordHash, u.status FROM User u "
                        + "JOIN ProductManager pm ON pm.user_id = u.id WHERE u.email = ?",
                (rs, rowNum) -> new ProductManager(
                        rs.getInt("id"), rs.getString("email"), rs.getString("passwordHash"), rs.getString("status")),
                email).stream().findFirst();
    }
}
