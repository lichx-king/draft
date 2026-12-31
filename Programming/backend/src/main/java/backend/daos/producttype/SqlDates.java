package backend.daos.producttype;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/*
 * SOLID:
 *   - SRP: Conforms. It only converts dates that may be NULL.
 */
/*
 * Coupling:
 *   - None: No dependency on project classes. The table strategies pass a column name or a date
 *     (data coupling).
 * Cohesion: Functional. Converts between LocalDate and java.sql.Date.
 */
/** Optional dates in the type tables. */
final class SqlDates {

    private SqlDates() {
    }

    static LocalDate read(ResultSet rs, String column) throws SQLException {
        Date value = rs.getDate(column);
        return value == null ? null : value.toLocalDate();
    }

    static Date write(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }
}
