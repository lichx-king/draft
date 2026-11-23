package backend.entities.product;

import java.time.LocalDateTime;

/**
 * One add / edit / delete / deactivate action of a Product Manager (table ProductHistory).
 * Also the source of the 20-deletions-per-day limit. Written by ProductHistoryDAO.
 */
public class ProductHistory {

    private long id;
    private final Integer productId;
    private final String productTitle;
    private final int pmId;
    private final HistoryAction action;
    private final String details;
    private LocalDateTime createdAt = LocalDateTime.now();

    public ProductHistory(Integer productId, String productTitle, int pmId, HistoryAction action, String details) {
        this.productId = productId;
        this.productTitle = productTitle;
        this.pmId = pmId;
        this.action = action;
        this.details = details;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Integer getProductId() { return productId; }
    public String getProductTitle() { return productTitle; }
    public int getPmId() { return pmId; }
    public HistoryAction getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
