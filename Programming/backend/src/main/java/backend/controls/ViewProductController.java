package backend.controls;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.IProductReader;
import backend.dto.ProductDetailDTO;
import backend.entities.product.Product;
import backend.exceptions.ProductNotFoundException;
import backend.services.productdetail.ProductDetailAssembler;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only serves the product detail (UC04); the manager catalog moved to
 *     ManageProductCatalogController.
 *   - ISP: Conforms. It depends on IProductReader, which has no write method.
 *   - DIP: Conforms. The reader interface and the assembler are injected; no static mapping is called.
 */
/*
 * Coupling:
 *   - IProductReader: Data coupling. findProductById() takes only an id.
 *   - ProductDetailAssembler: Stamp coupling. Passes the whole product. Two named methods replace the
 *     includeStockInfo flag (control coupling) of the old ProductDetailDTO.fromEntity().
 *   - Product: Stamp coupling. Only isActive() is read before the entity is handed on.
 *   - ProductNotFoundException: Data coupling. Only the product id is passed.
 * Cohesion: Functional. Both operations show the detail of one product.
 */
/**
 * Product detail: GET /api/products/{id} (Customer) and GET /api/manager/products/{id}
 * (Product Manager, any status). /api/manager/** is protected by ManagerAuthConfig.
 */
@RestController
public class ViewProductController {

    private final IProductReader productReader;
    private final ProductDetailAssembler detailAssembler;

    public ViewProductController(IProductReader productReader, ProductDetailAssembler detailAssembler) {
        this.productReader = productReader;
        this.detailAssembler = detailAssembler;
    }

    @GetMapping("/api/products/{productId:\\d+}")
    public ProductDetailDTO viewProductDetails(@PathVariable int productId) {
        Product product = productReader.findProductById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        return detailAssembler.forCustomer(product);
    }

    @GetMapping("/api/manager/products/{productId:\\d+}")
    public ProductDetailDTO viewProductDetailsForManager(@PathVariable int productId) {
        Product product = productReader.findProductById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        return detailAssembler.forManager(product);
    }
}
