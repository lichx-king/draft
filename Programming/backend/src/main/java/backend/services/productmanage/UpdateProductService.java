package backend.services.productmanage;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.daos.IProductEditor;
import backend.daos.IProductHistoryRepository;
import backend.daos.IStockAdjustmentRepository;
import backend.dto.ProductFormDTO;
import backend.entities.product.HistoryAction;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.ProductNotFoundException;
import backend.services.productform.ProductFormMapper;

/*
 * Design Decision (Application service without a GoF pattern):
 *   - Rationale: UC12 enforces fixed business rules (immutable product type, mandatory reason for
 *     stock change, audit history recording) inside one transaction. Separating it from the HTTP
 *     controller and delegating diff formatting to ProductChangeFormatter solves SRP, ISP and DIP
 *     without heavy behavioral patterns.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Coordinates only the UC12 load-and-update workflow; HTTP binding stays in
 *     UpdateProductController and audit formatting stays in ProductChangeFormatter.
 *   - ISP: Conforms. Uses IProductEditor (2 methods) instead of the 15-method ProductDAO.
 *   - DIP: Conforms. Depends on repository interfaces and relies on DAO-level exception translation.
 */
/*
 * Coupling:
 *   - ProductFormMapper, ProductChangeFormatter: Stamp coupling on Product / ProductFormDTO.
 *   - IProductEditor, IProductHistoryRepository, IStockAdjustmentRepository: Interface coupling.
 * Cohesion: Functional. Loads and persists product edits for UC12.
 */
/** Application service for UC12 Edit Product. */
@Service
public class UpdateProductService {

    private final IProductEditor productEditor;
    private final IProductHistoryRepository historyRepository;
    private final IStockAdjustmentRepository stockAdjustmentRepository;
    private final ProductFormMapper formMapper;
    private final ProductChangeFormatter changeFormatter;

    public UpdateProductService(IProductEditor productEditor,
            IProductHistoryRepository historyRepository,
            IStockAdjustmentRepository stockAdjustmentRepository,
            ProductFormMapper formMapper,
            ProductChangeFormatter changeFormatter) {
        this.productEditor = productEditor;
        this.historyRepository = historyRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.formMapper = formMapper;
        this.changeFormatter = changeFormatter;
    }

    /** Loads an existing product and converts it into a form DTO for the edit screen. */
    public ProductFormDTO getProductForEdit(int productId) {
        return formMapper.fromEntity(find(productId));
    }

    @Transactional
    public void updateProduct(int productId, ProductFormDTO request, int managerId) {
        Product before = find(productId);
        if (request == null || !before.getType().name().equalsIgnoreCase(String.valueOf(request.type()))) {
            throw new InvalidProductDataException("The product type cannot be changed.");
        }
        Product after = formMapper.toEntity(request);
        after.setId(productId);
        int stockChange = after.getQtyStock() - before.getQtyStock();
        String reason = request.stockChangeReason() == null ? "" : request.stockChangeReason().trim();
        if (stockChange != 0 && reason.isEmpty()) {
            throw new InvalidProductDataException("Enter the reason for the stock change.");
        }
        productEditor.updateProduct(after);
        if (stockChange != 0) {
            stockAdjustmentRepository.record(productId, managerId, stockChange, after.getQtyStock(), reason);
        }
        historyRepository.record(
                productId, after.getTitle(), managerId, HistoryAction.EDIT,
                changeFormatter.describeChanges(formMapper.fromEntity(before), formMapper.fromEntity(after)));
    }

    private Product find(int productId) {
        return productEditor.findProductById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }
}
