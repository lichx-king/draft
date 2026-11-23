package backend.controls;

import java.util.Map;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import backend.daos.ProductDAO;
import backend.daos.ProductHistoryDAO;
import backend.daos.StockAdjustmentDAO;
import backend.dto.ProductFormDTO;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;

/** UC11 Add product: POST /api/manager/products, answers {"id": newId}. */
@RestController
public class AddProductController {

    private final ProductDAO productDAO;
    private final ProductHistoryDAO historyDAO;
    private final StockAdjustmentDAO stockAdjustmentDAO;

    public AddProductController(ProductDAO productDAO, ProductHistoryDAO historyDAO,
            StockAdjustmentDAO stockAdjustmentDAO) {
        this.productDAO = productDAO;
        this.historyDAO = historyDAO;
        this.stockAdjustmentDAO = stockAdjustmentDAO;
    }

    @PostMapping("/api/manager/products")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, Integer> addProduct(@RequestBody ProductFormDTO request,
            @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId) {
        Product product = request.toEntity();
        int productId;
        try {
            productId = productDAO.insertProduct(product, managerId);
        } catch (DuplicateKeyException e) {
            throw new InvalidProductDataException("Barcode " + product.getBarcode() + " is already used by another product.");
        }
        historyDAO.record(productId, product.getTitle(), managerId, "ADD", null);
        if (product.getQtyStock() > 0) {
            stockAdjustmentDAO.record(productId, managerId, product.getQtyStock(), product.getQtyStock(), "Initial stock");
        }
        return Map.of("id", productId);
    }
}
