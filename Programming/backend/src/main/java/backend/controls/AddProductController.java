package backend.controls;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import backend.dto.ProductFormDTO;
import backend.services.productmanage.AddProductService;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Only binds the HTTP request, extracts the manager session id and returns
 *     {"id": newId}; creation, audit history and initial stock rules live in AddProductService.
 *   - ISP: Conforms. Depends only on AddProductService instead of the full ProductDAO.
 *   - DIP: Conforms. No longer depends on JDBC DAOs or catches Spring's DuplicateKeyException.
 */
/*
 * Coupling:
 *   - AddProductService: Stamp coupling on ProductFormDTO; delegates UC11 workflow cleanly.
 *   - AuthController, ManagerAuthConfig: Common coupling on session attribute MANAGER_ID.
 * Cohesion: Functional. Single HTTP endpoint for UC11 Add Product.
 */

/** UC11 Add product: POST /api/manager/products, answers {"id": newId}. */
@RestController
public class AddProductController {

    private final AddProductService addProductService;

    public AddProductController(AddProductService addProductService) {
        this.addProductService = addProductService;
    }

    @PostMapping("/api/manager/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> addProduct(@RequestBody ProductFormDTO request,
            @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId) {
        int productId = addProductService.addProduct(request, managerId);
        return Map.of("id", productId);
    }
}
