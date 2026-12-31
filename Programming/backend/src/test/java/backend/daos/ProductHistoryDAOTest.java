package backend.daos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import backend.entities.product.HistoryAction;

@ExtendWith(MockitoExtension.class)
class ProductHistoryDAOTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    private ProductHistoryDAO dao;

    @BeforeEach
    void setUp() {
        dao = new ProductHistoryDAO(jdbcTemplate);
    }

    @Test
    void countActionsSince_passesParameterizedActionsAndCutoffTimestamp() {
        LocalDateTime since = LocalDateTime.of(2026, 12, 20, 0, 0);
        when(jdbcTemplate.queryForObject(
                eq("SELECT COUNT(*) FROM ProductHistory WHERE pm_id = ? AND action IN (?, ?) AND createdAt >= ?"),
                eq(Integer.class),
                eq(7), eq("DELETE"), eq("DEACTIVATE"), eq(Timestamp.valueOf(since))))
                .thenReturn(6);

        int count = dao.countActionsSince(7, List.of(HistoryAction.DELETE, HistoryAction.DEACTIVATE), since);

        assertEquals(6, count);
    }

    @Test
    void countActionsSince_returnsZeroWithoutQueryWhenActionsEmpty() {
        int count = dao.countActionsSince(7, List.of(), LocalDateTime.of(2026, 12, 20, 0, 0));

        assertEquals(0, count);
        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void record_storesActionEnumName() {
        dao.record(11, "Book Title", 7, HistoryAction.EDIT, "title: A -> B");

        verify(jdbcTemplate).update(
                anyString(), eq(11), eq("Book Title"), eq(7), eq("EDIT"), eq("title: A -> B"));
    }
}
