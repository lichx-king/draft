package backend.daos;

/*
 * SOLID (ISP & DIP Port for Order Settlement / UC08):
 *   - Role: Narrow single-method stock-deduction port implemented by ProductDAO so order settlement
 *     never depends on concrete ProductDAO or its 14 read/CRUD methods.
 */
/** Narrow port for deducting sold stock quantities when a paid order is settled. */
public interface IProductStockUpdater {

    void decreaseStock(int productId, int quantity);
}
