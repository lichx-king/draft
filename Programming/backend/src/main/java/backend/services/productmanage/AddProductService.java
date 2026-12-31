package backend.services.productmanage;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.daos.IProductCreator;
import backend.daos.IProductHistoryRepository;
import backend.daos.IStockAdjustmentRepository;
import backend.dto.ProductFormDTO;
import backend.entities.product.HistoryAction;
import backend.entities.product.Product;
import backend.services.productform.ProductFormMapper;

/*
 * Design Decision (Application service without a GoF pattern):
 *   - Rationale: UC11 has one fixed transactional sequence (map, insert, audit, optional initial
 *     stock). Using a plain service with narrow repository interfaces resolves SRP, ISP and DIP
 *     directly; adding Observer or Command here would add indirection without a second subscriber
 *     or undo requirement, and would obscure transactional ordering.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Owns only the UC11 product creation workflow and initial-stock audit rule.
 *   - ISP: Conforms. Uses IProductCreator (1 method), IProductHistoryRepository and
 *     IStockAdjustmentRepository instead of the full ProductDAO.
 *   - DIP: Conforms. Depends exclusively on repository interfaces and never catches JDBC exceptions.
 */
/*
 * Coupling:
 *   - ProductFormMapper: Stamp coupling on ProductFormDTO / Product.
 *   - IProductCreator, IProductHistoryRepository, IStockAdjustmentRepository: Interface coupling.
 * Cohesion: Functional. One transactional use case: add a new product (UC11).
 */
/** Application service for UC11 Add Product. */
@Service
public class AddProductService {

    private final IProductCreator productCreator;
    private final IProductHistoryRepository historyRepository;
    private final IStockAdjustmentRepository stockAdjustmentRepository;
    private final ProductFormMapper formMapper;

    public AddProductService(IProductCreator productCreator,
            IProductHistoryRepository historyRepository,
            IStockAdjustmentRepository stockAdjustmentRepository,
            ProductFormMapper formMapper) {
        this.productCreator = productCreator;
        this.historyRepository = historyRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.formMapper = formMapper;
    }

    @Transactional
    public int addProduct(ProductFormDTO request, int managerId) {
        Product product = formMapper.toEntity(request);
        int productId = productCreator.insertProduct(product, managerId);
        historyRepository.record(productId, product.getTitle(), managerId, HistoryAction.ADD, null);
        if (product.getQtyStock() > 0) {
            stockAdjustmentRepository.record(
                    productId, managerId, product.getQtyStock(), product.getQtyStock(), "Initial stock");
        }
        return productId;
    }
}
