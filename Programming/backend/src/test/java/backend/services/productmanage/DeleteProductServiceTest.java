package backend.services.productmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import backend.daos.IProductHistoryRepository;
import backend.daos.IProductRemover;
import backend.dto.DeleteResultDTO;
import backend.entities.product.Book;
import backend.entities.product.HistoryAction;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.LimitExceededException;
import backend.exceptions.SecurityLimitException;

@ExtendWith(MockitoExtension.class)
class DeleteProductServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-20T14:30:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime START_OF_DAY = LocalDateTime.of(2026, 12, 20, 0, 0);

    @Mock
    private IProductRemover productRemover;
    @Mock
    private IProductHistoryRepository historyRepository;

    private DeleteProductService service;

    @BeforeEach
    void setUp() {
        // Plain pass-through executor proves DeleteProductService is decoupled from TransactionTemplate.
        ITransactionExecutor directTransaction = Supplier::get;
        service = new DeleteProductService(productRemover, historyRepository, directTransaction, FIXED_CLOCK);
    }

    private static Product book(int id, String title, int stock) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setQtyStock(stock);
        return book;
    }

    private void deletedToday(int count) {
        when(historyRepository.countActionsSince(5, DeleteProductService.QUOTA_ACTIONS, START_OF_DAY))
                .thenReturn(count);
    }

    private static List<Integer> ids(int count) {
        return IntStream.rangeClosed(1, count).boxed().toList();
    }

    private void assertNothingDeleted() {
        verifyNoInteractions(productRemover);
        verify(historyRepository, never()).record(anyInt(), any(), anyInt(), any(), any());
    }

    @Test
    @DisplayName("UT152 deleteProducts with an empty list is refused")
    void deleteProducts_emptyList() {
        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> service.deleteProducts(List.of(), 5));
        assertEquals("Select at least one product to delete.", ex.getMessage());
        assertNothingDeleted();
    }

    @Test
    @DisplayName("UT153 deleteProducts without a list is refused")
    void deleteProducts_noList() {
        assertThrows(InvalidProductDataException.class, () -> service.deleteProducts(null, 5));
        assertNothingDeleted();
    }

    @Test
    @DisplayName("UT154 deleteProducts with 10 products deletes them all")
    void deleteProducts_largestRequest() {
        deletedToday(0);
        ids(10).forEach(id -> when(productRemover.findProductById(id)).thenReturn(Optional.of(book(id, "Book", 0))));

        DeleteResultDTO result = service.deleteProducts(ids(10), 5);

        assertEquals(10, result.getDeletedCount());
        assertEquals("10 products deleted, 0 deactivated.", result.getMessage());
    }

    @Test
    @DisplayName("UT155 deleteProducts with 11 products is refused")
    void deleteProducts_tooManyProducts() {
        LimitExceededException ex = assertThrows(
                LimitExceededException.class, () -> service.deleteProducts(ids(11), 5));
        assertEquals("You can delete at most 10 products at a time.", ex.getMessage());
        assertNothingDeleted();
    }

    @Test
    @DisplayName("UT156 deleteProducts counts a repeated ID once")
    void deleteProducts_repeatedId() {
        deletedToday(19);
        when(productRemover.findProductById(1)).thenReturn(Optional.of(book(1, "Book", 0)));

        DeleteResultDTO result = service.deleteProducts(List.of(1, 1), 5);

        assertEquals(1, result.getDeletedCount());
        verify(productRemover).delete(1);
    }

    @Test
    @DisplayName("UT157 deleteProducts up to exactly 20 products in one day succeeds")
    void deleteProducts_dailyLimitReached() {
        deletedToday(18);
        ids(2).forEach(id -> when(productRemover.findProductById(id)).thenReturn(Optional.of(book(id, "Book", 0))));

        assertEquals(2, service.deleteProducts(ids(2), 5).getDeletedCount());
    }

    @Test
    @DisplayName("UT158 deleteProducts beyond 20 products in one day is refused with the remaining number")
    void deleteProducts_dailyLimitExceeded() {
        deletedToday(19);

        SecurityLimitException ex = assertThrows(
                SecurityLimitException.class, () -> service.deleteProducts(ids(2), 5));
        assertEquals("You can delete at most 20 products per day. You have 1 left today.", ex.getMessage());
        assertNothingDeleted();
    }

    @Test
    @DisplayName("UT159 deleteProducts with stock 0 records the history, then deletes the product")
    void deleteProducts_outOfStock() {
        deletedToday(0);
        when(productRemover.findProductById(1)).thenReturn(Optional.of(book(1, "Zero Stock", 0)));

        DeleteResultDTO result = service.deleteProducts(List.of(1), 5);

        assertEquals("1 product deleted, 0 deactivated.", result.getMessage());
        InOrder order = inOrder(historyRepository, productRemover);
        order.verify(historyRepository).record(1, "Zero Stock", 5, HistoryAction.DELETE, null);
        order.verify(productRemover).delete(1);
    }

    @Test
    @DisplayName("UT160 deleteProducts with stock 1 deactivates the product")
    void deleteProducts_inStock() {
        deletedToday(0);
        when(productRemover.findProductById(2)).thenReturn(Optional.of(book(2, "In Stock", 1)));

        DeleteResultDTO result = service.deleteProducts(List.of(2), 5);

        assertEquals(0, result.getDeletedCount());
        assertEquals(1, result.getDeactivatedCount());
        verify(historyRepository).record(2, "In Stock", 5, HistoryAction.DEACTIVATE, "Stock 1");
        verify(productRemover).deactivate(2);
        verify(productRemover, never()).delete(2);
    }

    @Test
    @DisplayName("UT161 deleteProducts reports the products that failed and processes the others")
    void deleteProducts_someFail() {
        deletedToday(0);
        when(productRemover.findProductById(1)).thenReturn(Optional.of(book(1, "Zero Stock", 0)));
        when(productRemover.findProductById(2)).thenReturn(Optional.of(book(2, "In Stock", 4)));
        when(productRemover.findProductById(3)).thenReturn(Optional.empty());
        when(productRemover.findProductById(4)).thenReturn(Optional.of(book(4, "DB Error", 0)));
        doNothing().when(productRemover).delete(1);
        doThrow(new RuntimeException("FK failure")).when(productRemover).delete(4);

        DeleteResultDTO result = service.deleteProducts(List.of(1, 2, 3, 4), 5);

        assertEquals(1, result.getDeletedCount());
        assertEquals(1, result.getDeactivatedCount());
        assertEquals(List.of(3, 4), result.getFailedIds());
        assertEquals("1 product deleted, 1 deactivated, 2 failed.", result.getMessage());
    }
}
