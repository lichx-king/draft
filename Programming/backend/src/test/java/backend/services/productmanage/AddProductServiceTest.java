package backend.services.productmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import backend.daos.IProductCreator;
import backend.daos.IProductHistoryRepository;
import backend.daos.IStockAdjustmentRepository;
import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.HistoryAction;
import backend.exceptions.InvalidProductDataException;
import backend.services.productform.BookFormStrategy;
import backend.services.productform.CDFormStrategy;
import backend.services.productform.DVDFormStrategy;
import backend.services.productform.NewspaperFormStrategy;
import backend.services.productform.ProductFormMapper;

@ExtendWith(MockitoExtension.class)
class AddProductServiceTest {

    @Mock
    private IProductCreator productCreator;
    @Mock
    private IProductHistoryRepository historyRepository;
    @Mock
    private IStockAdjustmentRepository stockAdjustmentRepository;

    private AddProductService service;

    @BeforeEach
    void setUp() {
        ProductFormMapper mapper = new ProductFormMapper(List.of(
                new BookFormStrategy(), new NewspaperFormStrategy(), new CDFormStrategy(), new DVDFormStrategy()));
        service = new AddProductService(productCreator, historyRepository, stockAdjustmentRepository, mapper);
    }

    private static ProductFormDTOBuilder bookForm(int stock) {
        return ProductFormDTO.builder()
                .type("BOOK").title("Refactoring").category("SE").description("2nd Edition").barcode("9780134757599")
                .height(23.0).width(17.0).length(2.0).weight(0.6)
                .originalValue(200000).currentPrice(180000).qtyStock(stock)
                .authors("Martin Fowler").coverType("HARDCOVER").publisher("Addison-Wesley")
                .publicationDate("2018-11-20");
    }

    @Test
    @DisplayName("UT054 addProduct with stock 12 saves the product, the history and the initial stock")
    void addProduct_withPositiveStockRecordsHistoryAndInitialStock() {
        when(productCreator.insertProduct(any(), eq(7))).thenReturn(42);

        int id = service.addProduct(bookForm(12).build(), 7);

        assertEquals(42, id);
        verify(historyRepository).record(42, "Refactoring", 7, HistoryAction.ADD, null);
        verify(stockAdjustmentRepository).record(42, 7, 12, 12, "Initial stock");
    }

    @Test
    @DisplayName("UT055 addProduct with stock 0 records no stock adjustment")
    void addProduct_withZeroStockSkipsStockAdjustment() {
        when(productCreator.insertProduct(any(), eq(7))).thenReturn(43);

        int id = service.addProduct(bookForm(0).build(), 7);

        assertEquals(43, id);
        verify(historyRepository).record(43, "Refactoring", 7, HistoryAction.ADD, null);
        verifyNoInteractions(stockAdjustmentRepository);
    }

    @Test
    @DisplayName("UT056 addProduct with stock 1 records the initial stock")
    void addProduct_withSmallestPositiveStockRecordsInitialStock() {
        when(productCreator.insertProduct(any(), eq(7))).thenReturn(44);

        service.addProduct(bookForm(1).build(), 7);

        verify(stockAdjustmentRepository).record(44, 7, 1, 1, "Initial stock");
    }

    @Test
    @DisplayName("UT057 addProduct with a barcode already used records no history and no stock")
    void addProduct_duplicateBarcodeDoesNotRecordHistoryOrStock() {
        when(productCreator.insertProduct(any(), eq(7))).thenThrow(new InvalidProductDataException(
                "barcode", "Barcode 9780134757599 is already used by another product."));

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> service.addProduct(bookForm(5).build(), 7));
        assertEquals("Barcode 9780134757599 is already used by another product.", ex.getMessage());
        verifyNoInteractions(historyRepository, stockAdjustmentRepository);
    }

    @Test
    @DisplayName("UT058 addProduct with a blank title saves nothing")
    void addProduct_invalidFormFailsBeforePersistence() {
        ProductFormDTO invalid = bookForm(5).title(" ").build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> service.addProduct(invalid, 7));
        assertEquals("Title is required.", ex.getMessage());
        verifyNoInteractions(productCreator, historyRepository, stockAdjustmentRepository);
    }

    @Test
    @DisplayName("UT059 addProduct without data saves nothing")
    void addProduct_withoutDataFailsBeforePersistence() {
        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> service.addProduct(null, 7));
        assertEquals("Product data is required.", ex.getMessage());
        verifyNoInteractions(productCreator, historyRepository, stockAdjustmentRepository);
    }
}
