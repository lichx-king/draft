package backend.controls;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.ProductDAO;
import backend.dto.ManagedProductDTO;
import backend.dto.PageDTO;
import backend.dto.ProductDetailDTO;
import backend.entities.product.Product;
import backend.exceptions.InvalidSearchCriteriaException;
import backend.exceptions.ProductNotFoundException;

/**
 * Product detail: GET /api/products/{id} (Customer) and GET /api/manager/products/{id}
 * (Product Manager, any status). Also the catalog page GET /api/manager/products?page=
 * used by the Manage Product Catalog screen. /api/manager/** is protected by ManagerAuthConfig.
 */
@RestController
public class ViewProductController {

    private static final int PAGE_SIZE = 20;

    private final ProductDAO productDAO;

    public ViewProductController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    @GetMapping("/api/products/{productId:\\d+}")
    public ProductDetailDTO viewProductDetails(@PathVariable int productId) {
        Product product = productDAO.findProductById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        return ProductDetailDTO.fromEntity(product, false);
    }

    @GetMapping("/api/manager/products/{productId:\\d+}")
    public ProductDetailDTO viewProductDetailsForManager(@PathVariable int productId) {
        Product product = productDAO.findProductById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        return ProductDetailDTO.fromEntity(product, true);
    }

    @GetMapping("/api/manager/products")
    public PageDTO<ManagedProductDTO> listProductsForManager(@RequestParam(defaultValue = "1") int page) {
        if (page < 1) {
            throw new InvalidSearchCriteriaException("The page number must be 1 or more.");
        }
        return new PageDTO<>(
                productDAO.findAll(page, PAGE_SIZE).stream().map(ManagedProductDTO::fromEntity).toList(),
                page, PAGE_SIZE, productDAO.countAll());
    }
}
