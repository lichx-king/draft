package backend.controls;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.IProductReader;
import backend.dto.ProductSummaryDTO;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only returns random active products.
 *   - ISP: Conforms. It depends on IProductReader, which has no write method.
 *   - DIP: Conforms. It receives the IProductReader interface by injection, not the JDBC class.
 */
/*
 * Coupling:
 *   - IProductReader: Data coupling. getRandomProducts() takes only the number of products.
 *   - Product: Stamp coupling. The list of whole entities passes through the controller, which
 *     reads none of their fields and hands each one to ProductSummaryDTO.
 *   - ProductSummaryDTO: Stamp coupling. fromEntity() receives the whole Product and copies six of
 *     its fields.
 * Cohesion: Functional. One operation: return 20 random active products.
 */
/** GET /api/products/random. Start of UC View Product Detail &amp; Search: 20 random active products. */
@RestController
public class BrowseProductsController {

    private static final int RANDOM_PRODUCT_COUNT = 20;

    private final IProductReader productReader;

    public BrowseProductsController(IProductReader productReader) {
        this.productReader = productReader;
    }

    @GetMapping("/api/products/random")
    public List<ProductSummaryDTO> getRandomProducts() {
        return productReader.getRandomProducts(RANDOM_PRODUCT_COUNT).stream().map(ProductSummaryDTO::fromEntity).toList();
    }
}
