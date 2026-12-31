package backend.controls;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.IProductReader;
import backend.dto.ManagedProductDTO;
import backend.dto.PageDTO;
import backend.exceptions.InvalidSearchCriteriaException;

/*
 * Design Decision (Separate class, no pattern):
 *   - Rationale: The catalog page serves the manager use cases UC11-UC13 and only shared a class with
 *     the product detail. Moving the method is enough; the URL and the answer stay the same.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only lists the catalog for the Product Manager.
 *   - ISP, DIP: Conforms. It depends on the read-only interface IProductReader.
 */
/*
 * Coupling:
 *   - IProductReader: Data coupling. findAll() and countAll() take only page numbers.
 *   - ManagedProductDTO: Stamp coupling. fromEntity() receives the whole Product.
 *   - PageDTO: Data coupling. The constructor takes the item list and three numbers.
 *   - InvalidSearchCriteriaException: Data coupling. Only a message is passed.
 * Cohesion: Functional. One operation: one page of the catalog.
 */
/**
 * GET /api/manager/products?page= : all products, any status, for the Manage Product Catalog
 * screen. /api/manager/** is protected by ManagerAuthConfig.
 */
@RestController
public class ManageProductCatalogController {

    private static final int PAGE_SIZE = 20;

    private final IProductReader productReader;

    public ManageProductCatalogController(IProductReader productReader) {
        this.productReader = productReader;
    }

    @GetMapping("/api/manager/products")
    public PageDTO<ManagedProductDTO> listProductsForManager(@RequestParam(defaultValue = "1") int page) {
        if (page < 1) {
            throw new InvalidSearchCriteriaException("The page number must be 1 or more.");
        }
        return new PageDTO<>(
                productReader.findAll(page, PAGE_SIZE).stream().map(ManagedProductDTO::fromEntity).toList(),
                page, PAGE_SIZE, productReader.countAll());
    }
}
