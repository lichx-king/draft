package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import backend.daos.IProductReader;
import backend.dto.DetailSectionDTO;
import backend.dto.ProductDetailDTO;
import backend.entities.product.Book;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.exceptions.ProductNotFoundException;
import backend.services.productdetail.IProductTypeSection;
import backend.services.productdetail.ProductDetailAssembler;

/**
 * Unit under test: ViewProductController.viewProductDetails() and viewProductDetailsForManager(),
 * used by UC04 View Product Details.
 *
 * Testing strategy: black box, from the SRS (UC04, basic flow, Tables 13 and 14). Decision table:
 *
 *   actor             product exists   active   result
 *   Customer          yes              yes      details without stock information
 *   Customer          yes              no       ProductNotFoundException
 *   Customer          no               -        ProductNotFoundException
 *   Product Manager   yes              no       details with stock information, status Deactivated
 *   Product Manager   no               -        ProductNotFoundException
 *
 * The product store is a mock of IProductReader: no database is used. The content of the sections
 * is covered by ProductDetailAssemblerTest, so every type gets an empty section here.
 */
@ExtendWith(MockitoExtension.class)
class ViewProductControllerTest {

    private static final int PRODUCT_ID = 12;

    @Mock
    private IProductReader productReader;

    private ViewProductController controller;

    @BeforeEach
    void setUp() {
        controller = new ViewProductController(productReader, new ProductDetailAssembler(
                List.of(ProductType.values()).stream().map(ViewProductControllerTest::emptySection).toList()));
    }

    private static IProductTypeSection emptySection(ProductType type) {
        return new IProductTypeSection() {
            @Override
            public ProductType supportedType() {
                return type;
            }

            @Override
            public DetailSectionDTO build(Product product) {
                return new DetailSectionDTO(type + " details", List.of());
            }
        };
    }

    private void storeHolds(boolean active) {
        Product book = new Book();
        book.setId(PRODUCT_ID);
        book.setTitle("Fundamentals of Database Systems");
        book.setOriginalValue(250_000);
        book.setCurrentPrice(229_000);
        book.setQtyStock(20);
        book.setActive(active);
        when(productReader.findProductById(PRODUCT_ID)).thenReturn(Optional.of(book));
    }

    private void storeIsEmpty() {
        when(productReader.findProductById(PRODUCT_ID)).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("UT128 the Customer sees an active product without its stock information")
    void ut128_customerSeesAnActiveProduct() {
        storeHolds(true);

        ProductDetailDTO detail = controller.viewProductDetails(PRODUCT_ID);

        assertEquals(PRODUCT_ID, detail.id());
        assertEquals("Fundamentals of Database Systems", detail.title());
        assertEquals("BOOK", detail.type());
        assertEquals(229_000, detail.currentPrice());
        assertNull(detail.stockInfo());
        assertEquals(List.of("General information", "BOOK details"),
                detail.sections().stream().map(DetailSectionDTO::title).toList());
    }

    @Test
    @DisplayName("UT129 a deactivated product is not found for the Customer")
    void ut129_customerCannotSeeADeactivatedProduct() {
        storeHolds(false);

        ProductNotFoundException e = assertThrows(ProductNotFoundException.class,
                () -> controller.viewProductDetails(PRODUCT_ID));

        assertEquals("Product 12 was not found.", e.getMessage());
        assertEquals("NOT_FOUND", e.getCode());
    }

    @Test
    @DisplayName("UT130 a product that does not exist is not found for the Customer")
    void ut130_customerUnknownProduct() {
        storeIsEmpty();

        assertThrows(ProductNotFoundException.class, () -> controller.viewProductDetails(PRODUCT_ID));
    }

    @Test
    @DisplayName("UT131 the Product Manager sees a deactivated product with its stock information")
    void ut131_managerSeesADeactivatedProduct() {
        storeHolds(false);

        ProductDetailDTO detail = controller.viewProductDetailsForManager(PRODUCT_ID);

        assertEquals(PRODUCT_ID, detail.id());
        assertEquals(250_000, detail.stockInfo().getOriginalValue());
        assertEquals(20, detail.stockInfo().getQtyStock());
        assertFalse(detail.stockInfo().isActive());
    }

    @Test
    @DisplayName("UT132 a product that does not exist is not found for the Product Manager")
    void ut132_managerUnknownProduct() {
        storeIsEmpty();

        assertThrows(ProductNotFoundException.class, () -> controller.viewProductDetailsForManager(PRODUCT_ID));
    }
}
