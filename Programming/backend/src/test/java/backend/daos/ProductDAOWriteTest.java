package backend.daos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;

import backend.daos.producttype.IProductTypeTable;
import backend.entities.product.Book;
import backend.entities.product.ProductType;
import backend.exceptions.InvalidProductDataException;

@ExtendWith(MockitoExtension.class)
class ProductDAOWriteTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    private ProductDAO dao;

    @BeforeEach
    void setUp() {
        List<IProductTypeTable> tables = Arrays.stream(ProductType.values()).map(type -> {
            IProductTypeTable t = mock(IProductTypeTable.class);
            when(t.supportedType()).thenReturn(type);
            return t;
        }).toList();
        dao = new ProductDAO(jdbcTemplate, tables);
    }

    @Test
    void insertProduct_translatesDuplicateKeyExceptionToInvalidProductDataException() {
        Book book = new Book();
        book.setBarcode("DUP-123");
        when(jdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .thenThrow(new DuplicateKeyException("Duplicate entry 'DUP-123'"));

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> dao.insertProduct(book, 1));
        assertEquals("Barcode DUP-123 is already used by another product.", ex.getMessage());
        assertEquals(Map.of("barcode", ex.getMessage()), ex.getDetails());
    }

    @Test
    void updateProduct_translatesDuplicateKeyExceptionToInvalidProductDataException() {
        Book book = new Book();
        book.setId(5);
        book.setBarcode("DUP-999");
        when(jdbcTemplate.update(anyString(), any(Object[].class)))
                .thenThrow(new DuplicateKeyException("Duplicate entry 'DUP-999'"));

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> dao.updateProduct(book));
        assertEquals("Barcode DUP-999 is already used by another product.", ex.getMessage());
        assertEquals(Map.of("barcode", ex.getMessage()), ex.getDetails());
    }
}
