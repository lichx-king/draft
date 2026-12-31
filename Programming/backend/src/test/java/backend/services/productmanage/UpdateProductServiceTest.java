package backend.services.productmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import backend.daos.IProductEditor;
import backend.daos.IProductHistoryRepository;
import backend.daos.IStockAdjustmentRepository;
import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CoverType;
import backend.entities.product.HistoryAction;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.ProductNotFoundException;
import backend.services.productform.BookFormStrategy;
import backend.services.productform.CDFormStrategy;
import backend.services.productform.DVDFormStrategy;
import backend.services.productform.NewspaperFormStrategy;
import backend.services.productform.ProductFormMapper;

@ExtendWith(MockitoExtension.class)
class UpdateProductServiceTest {

    @Mock
    private IProductEditor productEditor;
    @Mock
    private IProductHistoryRepository historyRepository;
    @Mock
    private IStockAdjustmentRepository stockAdjustmentRepository;

    private UpdateProductService service;

    @BeforeEach
    void setUp() {
        ProductFormMapper mapper = new ProductFormMapper(List.of(
                new BookFormStrategy(), new NewspaperFormStrategy(), new CDFormStrategy(), new DVDFormStrategy()));
        service = new UpdateProductService(
                productEditor, historyRepository, stockAdjustmentRepository, mapper, new ProductChangeFormatter());
    }

    private static Book existingBook() {
        Book book = new Book();
        book.setId(10);
        book.setTitle("Clean Code");
        book.setCategory("SE");
        book.setDescription("Desc");
        book.setBarcode("9780132350884");
        book.setHeight(20.0);
        book.setWidth(15.0);
        book.setLength(2.0);
        book.setWeight(0.5);
        book.setOriginalValue(100000);
        book.setCurrentPrice(90000);
        book.setQtyStock(10);
        book.addAuthor(new BookAuthor("Robert C. Martin"));
        book.setCoverType(CoverType.PAPERBACK);
        book.setPublisher("Prentice Hall");
        book.setPublicationDate(LocalDate.of(2008, 8, 1));
        return book;
    }

    private static ProductFormDTOBuilder editForm() {
        return ProductFormDTO.builder()
                .type("BOOK").title("Clean Code").category("SE").description("Desc").barcode("9780132350884")
                .height(20.0).width(15.0).length(2.0).weight(0.5)
                .originalValue(100000).currentPrice(90000).qtyStock(10)
                .authors("Robert C. Martin").coverType("PAPERBACK").publisher("Prentice Hall")
                .publicationDate("2008-08-01");
    }

    @Test
    @DisplayName("UT143 getProductForEdit returns the current values of the product")
    void getProductForEdit_returnsCurrentValues() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        ProductFormDTO dto = service.getProductForEdit(10);

        assertEquals(editForm().build(), dto);
    }

    @Test
    @DisplayName("UT144 getProductForEdit with an unknown ID throws ProductNotFoundException")
    void getProductForEdit_unknownProduct() {
        when(productEditor.findProductById(99)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.getProductForEdit(99));
    }

    @Test
    @DisplayName("UT145 updateProduct with an unknown ID throws ProductNotFoundException")
    void updateProduct_unknownProduct() {
        when(productEditor.findProductById(99)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.updateProduct(99, editForm().build(), 3));
        assertNothingSaved();
    }

    @Test
    @DisplayName("UT146 updateProduct with another product type is refused")
    void updateProduct_rejectsTypeChange() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class,
                () -> service.updateProduct(10, editForm().type("CD").build(), 3));
        assertEquals("The product type cannot be changed.", ex.getMessage());
        assertNothingSaved();
    }

    @Test
    @DisplayName("UT147 updateProduct with a new stock and a blank reason is refused")
    void updateProduct_stockChangeRequiresReason() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class,
                () -> service.updateProduct(10, editForm().qtyStock(15).stockChangeReason("   ").build(), 3));
        assertEquals("Enter the reason for the stock change.", ex.getMessage());
        assertNothingSaved();
    }

    @Test
    @DisplayName("UT148 updateProduct with a higher stock and a reason records +5 and the old and new values")
    void updateProduct_stockIncreaseIsRecorded() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        service.updateProduct(
                10, editForm().currentPrice(95000).qtyStock(15).stockChangeReason("Restock").build(), 3);

        verify(productEditor).updateProduct(any(Book.class));
        verify(stockAdjustmentRepository).record(10, 3, 5, 15, "Restock");
        verify(historyRepository).record(10, "Clean Code", 3, HistoryAction.EDIT,
                "currentPrice: 90000 -> 95000; qtyStock: 10 -> 15");
    }

    @Test
    @DisplayName("UT149 updateProduct with a lower stock and a reason records -3")
    void updateProduct_stockDecreaseIsRecorded() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        service.updateProduct(10, editForm().qtyStock(7).stockChangeReason("Damaged items").build(), 3);

        verify(stockAdjustmentRepository).record(10, 3, -3, 7, "Damaged items");
        verify(historyRepository).record(10, "Clean Code", 3, HistoryAction.EDIT, "qtyStock: 10 -> 7");
    }

    @Test
    @DisplayName("UT150 updateProduct with a new publisher records its old and new value, without a stock adjustment")
    void updateProduct_typeSpecificChangeIsRecorded() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        service.updateProduct(10, editForm().publisher("Pearson").build(), 3);

        verify(productEditor).updateProduct(any(Book.class));
        verifyNoInteractions(stockAdjustmentRepository);
        verify(historyRepository).record(10, "Clean Code", 3, HistoryAction.EDIT,
                "publisher: Prentice Hall -> Pearson");
    }

    @Test
    @DisplayName("UT151 updateProduct with the same values records an edit without changes")
    void updateProduct_sameValues() {
        when(productEditor.findProductById(10)).thenReturn(Optional.of(existingBook()));

        service.updateProduct(10, editForm().build(), 3);

        verifyNoInteractions(stockAdjustmentRepository);
        verify(historyRepository).record(10, "Clean Code", 3, HistoryAction.EDIT, "No changes");
    }

    private void assertNothingSaved() {
        verify(productEditor, never()).updateProduct(any());
        verifyNoInteractions(historyRepository, stockAdjustmentRepository);
    }
}
