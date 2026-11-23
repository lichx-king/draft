package backend.controls;

import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import backend.daos.ProductDAO;
import backend.daos.ProductHistoryDAO;
import backend.dto.DeleteResultDTO;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.LimitExceededException;
import backend.exceptions.SecurityLimitException;

/**
 * UC13 Delete products: DELETE /api/manager/products with a JSON array of ids. A product with
 * stock is deactivated instead of deleted. At most 10 per request and 20 per manager per day.
 */
@RestController
public class DeleteProductController {

    public static final int MAX_PER_REQUEST = 10;
    public static final int MAX_PER_DAY = 20;

    private final ProductDAO productDAO;
    private final ProductHistoryDAO historyDAO;
    private final TransactionTemplate transaction;

    public DeleteProductController(ProductDAO productDAO, ProductHistoryDAO historyDAO, TransactionTemplate transaction) {
        this.productDAO = productDAO;
        this.historyDAO = historyDAO;
        this.transaction = transaction;
    }

    @DeleteMapping("/api/manager/products")
    public DeleteResultDTO deleteProducts(@RequestBody List<Integer> productIds,
            @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId) {
        List<Integer> ids = productIds.stream().distinct().toList();
        if (ids.isEmpty()) {
            throw new InvalidProductDataException("Select at least one product to delete.");
        }
        if (ids.size() > MAX_PER_REQUEST) {
            throw new LimitExceededException("You can delete at most " + MAX_PER_REQUEST + " products at a time.");
        }
        checkSecurityLimit(managerId, ids.size());

        int deleted = 0;
        int deactivated = 0;
        List<Integer> failedIds = new ArrayList<>();
        for (int id : ids) {
            Product product = productDAO.findProductById(id).orElse(null);
            if (product == null) {
                failedIds.add(id);
                continue;
            }
            try {
                boolean removed = Boolean.TRUE.equals(transaction.execute(status -> {
                    if (product.isDeletable()) {
                        historyDAO.record(id, product.getTitle(), managerId, "DELETE", null);
                        productDAO.delete(id);
                        return true;
                    }
                    historyDAO.record(id, product.getTitle(), managerId, "DEACTIVATE", "Stock " + product.getQtyStock());
                    productDAO.deactivate(id);
                    return false;
                }));
                if (removed) {
                    deleted++;
                } else {
                    deactivated++;
                }
            } catch (RuntimeException e) {
                failedIds.add(id);
            }
        }
        String message = "Deleted " + deleted + ", deactivated " + deactivated + " (still in stock)"
                + (failedIds.isEmpty() ? "." : ", failed " + failedIds.size() + ".");
        return new DeleteResultDTO(deleted + deactivated, failedIds, message);
    }

    private void checkSecurityLimit(int managerId, int count) {
        int done = historyDAO.countDeletionsToday(managerId);
        if (done + count > MAX_PER_DAY) {
            throw new SecurityLimitException("You can delete at most " + MAX_PER_DAY + " products per day. "
                    + "You have " + (MAX_PER_DAY - done) + " left today.");
        }
    }
}
