package backend.controls;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import backend.dto.ProductFormDTO;
import backend.services.productmanage.UpdateProductService;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Handles only HTTP routing and request/session binding; edit rules, stock
 *     adjustment recording and audit diff formatting live in UpdateProductService and
 *     ProductChangeFormatter.
 *   - ISP: Conforms. Depends only on UpdateProductService instead of the full ProductDAO.
 *   - DIP: Conforms. No longer depends on concrete JDBC DAOs or catches DuplicateKeyException.
 */
/*
 * Coupling:
 *   - UpdateProductService: Data coupling on productId; Stamp coupling on ProductFormDTO.
 *   - AuthController, ManagerAuthConfig: Common coupling on session attribute MANAGER_ID.
 * Cohesion: Functional. Exposes the GET edit-form and PUT update endpoints for UC12.
 */

/** UC12 Edit product: GET .../{id}/form fills the edit form, PUT .../{id} saves it. */
@RestController
public class UpdateProductController {

    private final UpdateProductService updateProductService;

    public UpdateProductController(UpdateProductService updateProductService) {
        this.updateProductService = updateProductService;
    }

    @GetMapping("/api/manager/products/{productId:\\d+}/form")
    public ProductFormDTO getProductForEdit(@PathVariable int productId) {
        return updateProductService.getProductForEdit(productId);
    }

    @PutMapping("/api/manager/products/{productId:\\d+}")
    public void updateProduct(@PathVariable int productId, @RequestBody ProductFormDTO request,
            @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId) {
        updateProductService.updateProduct(productId, request, managerId);
    }
}
