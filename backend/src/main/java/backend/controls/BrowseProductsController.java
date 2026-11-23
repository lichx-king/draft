package backend.controls;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.ProductDAO;
import backend.dto.ProductSummaryDTO;

/** GET /api/products/random. Start of UC View Product Detail &amp; Search: 20 random active products. */
@RestController
public class BrowseProductsController {

    private static final int RANDOM_PRODUCT_COUNT = 20;

    private final ProductDAO productDAO;

    public BrowseProductsController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    @GetMapping("/api/products/random")
    public List<ProductSummaryDTO> getRandomProducts() {
        return productDAO.getRandomProducts(RANDOM_PRODUCT_COUNT).stream().map(ProductSummaryDTO::fromEntity).toList();
    }
}
