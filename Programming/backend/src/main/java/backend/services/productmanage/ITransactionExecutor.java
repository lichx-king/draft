package backend.services.productmanage;

import java.util.function.Supplier;

/*
 * Design Decision (Functional transaction boundary interface, no GoF pattern):
 *   - Rationale: DeleteProductService executes one isolated transaction per product so partial
 *     failures do not roll back already-processed items. Wrapping TransactionTemplate behind this
 *     one-method interface removes Spring's transaction infrastructure from the service and makes
 *     policy unit tests run with a plain lambda (Supplier::get). OrderSettlementService uses it to
 *     clear the pending order and the cart only after the commit.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Single operation needed by per-item transactional workflows.
 *   - DIP: Conforms. DeleteProductService and OrderSettlementService depend on this abstraction instead
 *     of TransactionTemplate.
 */
/*
 * Coupling:
 *   - None: Depends only on java.util.function.Supplier.
 * Cohesion: Functional. Runs a callback inside one transaction boundary.
 */
/** Abstraction for running a unit of work inside a single transaction. */
@FunctionalInterface
public interface ITransactionExecutor {

    <T> T execute(Supplier<T> action);
}
