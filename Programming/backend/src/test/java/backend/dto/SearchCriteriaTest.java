package backend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.exceptions.InvalidSearchCriteriaException;

/**
 * Unit under test: SearchCriteria.validate(keywordRequired), used by UC02 Search Products
 * (keyword required) and UC03 Filter Products by Price (keyword optional).
 *
 * Testing strategy: black box, from the SRS (UC02 Table 8) and the class design (Lab 06, 4.12.1).
 *
 * Equivalence partitioning
 *   keyword (length after trimming):
 *     invalid: 0 characters (empty string, null, blanks only) when the keyword is required
 *     valid:   0 characters when the keyword is optional
 *     valid:   1 to 100 characters
 *     invalid: more than 100 characters
 *   keywordRequired: true (search), false (filter)
 *   page: invalid: less than 1; valid: 1 or more
 *
 * Boundary value analysis
 *   keyword length: 0, 1, 100, 101
 *   page: 0, 1, 2
 *
 * Order of the checks (one message at a time): empty keyword, then keyword length, then page.
 *
 * No mock is needed: the unit has no dependency.
 */
class SearchCriteriaTest {

    private static final String EMPTY_KEYWORD = "Please enter a keyword.";
    private static final String KEYWORD_TOO_LONG = "The keyword must be at most 100 characters.";
    private static final String INVALID_PAGE = "The page number must be 1 or more.";

    private static SearchCriteria criteria(String keyword, int page) {
        return new SearchCriteria(keyword, SearchType.TITLE, PriceRange.ALL, page);
    }

    private static String keywordOfLength(int length) {
        return "a".repeat(length);
    }

    private static InvalidSearchCriteriaException assertRejected(SearchCriteria criteria, boolean keywordRequired) {
        return assertThrows(InvalidSearchCriteriaException.class, () -> criteria.validate(keywordRequired));
    }

    // covers keyword: 1 to 100 characters (typical value); keywordRequired = true; page = 1 (boundary)
    @Test
    @DisplayName("UT020 search with a typical keyword and page 1 is accepted")
    void ut020_typicalKeywordIsAccepted() {
        SearchCriteria criteria = criteria("clean code", 1);

        assertDoesNotThrow(() -> criteria.validate(true));
    }

    // covers keyword length = 1 (lower boundary of the valid class)
    @Test
    @DisplayName("UT021 search with a 1-character keyword is accepted")
    void ut021_keywordOfOneCharacterIsAccepted() {
        SearchCriteria criteria = criteria(keywordOfLength(1), 1);

        assertDoesNotThrow(() -> criteria.validate(true));
    }

    // covers keyword length = 100 (upper boundary of the valid class)
    @Test
    @DisplayName("UT022 search with a 100-character keyword is accepted")
    void ut022_keywordOfHundredCharactersIsAccepted() {
        SearchCriteria criteria = criteria(keywordOfLength(100), 1);

        assertDoesNotThrow(() -> criteria.validate(true));
    }

    // covers keyword length = 101 (just above the upper boundary)
    @Test
    @DisplayName("UT023 search with a 101-character keyword is rejected")
    void ut023_keywordOfHundredOneCharactersIsRejected() {
        SearchCriteria criteria = criteria(keywordOfLength(101), 1);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(KEYWORD_TOO_LONG, error.getMessage());
    }

    // covers keyword length = 0 (empty string); keywordRequired = true
    @Test
    @DisplayName("UT024 search with an empty keyword is rejected")
    void ut024_emptyKeywordIsRejected() {
        SearchCriteria criteria = criteria("", 1);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(EMPTY_KEYWORD, error.getMessage());
        assertEquals("VALIDATION_ERROR", error.getCode());
    }

    // covers keyword = null (treated as empty); keywordRequired = true
    @Test
    @DisplayName("UT025 search with a null keyword is rejected")
    void ut025_nullKeywordIsRejected() {
        SearchCriteria criteria = criteria(null, 1);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(EMPTY_KEYWORD, error.getMessage());
    }

    // covers keyword = blanks only (length 0 after trimming); keywordRequired = true
    @Test
    @DisplayName("UT026 search with a keyword of spaces only is rejected")
    void ut026_blankKeywordIsRejected() {
        SearchCriteria criteria = criteria("   ", 1);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(EMPTY_KEYWORD, error.getMessage());
    }

    // covers keyword length = 100 after trimming, 104 before: leading / trailing spaces are ignored
    @Test
    @DisplayName("UT027 spaces around a 100-character keyword are not counted")
    void ut027_surroundingSpacesAreNotCounted() {
        SearchCriteria criteria = criteria("  " + keywordOfLength(100) + "  ", 1);

        assertDoesNotThrow(() -> criteria.validate(true));
        assertEquals(100, criteria.getKeyword().length());
    }

    // covers keyword length = 0; keywordRequired = false
    @Test
    @DisplayName("UT028 filter without a keyword is accepted")
    void ut028_filterWithoutKeywordIsAccepted() {
        SearchCriteria criteria = new SearchCriteria("", SearchType.TITLE, PriceRange.UNDER_100K, 1);

        assertDoesNotThrow(() -> criteria.validate(false));
    }

    // covers keyword length = 101; keywordRequired = false: the length rule also applies to the filter
    @Test
    @DisplayName("UT029 filter with a 101-character keyword is rejected")
    void ut029_filterWithTooLongKeywordIsRejected() {
        SearchCriteria criteria = new SearchCriteria(keywordOfLength(101), SearchType.TITLE,
                PriceRange.UNDER_100K, 1);

        InvalidSearchCriteriaException error = assertRejected(criteria, false);

        assertEquals(KEYWORD_TOO_LONG, error.getMessage());
    }

    // covers page = 0 (just below the lower boundary)
    @Test
    @DisplayName("UT030 page 0 is rejected")
    void ut030_pageZeroIsRejected() {
        SearchCriteria criteria = criteria("clean code", 0);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(INVALID_PAGE, error.getMessage());
    }

    // covers page: less than 1 (typical value of the invalid class)
    @Test
    @DisplayName("UT031 a negative page is rejected")
    void ut031_negativePageIsRejected() {
        SearchCriteria criteria = criteria("clean code", -1);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(INVALID_PAGE, error.getMessage());
    }

    // covers page = 2 (just above the lower boundary)
    @Test
    @DisplayName("UT032 page 2 is accepted")
    void ut032_pageTwoIsAccepted() {
        SearchCriteria criteria = criteria("clean code", 2);

        assertDoesNotThrow(() -> criteria.validate(true));
    }

    // covers two invalid inputs at once: empty keyword and page 0; the empty keyword is reported first
    @Test
    @DisplayName("UT033 an empty keyword is reported before an invalid page")
    void ut033_emptyKeywordIsReportedBeforePage() {
        SearchCriteria criteria = criteria("", 0);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(EMPTY_KEYWORD, error.getMessage());
    }

    // covers two invalid inputs at once: 101-character keyword and page 0; the keyword is reported first
    @Test
    @DisplayName("UT034 a too long keyword is reported before an invalid page")
    void ut034_tooLongKeywordIsReportedBeforePage() {
        SearchCriteria criteria = criteria(keywordOfLength(101), 0);

        InvalidSearchCriteriaException error = assertRejected(criteria, true);

        assertEquals(KEYWORD_TOO_LONG, error.getMessage());
    }
}
