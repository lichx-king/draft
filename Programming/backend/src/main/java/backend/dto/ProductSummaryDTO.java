package backend.dto;

import backend.entities.product.Product;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only describes one product card.
 *   - LSP: Conforms. ManagedProductDTO can replace it; it only adds the stock and the status.
 */
/*
 * Coupling:
 *   - Product: Stamp coupling. The constructor receives the whole entity and copies six of its
 *     fields (no stock, no original value). Deliberate: the mapping is written in one place.
 *   - ManagedProductDTO: Data coupling. The subclass only calls super(product). The fields are
 *     protected, so a subclass could change them directly (possible content coupling).
 * Cohesion: Functional. Describes one product card of the Customer.
 */
/** Product shown on a card: never contains originalValue or qtyStock (not for the Customer). */
public class ProductSummaryDTO {

    protected int id;
    protected String title;
    protected String type;
    protected String category;
    protected int currentPrice;
    protected String imageUrl;

    protected ProductSummaryDTO(Product product) {
        this.id = product.getId();
        this.title = product.getTitle();
        this.type = product.getType().name();
        this.category = product.getCategory();
        this.currentPrice = product.getCurrentPrice();
        this.imageUrl = product.getImageUrl();
    }

    public static ProductSummaryDTO fromEntity(Product product) {
        return new ProductSummaryDTO(product);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public int getCurrentPrice() { return currentPrice; }
    public String getImageUrl() { return imageUrl; }
}
