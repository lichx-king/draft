package backend.daos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.dto.PriceRange;
import backend.dto.SearchCriteria;
import backend.dto.SearchType;

/**
 * Unit under test: ProductSearchQuery.of(criteria), the condition shared by the result page and the
 * result count of UC02 Search Products and UC03 Filter Products by Price.
 *
 * Testing strategy: from the SRS (UC02 Table 8, UC03 Table 11) and the design of the search query.
 *
 * Equivalence partitioning
 *   criterion: title; category
 *   price range: none; two bounds; lower bound only
 *   keyword: none; short (not in the FULLTEXT index); normal; with LIKE wildcards
 * Boundary value analysis
 *   keyword length for the FULLTEXT index (3 characters): 2
 *
 * No mock is needed: the unit only builds the text and the arguments of the condition.
 */
class ProductSearchQueryTest {

    private static ProductSearchQuery query(String keyword, SearchType type, PriceRange range) {
        return ProductSearchQuery.of(new SearchCriteria(keyword, type, range, 1));
    }

    @Test
    @DisplayName("UT035 title search uses the FULLTEXT index and LIKE")
    void ut035_titleSearch() {
        ProductSearchQuery query = query("clean", SearchType.TITLE, PriceRange.ALL);

        assertEquals(" WHERE isActive = TRUE AND (MATCH(title) AGAINST(? IN NATURAL LANGUAGE MODE) OR title LIKE ?)",
                query.where());
        assertEquals(List.of("clean", "%clean%"), query.args());
    }

    @Test
    @DisplayName("UT036 a 2-character title keyword uses LIKE only")
    void ut036_shortTitleSearch() {
        ProductSearchQuery query = query("ab", SearchType.TITLE, PriceRange.ALL);

        assertEquals(" WHERE isActive = TRUE AND title LIKE ?", query.where());
        assertEquals(List.of("%ab%"), query.args());
    }

    @Test
    @DisplayName("UT037 category search escapes the LIKE wildcards of the keyword")
    void ut037_categorySearchEscapesWildcards() {
        ProductSearchQuery query = query("50%_\\", SearchType.CATEGORY, PriceRange.ALL);

        assertEquals(" WHERE isActive = TRUE AND category LIKE ?", query.where());
        assertEquals(List.of("%50\\%\\_\\\\%"), query.args());
    }

    @Test
    @DisplayName("UT038 a price range without keyword adds only the two bounds")
    void ut038_priceRangeOnly() {
        ProductSearchQuery query = query("", SearchType.TITLE, PriceRange.FROM_100K_TO_300K);

        assertEquals(" WHERE isActive = TRUE AND currentPrice >= ? AND currentPrice < ?", query.where());
        assertEquals(List.of(100_000, 300_000), query.args());
    }

    @Test
    @DisplayName("UT039 the highest price range has no upper bound")
    void ut039_openPriceRange() {
        ProductSearchQuery query = query("dvd", SearchType.CATEGORY, PriceRange.OVER_500K);

        assertEquals(" WHERE isActive = TRUE AND category LIKE ? AND currentPrice >= ?", query.where());
        assertEquals(List.of("%dvd%", 500_000), query.args());
    }
}
