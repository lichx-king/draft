package backend.exceptions;

import java.util.List;

import backend.dto.CartDTO.StockShortageDTO;

/** Some cart lines need more than the stock; details lists the available quantity of each. */
public class InsufficientStockException extends AimsException {

    public InsufficientStockException(List<StockShortageDTO> shortages) {
        super("INSUFFICIENT_STOCK", "Some products do not have enough stock. Please update your cart.", shortages);
    }
}
