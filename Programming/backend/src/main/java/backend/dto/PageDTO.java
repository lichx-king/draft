package backend.dto;

import java.util.List;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only describes one page of a list.
 *   - OCP: Conforms. The item type is a type parameter; a new kind of list needs no change.
 */
/*
 * Coupling:
 *   - None: No dependency: the item type is a type parameter. SearchProductsController and
 *     ManageProductCatalogController create it with data values (data coupling).
 * Cohesion: Functional. Describes one page of a list answer and computes its number of pages.
 */
/** Generic page of a list answer (search, filter, catalog). */
public class PageDTO<T> {

    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final int totalItems;

    public PageDTO(List<T> items, int page, int pageSize, int totalItems) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
    }

    public int getTotalPages() {
        return (totalItems + pageSize - 1) / pageSize;
    }

    public boolean isEmpty() {
        return totalItems == 0;
    }

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public int getTotalItems() { return totalItems; }
}
