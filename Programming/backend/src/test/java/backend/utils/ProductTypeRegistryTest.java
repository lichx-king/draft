package backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.entities.product.ProductType;

/** The strategies are the types themselves here; only the lookup is tested. */
class ProductTypeRegistryTest {

    private static ProductTypeRegistry<ProductType> registry(ProductType... strategies) {
        return new ProductTypeRegistry<>(List.of(strategies), Function.identity());
    }

    @Test
    @DisplayName("Registry returns the strategy of the given type")
    void returnsTheStrategyOfTheType() {
        ProductTypeRegistry<ProductType> registry = registry(ProductType.values());

        for (ProductType type : ProductType.values()) {
            assertEquals(type, registry.get(type));
        }
    }

    @Test
    @DisplayName("Registry refuses to start when a product type has no strategy")
    void missingStrategy() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> registry(ProductType.BOOK, ProductType.NEWSPAPER, ProductType.CD));

        assertEquals("No strategy for product type DVD", e.getMessage());
    }

    @Test
    @DisplayName("Registry refuses two strategies for one product type")
    void duplicateStrategy() {
        assertThrows(IllegalStateException.class, () -> registry(ProductType.BOOK, ProductType.BOOK));
    }
}
