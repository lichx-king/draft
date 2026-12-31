package backend.services.productmanage;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import backend.daos.IProductHistoryRepository;
import backend.daos.IProductRemover;
import backend.dto.DeleteResultDTO;
import backend.entities.product.HistoryAction;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.LimitExceededException;
import backend.exceptions.SecurityLimitException;

/*
 * Design Decision (Application service + ITransactionExecutor, no GoF pattern):
 *   - Rationale: Delete vs. deactivate is a two-branch domain invariant on Product.isDeletable()
 *     with strict ordering (DELETE history must be written before DELETE FROM Product inside the
 *     same per-product transaction). Neither Command nor Observer improves clarity here; moving
 *     quota rules, cutoff computation and loop orchestration into this service with narrow
 *     interfaces resolves SRP, ISP and DIP directly.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Owns UC13 batch/daily deletion quotas (including eligible actions and daily
 *     window) and per-product delete-or-deactivate execution.
 *   - ISP: Conforms. Depends on IProductRemover (3 methods) rather than the full ProductDAO.
 *   - DIP: Conforms. Depends only on IProductRemover, IProductHistoryRepository, ITransactionExecutor
 *     and Clock instead of concrete JDBC DAOs and Spring's TransactionTemplate.
 */
/*
 * Coupling:
 *   - IProductRemover, IProductHistoryRepository, ITransactionExecutor: Interface coupling.
 *   - Product, DeleteResultDTO, HistoryAction: Data/Stamp coupling.
 * Cohesion: Functional. Enforces UC13 deletion policies and processes batch removal requests.
 */
/** Application service for UC13 Delete / Deactivate Products. */
@Service
public class DeleteProductService {

    public static final int MAX_PER_REQUEST = 10;
    public static final int MAX_PER_DAY = 20;
    public static final List<HistoryAction> QUOTA_ACTIONS = List.of(HistoryAction.DELETE, HistoryAction.DEACTIVATE);

    private final IProductRemover productRemover;
    private final IProductHistoryRepository historyRepository;
    private final ITransactionExecutor transactionExecutor;
    private final Clock clock;

    @Autowired
    public DeleteProductService(IProductRemover productRemover,
            IProductHistoryRepository historyRepository,
            ITransactionExecutor transactionExecutor) {
        this(productRemover, historyRepository, transactionExecutor, Clock.systemDefaultZone());
    }

    public DeleteProductService(IProductRemover productRemover,
            IProductHistoryRepository historyRepository,
            ITransactionExecutor transactionExecutor,
            Clock clock) {
        this.productRemover = productRemover;
        this.historyRepository = historyRepository;
        this.transactionExecutor = transactionExecutor;
        this.clock = clock;
    }

    public DeleteResultDTO deleteProducts(List<Integer> productIds, int managerId) {
        List<Integer> ids = productIds == null ? List.of() : productIds.stream().distinct().toList();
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
            Product product = productRemover.findProductById(id).orElse(null);
            if (product == null) {
                failedIds.add(id);
                continue;
            }
            try {
                boolean removed = Boolean.TRUE.equals(transactionExecutor.execute(() -> {
                    if (product.isDeletable()) {
                        historyRepository.record(id, product.getTitle(), managerId, HistoryAction.DELETE, null);
                        productRemover.delete(id);
                        return true;
                    }
                    historyRepository.record(
                            id, product.getTitle(), managerId, HistoryAction.DEACTIVATE,
                            "Stock " + product.getQtyStock());
                    productRemover.deactivate(id);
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
        String message = deleted + (deleted == 1 ? " product" : " products") + " deleted, " + deactivated + " deactivated"
                + (failedIds.isEmpty() ? "." : ", " + failedIds.size() + " failed.");
        return new DeleteResultDTO(deleted, deactivated, failedIds, message);
    }

    private void checkSecurityLimit(int managerId, int count) {
        LocalDateTime startOfToday = LocalDate.now(clock).atStartOfDay();
        int done = historyRepository.countActionsSince(managerId, QUOTA_ACTIONS, startOfToday);
        if (done + count > MAX_PER_DAY) {
            throw new SecurityLimitException("You can delete at most " + MAX_PER_DAY + " products per day. "
                    + "You have " + (MAX_PER_DAY - done) + " left today.");
        }
    }
}
