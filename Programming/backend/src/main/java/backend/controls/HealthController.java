package backend.controls;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * Coupling:
 *   - No dependency on other AIMS classes (only the JdbcTemplate of Spring).
 * Cohesion: Functional. One check: the backend runs and reaches the database.
 */
/** Lets a member check that the backend runs and reaches the database. */
@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        String database = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
        return Map.of("status", "UP", "database", database);
    }
}
