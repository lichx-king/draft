package backend.dto;

import backend.exceptions.InvalidSearchCriteriaException;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only holds and validates the search parameters.
 *   - DIP: Conforms. It has no dependency and is unit tested without mocks (UT020-UT034).
 */
/*
 * Coupling:
 *   - SearchType, PriceRange: Data coupling. Stores one enum value of each.
 *   - InvalidSearchCriteriaException: Data coupling. Only a message is passed.
 *   - SearchProductsController: Control coupling. The caller passes keywordRequired to validate(),
 *     which decides whether the empty-keyword check runs.
 *   - ProductDAO, ProductSearchQuery: Data coupling. Reads the keyword, the search type, the price
 *     range, the offset and the page size through getters.
 * Cohesion: Functional. Holds and validates one set of search / filter parameters; getOffset()
 *   turns the page into rows to skip for the same query.
 */
/** Validated search / filter parameters; used by SearchProductsController and ProductDAO. */
public class SearchCriteria {

    public static final int PAGE_SIZE = 20;
    public static final int MAX_KEYWORD_LENGTH = 100;

    private final String keyword;
    private final SearchType searchType;
    private final PriceRange priceRange;
    private final int page;

    public SearchCriteria(String keyword, SearchType searchType, PriceRange priceRange, int page) {
        this.keyword = keyword == null ? "" : keyword.trim();
        this.searchType = searchType == null ? SearchType.TITLE : searchType;
        this.priceRange = priceRange == null ? PriceRange.ALL : priceRange;
        this.page = page;
    }

    /** Checks the criteria in the standard order: empty first, then format. */
    public void validate(boolean keywordRequired) {
        if (keywordRequired && keyword.isEmpty()) {
            throw new InvalidSearchCriteriaException("Please enter a keyword.");
        }
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            throw new InvalidSearchCriteriaException(
                    "The keyword must be at most " + MAX_KEYWORD_LENGTH + " characters.");
        }
        if (page < 1) {
            throw new InvalidSearchCriteriaException("The page number must be 1 or more.");
        }
    }

    public boolean hasKeyword() {
        return !keyword.isEmpty();
    }

    public int getOffset() {
        return (page - 1) * PAGE_SIZE;
    }

    public String getKeyword() { return keyword; }
    public SearchType getSearchType() { return searchType; }
    public PriceRange getPriceRange() { return priceRange; }
    public int getPage() { return page; }
    public int getPageSize() { return PAGE_SIZE; }
}
