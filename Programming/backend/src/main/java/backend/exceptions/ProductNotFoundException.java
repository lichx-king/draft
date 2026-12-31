package backend.exceptions;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: the product does not exist.
 */
/** No product has this ID (or it is deactivated, Customer view). HTTP 404. */
public class ProductNotFoundException extends AimsException {

    private final int productId;

    public ProductNotFoundException(int productId) {
        super("NOT_FOUND", "Product " + productId + " was not found.");
        this.productId = productId;
    }

    public int getProductId() {
        return productId;
    }
}
