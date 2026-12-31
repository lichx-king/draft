package backend.daos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import backend.daos.producttype.IProductTypeTable;
import backend.entities.product.Product;
import backend.entities.product.ProductFactory;
import backend.entities.product.ProductType;

/** Strategy pattern: ProductDAO must use the type table of the product it writes, and no other. */
class ProductDAOTest {

    private final List<String> calls = new ArrayList<>();

    private IProductTypeTable recordingTable(ProductType type) {
        return new IProductTypeTable() {
            @Override
            public ProductType supportedType() {
                return type;
            }

            @Override
            public void load(Product product) {
                calls.add("load " + type);
            }

            @Override
            public void insert(Product product) {
                calls.add("insert " + type + " " + product.getId());
            }

            @Override
            public void delete(int productId) {
                calls.add("delete " + type + " " + productId);
            }
        };
    }

    @Test
    @DisplayName("updateProduct replaces the rows of the product's own type table")
    void updateUsesTheStrategyOfTheType() {
        ProductDAO dao = new ProductDAO(mock(JdbcTemplate.class),
                Arrays.stream(ProductType.values()).map(this::recordingTable).toList());
        Product cd = ProductFactory.create(ProductType.CD);
        cd.setId(7);

        dao.updateProduct(cd);

        assertEquals(List.of("delete CD 7", "insert CD 7"), calls);
    }
}
