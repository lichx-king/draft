package backend.controls;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.ProductDAO;
import backend.dto.PageDTO;
import backend.dto.PriceRange;
import backend.dto.ProductSummaryDTO;
import backend.dto.SearchCriteria;
import backend.dto.SearchType;

/**
 * GET /api/products/search and /api/products/filter. Searches active products by title or
 * category and filters them by price range.
 */
@RestController
public class SearchProductsController {

    private final ProductDAO productDAO;

    public SearchProductsController(ProductDAO productDAO) {
        this.productDAO = productDAO;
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
                productDAO.findProducts(criteria).stream().map(ProductSummaryDTO::fromEntity).toList(),
                criteria.getPage(), criteria.getPageSize(), productDAO.countProducts(criteria));
    }
}
