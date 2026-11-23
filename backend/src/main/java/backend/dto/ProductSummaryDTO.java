package backend.dto;

import backend.entities.product.Product;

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
