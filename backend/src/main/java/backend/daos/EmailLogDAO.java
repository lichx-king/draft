package backend.daos;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Table EmailLog: every email the system tried to send. */
@Repository
public class EmailLogDAO {

    private final JdbcTemplate jdbcTemplate;

    public EmailLogDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** emailType: INVOICE, ORDER_APPROVED or ORDER_REJECTED; status: SENT or FAILED. */
    public void record(int orderId, String emailType, String status, String errorMessage) {
        jdbcTemplate.update("INSERT INTO EmailLog (order_id, emailType, status, errorMessage) VALUES (?, ?, ?, ?)",
                orderId, emailType, status, errorMessage);
    }
}
