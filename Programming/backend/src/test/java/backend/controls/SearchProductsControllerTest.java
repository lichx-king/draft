package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import backend.daos.IProductReader;
import backend.dto.PageDTO;
import backend.dto.PriceRange;
import backend.dto.ProductSummaryDTO;
import backend.dto.SearchCriteria;
import backend.dto.SearchType;
import backend.entities.product.Book;
import backend.entities.product.Product;
import backend.exceptions.InvalidSearchCriteriaException;

/**
 * Unit under test: SearchProductsController.searchProducts() and filterProducts(), used by
 * UC02 Search Products and UC03 Filter Products by Price.
 *
 * Testing strategy: black box, from the SRS (UC02 Tables 7 to 9, UC03 Tables 10 to 12).
 *
 * Equivalence partitioning
 *   matching products: none; some, on several pages
 *   keyword: missing (invalid for a search, valid for a filter); present
 *
 * The limits of the keyword and of the page number are covered by SearchCriteriaTest.
 * The product store is a mock of IProductReader: no database is used.
 */
@ExtendWith(MockitoExtension.class)
class SearchProductsControllerTest {

    @Mock
    private IProductReader productReader;

    private SearchProductsController controller;

    @BeforeEach
    void setUp() {
        controller = new SearchProductsController(productReader);
    }

    private static Product book(int id) {
        Product book = new Book();
        book.setId(id);
        book.setTitle("Clean Code");
        return book;
    }

    /** The criteria that the controller sent to the product store. */
    private SearchCriteria sentCriteria() {
        ArgumentCaptor<SearchCriteria> criteria = ArgumentCaptor.forClass(SearchCriteria.class);
        verify(productReader).findProducts(criteria.capture());
        verify(productReader).countProducts(criteria.getValue());
        return criteria.getValue();
    }

    // covers matching products: some, on several pages (41 products, 20 per page: 3 pages)
    @Test
    @DisplayName("UT124 search returns the requested page with the total number of products and pages")
    void ut124_searchReturnsThePage() {
        when(productReader.findProducts(any())).thenReturn(List.of(book(41)));
        when(productReader.countProducts(any())).thenReturn(41);

        PageDTO<ProductSummaryDTO> page =
                controller.searchProducts(" clean ", SearchType.TITLE, PriceRange.FROM_100K_TO_300K, 3);

        assertEquals(List.of(41), page.getItems().stream().map(ProductSummaryDTO::getId).toList());
        assertEquals(3, page.getPage());
        assertEquals(20, page.getPageSize());
        assertEquals(41, page.getTotalItems());
        assertEquals(3, page.getTotalPages());
        SearchCriteria criteria = sentCriteria();
        assertEquals("clean", criteria.getKeyword());
        assertEquals(SearchType.TITLE, criteria.getSearchType());
        assertEquals(PriceRange.FROM_100K_TO_300K, criteria.getPriceRange());
        assertEquals(40, criteria.getOffset());
    }

    // covers matching products: none
    @Test
    @DisplayName("UT125 search without a match returns an empty page")
    void ut125_searchWithoutMatch() {
        when(productReader.findProducts(any())).thenReturn(List.of());
        when(productReader.countProducts(any())).thenReturn(0);

        PageDTO<ProductSummaryDTO> page = controller.searchProducts("zzz", SearchType.CATEGORY, PriceRange.ALL, 1);

        assertTrue(page.isEmpty());
        assertEquals(0, page.getTotalPages());
        assertEquals(List.of(), page.getItems());
    }

    // covers keyword: missing, search
    @Test
    @DisplayName("UT126 search without a keyword is rejected and the product store is not read")
    void ut126_searchWithoutKeyword() {
        InvalidSearchCriteriaException e = assertThrows(InvalidSearchCriteriaException.class,
                () -> controller.searchProducts(null, SearchType.TITLE, PriceRange.ALL, 1));

        assertEquals("Please enter a keyword.", e.getMessage());
        verifyNoInteractions(productReader);
    }

    // covers keyword: missing, filter
    @Test
    @DisplayName("UT127 filter without a keyword finds all active products of the price range")
    void ut127_filterWithoutKeyword() {
        when(productReader.findProducts(any())).thenReturn(List.of(book(1), book(2)));
        when(productReader.countProducts(any())).thenReturn(2);

        PageDTO<ProductSummaryDTO> page = controller.filterProducts(PriceRange.OVER_500K, "", SearchType.TITLE, 1);

        assertEquals(2, page.getTotalItems());
        assertEquals(1, page.getTotalPages());
        SearchCriteria criteria = sentCriteria();
        assertEquals("", criteria.getKeyword());
        assertEquals(PriceRange.OVER_500K, criteria.getPriceRange());
    }
}
