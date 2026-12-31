package backend.exceptions;

import java.util.List;

import backend.dto.CartDTO.StockShortageDTO;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 *   - StockShortageDTO: Stamp coupling. The list of shortages is passed as untyped details.
 * Cohesion: Functional. Reports one error: some products lack stock.
 */
/** Some cart lines need more than the stock; details lists the available quantity of each. */
public class InsufficientStockException extends AimsException {

    public InsufficientStockException(List<StockShortageDTO> shortages) {
        super("INSUFFICIENT_STOCK", "Some products do not have enough stock. Please update your cart.", shortages);
    }
}
