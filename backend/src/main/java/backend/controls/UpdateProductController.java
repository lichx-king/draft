package backend.controls;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import backend.daos.ProductDAO;
import backend.daos.ProductHistoryDAO;
import backend.daos.StockAdjustmentDAO;
import backend.dto.ProductFormDTO;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.ProductNotFoundException;

/** UC12 Edit product: GET .../{id}/form fills the edit form, PUT .../{id} saves it. */
@RestController
public class UpdateProductController {

    private final ProductDAO productDAO;
    private final ProductHistoryDAO historyDAO;
    private final StockAdjustmentDAO stockAdjustmentDAO;

    public UpdateProductController(ProductDAO productDAO, ProductHistoryDAO historyDAO,
            StockAdjustmentDAO stockAdjustmentDAO) {
        this.productDAO = productDAO;
        this.historyDAO = historyDAO;
        this.stockAdjustmentDAO = stockAdjustmentDAO;
    }

    @GetMapping("/api/manager/products/{productId:\\d+}/form")
    public ProductFormDTO getProductForEdit(@PathVariable int productId) {
        return ProductFormDTO.fromEntity(find(productId));
    }

    @PutMapping("/api/manager/products/{productId:\\d+}")
    @Transactional
    public void updateProduct(@PathVariable int productId, @RequestBody ProductFormDTO request,
            @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId) {
        Product before = find(productId);
        if (!before.getType().name().equalsIgnoreCase(String.valueOf(request.type()))) {
            throw new InvalidProductDataException("The product type cannot be changed.");
        }
        Product after = request.toEntity();
        after.setId(productId);
        int stockChange = after.getQtyStock() - before.getQtyStock();
        String reason = request.stockChangeReason() == null ? "" : request.stockChangeReason().trim();
        if (stockChange != 0 && reason.isEmpty()) {
            throw new InvalidProductDataException("Enter the reason for the stock change.");
        }
        try {
            productDAO.updateProduct(after);
        } catch (DuplicateKeyException e) {
            throw new InvalidProductDataException("Barcode " + after.getBarcode() + " is already used by another product.");
        }
        if (stockChange != 0) {
            stockAdjustmentDAO.record(productId, managerId, stockChange, after.getQtyStock(), reason);
        }
        historyDAO.record(productId, after.getTitle(), managerId, "EDIT", describeChanges(before, after));
    }

    private Product find(int productId) {
        return productDAO.findProductById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
    }

    /** Old and new values of the main fields, stored in ProductHistory.details. */
    private String describeChanges(Product before, Product after) {
        List<String> changes = new ArrayList<>();
        compare(changes, "title", before.getTitle(), after.getTitle());
        compare(changes, "category", before.getCategory(), after.getCategory());
        compare(changes, "barcode", before.getBarcode(), after.getBarcode());
        compare(changes, "originalValue", before.getOriginalValue(), after.getOriginalValue());
        compare(changes, "currentPrice", before.getCurrentPrice(), after.getCurrentPrice());
        compare(changes, "qtyStock", before.getQtyStock(), after.getQtyStock());
        return changes.isEmpty() ? "Details updated" : String.join("; ", changes);
    }

    private void compare(List<String> changes, String field, Object before, Object after) {
        if (!Objects.equals(before, after)) {
            changes.add(field + ": " + before + " -> " + after);
        }
    }
}
