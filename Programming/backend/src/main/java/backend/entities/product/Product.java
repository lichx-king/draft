package backend.entities.product;

import java.time.LocalDateTime;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only holds the product data and rules; ProductFactory creates the subclasses.
 *   - OCP: Conforms. A new product type adds a subclass and does not change this class.
 *   - LSP: Conforms. Book, Newspaper, CD and DVD keep every rule of Product and only add data.
 *   - DIP: Conforms. It names none of its subclasses; they depend on Product only.
 */
/*
 * Coupling:
 *   - ProductType: Data coupling. getType() returns one enum value.
 *   - Controllers, DAOs, ProductFormDTO: Data coupling on rule methods (isPriceInRange,
 *     hasEnoughStock, isDeletable); Stamp coupling when whole Product instances are passed.
 * Cohesion: Functional. Holds shared product attributes and enforces core domain rules (60%-120%
 *   price range, stock availability and deletability) in one base entity.
 */

/**
 * Supertype of every product sold by AIMS (table Product). Holds the data shared by
 * Book, Newspaper, CD and DVD. All prices are in VND, excluding VAT.
 */
public abstract class Product {

    public static final double MIN_PRICE_RATIO = 0.6;
    public static final double MAX_PRICE_RATIO = 1.2;

    private int id;
    private String title;
    private String category;
    private String description;
    private String imageUrl;
    private String barcode;
    private double height;
    private double width;
    private double length;
    private double weight;
    private int originalValue;
    private int currentPrice;
    private int qtyStock;
    private boolean active = true;
    private int createdBy;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    /** Returns the type of the product (decides the subtype table). */
    public abstract ProductType getType();

    /** Business rule: the current price must stay within 60% - 120% of the original value. */
    public static boolean isPriceInRange(int originalValue, int currentPrice) {
        return currentPrice >= originalValue * MIN_PRICE_RATIO && currentPrice <= originalValue * MAX_PRICE_RATIO;
    }

    public boolean hasEnoughStock(int quantity) {
        return quantity <= qtyStock;
    }

    /** A product can be deleted only when its stock is 0; otherwise it is deactivated. */
    public boolean isDeletable() {
        return qtyStock == 0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }
    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public int getOriginalValue() { return originalValue; }
    public void setOriginalValue(int originalValue) { this.originalValue = originalValue; }
    public int getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(int currentPrice) { this.currentPrice = currentPrice; }
    public int getQtyStock() { return qtyStock; }
    public void setQtyStock(int qtyStock) { this.qtyStock = qtyStock; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
