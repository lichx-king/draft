package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import backend.daos.IProductReader;
import backend.dto.ProductSummaryDTO;
import backend.entities.product.Product;
import backend.entities.product.ProductFactory;
import backend.entities.product.ProductType;

/**
 * Unit under test: BrowseProductsController.getRandomProducts(), used by UC01 View Product List.
 *
 * Testing strategy: black box, from the SRS (UC01, basic flow, Tables 5 and 6).
 *
 * Equivalence partitioning
 *   number of active products: 0; 1 to 19 (all of them are shown); 20 or more (20 are shown)
 *   type of a product: Book, Newspaper, CD, DVD
 *
 * The product store is a mock of IProductReader: no database is used.
 */
@ExtendWith(MockitoExtension.class)
class BrowseProductsControllerTest {

    @Mock
    private IProductReader productReader;

    private BrowseProductsController controller;

    @BeforeEach
    void setUp() {
        controller = new BrowseProductsController(productReader);
    }

    private static Product product(int id, ProductType type) {
        Product product = ProductFactory.create(type);
        product.setId(id);
        product.setTitle("Product " + id);
        product.setCategory("Jazz");
        product.setOriginalValue(250_000);
        product.setCurrentPrice(229_000);
        product.setQtyStock(15);
        return product;
    }

    private static List<Product> products(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(id -> product(id, ProductType.BOOK)).toList();
    }

    // covers number of active products: 20 or more
    @Test
    @DisplayName("UT120 the product list asks for exactly 20 random products")
    void ut120_asksForTwentyRandomProducts() {
        when(productReader.getRandomProducts(20)).thenReturn(products(20));

        List<ProductSummaryDTO> result = controller.getRandomProducts();

        assertEquals(20, result.size());
        verify(productReader).getRandomProducts(20);
        verifyNoMoreInteractions(productReader);
    }

    // covers number of active products: 1 to 19
    @Test
    @DisplayName("UT121 with fewer than 20 active products all of them are returned in the same order")
    void ut121_fewerThanTwentyProducts() {
        when(productReader.getRandomProducts(anyInt())).thenReturn(products(3));

        List<ProductSummaryDTO> result = controller.getRandomProducts();

        assertEquals(List.of(1, 2, 3), result.stream().map(ProductSummaryDTO::getId).toList());
    }

    // covers number of active products: 0
    @Test
    @DisplayName("UT122 without any active product the list is empty")
    void ut122_noActiveProduct() {
        when(productReader.getRandomProducts(anyInt())).thenReturn(List.of());

        assertTrue(controller.getRandomProducts().isEmpty());
    }

    // covers type of a product: the four types; output data of Table 6
    @Test
    @DisplayName("UT123 each product type is returned with the card data only, without original value and stock")
    void ut123_cardDataOnly() {
        when(productReader.getRandomProducts(anyInt())).thenReturn(
                IntStream.range(0, 4).mapToObj(i -> product(i + 1, ProductType.values()[i])).toList());

        JsonNode json = new ObjectMapper().valueToTree(controller.getRandomProducts());

        assertEquals(List.of("BOOK", "NEWSPAPER", "CD", "DVD"), json.findValuesAsText("type"));
        for (JsonNode card : json) {
            Set<String> fields = new TreeSet<>();
            card.fieldNames().forEachRemaining(fields::add);
            assertEquals(new TreeSet<>(Set.of("id", "title", "type", "category", "currentPrice", "imageUrl")), fields);
            assertEquals("Jazz", card.get("category").asText());
            assertEquals(229_000, card.get("currentPrice").asInt());
        }
    }
}
