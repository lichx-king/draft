package backend.controls;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import backend.dto.DeleteResultDTO;
import backend.services.productmanage.DeleteProductService;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Handles only the HTTP DELETE endpoint and session extraction; deletion
 *     quotas and per-product transactions live in DeleteProductService.
 *   - ISP: Conforms. Depends only on DeleteProductService instead of the full ProductDAO.
 *   - DIP: Conforms. No longer depends on concrete JDBC DAOs or Spring's TransactionTemplate.
 */
/*
 * Coupling:
 *   - DeleteProductService: Data coupling; passes the requested id list and manager id.
 *   - DeleteResultDTO: Data coupling; forwards the batch summary response.
 *   - AuthController, ManagerAuthConfig: Common coupling on session attribute MANAGER_ID.
 * Cohesion: Functional. Single HTTP endpoint for UC13 Delete Products.
 */

/**
 * UC13 Delete products: DELETE /api/manager/products with a JSON array of ids. A product with
 * stock is deactivated instead of deleted. At most 10 per request and 20 per manager per day.
 */
@RestController
public class DeleteProductController {

    public static final int MAX_PER_REQUEST = DeleteProductService.MAX_PER_REQUEST;
    public static final int MAX_PER_DAY = DeleteProductService.MAX_PER_DAY;

    private final DeleteProductService deleteProductService;

    public DeleteProductController(DeleteProductService deleteProductService) {
        this.deleteProductService = deleteProductService;
    }

    @DeleteMapping("/api/manager/products")
    public DeleteResultDTO deleteProducts(@RequestBody List<Integer> productIds,
            @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId) {
        return deleteProductService.deleteProducts(productIds, managerId);
    }
}
