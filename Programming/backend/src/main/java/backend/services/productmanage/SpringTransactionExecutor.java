package backend.services.productmanage;

import java.util.function.Supplier;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/*
 * SOLID:
 *   - SRP: Conforms. Delegates transaction execution to Spring's TransactionTemplate.
 *   - DIP: Conforms. Implements the application-owned ITransactionExecutor interface.
 */
/*
 * Coupling:
 *   - TransactionTemplate: Infrastructure dependency isolated in this single adapter component.
 * Cohesion: Functional. Single method executing a Supplier within TransactionTemplate.
 */
/** Spring JDBC implementation of {@link ITransactionExecutor}. */
@Component
public class SpringTransactionExecutor implements ITransactionExecutor {

    private final TransactionTemplate transactionTemplate;

    public SpringTransactionExecutor(TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public <T> T execute(Supplier<T> action) {
        return transactionTemplate.execute(status -> action.get());
    }
}
