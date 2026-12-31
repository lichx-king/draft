package backend.controls;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.IProductReader;
import backend.dto.PageDTO;
import backend.dto.PriceRange;
import backend.dto.ProductSummaryDTO;
import backend.dto.SearchCriteria;
import backend.dto.SearchType;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only searches and filters products (UC02, UC03).
 *   - ISP: Conforms. It depends on IProductReader, which has no write method.
 *   - DIP: Conforms. It receives the IProductReader interface by injection, not the JDBC class.
 */
/*
 * Coupling:
 *   - SearchCriteria: Control coupling. validate(true) for a search and validate(false) for a
 *     filter: the flag decides whether the empty-keyword check runs. The constructor takes four
 *     simple values (data coupling).
 *   - IProductReader: Stamp coupling. findProducts() and countProducts() receive the whole
 *     SearchCriteria; countProducts() does not use the page. Deliberate: both queries build the
 *     same WHERE clause from one object.
 *   - SearchType, PriceRange: Data coupling. Enum values read from the request and passed on.
 *   - PageDTO: Data coupling. The constructor takes the item list and three numbers.
 *   - ProductSummaryDTO, Product: Stamp coupling. fromEntity() receives the whole Product and
 *     copies six of its fields.
 * Cohesion: Communicational. searchProducts() and filterProducts() are two operations (UC02, UC03)
 *   that build the same SearchCriteria and share findPage() to return the same PageDTO.
 */
/**
 * GET /api/products/search and /api/products/filter. Searches active products by title or
 * category and filters them by price range.
 */
@RestController
public class SearchProductsController {

    private final IProductReader productReader;

    public SearchProductsController(IProductReader productReader) {
        this.productReader = productReader;
    }

    @GetMapping("/api/products/search")
    public PageDTO<ProductSummaryDTO> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "TITLE") SearchType searchType,
            @RequestParam(defaultValue = "ALL") PriceRange priceRange,
            @RequestParam(defaultValue = "1") int page) {
        SearchCriteria criteria = new SearchCriteria(keyword, searchType, priceRange, page);
        criteria.validate(true);
        return findPage(criteria);
    }

    @GetMapping("/api/products/filter")
    public PageDTO<ProductSummaryDTO> filterProducts(
            @RequestParam PriceRange priceRange,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "TITLE") SearchType searchType,
            @RequestParam(defaultValue = "1") int page) {
        SearchCriteria criteria = new SearchCriteria(keyword, searchType, priceRange, page);
        criteria.validate(false);
        return findPage(criteria);
    }

    private PageDTO<ProductSummaryDTO> findPage(SearchCriteria criteria) {
        return new PageDTO<>(
                productReader.findProducts(criteria).stream().map(ProductSummaryDTO::fromEntity).toList(),
                criteria.getPage(), criteria.getPageSize(), productReader.countProducts(criteria));
    }
}
