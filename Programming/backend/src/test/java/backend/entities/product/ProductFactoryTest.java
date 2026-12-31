package backend.entities.product;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ProductFactoryTest {

    @ParameterizedTest(name = "ProductFactory creates a product whose type is {0}")
    @EnumSource(ProductType.class)
    void createsTheSubclassOfTheType(ProductType type) {
        assertEquals(type, ProductFactory.create(type).getType());
    }
}
