package backend.daos;

import java.util.ArrayList;
import java.util.List;

import backend.dto.PriceRange;
import backend.dto.SearchCriteria;

/*
 * Design Decision (Extracted class instead of one Strategy per SearchType):
 *   - Rationale: There are two search criteria and each one is a single SQL condition, so a strategy
 *     class for each would cost more than it brings. The switch has no default branch: a new
 *     SearchType does not compile until it has a condition here, and ProductDAO does not change.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only turns search criteria into a WHERE clause; ProductDAO runs it.
 */
/*
 * Coupling:
 *   - SearchCriteria: Stamp coupling. Reads the keyword, the search type and the price range.
 *   - SearchType: Control coupling. The type decides which condition is written.
 *   - PriceRange: Data coupling. Reads the two bounds.
 * Cohesion: Functional. Builds one WHERE clause and its arguments.
 */
/**
 * WHERE clause shared by ProductDAO.findProducts() and countProducts(), so the price filter stays
 * correct on every page. Title: FULLTEXT ft_product_title, plus LIKE so that short words and parts
 * of words also match. Category: LIKE. Price: lower bound inclusive, upper exclusive.
 */
record ProductSearchQuery(String where, List<Object> args) {

    /** Shorter keywords are not in the FULLTEXT index (innodb_ft_min_token_size). */
    private static final int MIN_FULLTEXT_LENGTH = 3;

    static ProductSearchQuery of(SearchCriteria criteria) {
        StringBuilder where = new StringBuilder(" WHERE isActive = TRUE");
        List<Object> args = new ArrayList<>();
        if (criteria.hasKeyword()) {
            addKeyword(criteria, where, args);
        }
        addPriceRange(criteria.getPriceRange(), where, args);
        return new ProductSearchQuery(where.toString(), args);
    }

    private static void addKeyword(SearchCriteria criteria, StringBuilder where, List<Object> args) {
        String keyword = criteria.getKeyword();
        String condition = switch (criteria.getSearchType()) {
            case TITLE -> {
                if (keyword.length() < MIN_FULLTEXT_LENGTH) {
                    yield "title LIKE ?";
                }
                args.add(keyword);
                yield "(MATCH(title) AGAINST(? IN NATURAL LANGUAGE MODE) OR title LIKE ?)";
            }
            case CATEGORY -> "category LIKE ?";
        };
        where.append(" AND ").append(condition);
        args.add("%" + escapeLike(keyword) + "%");
    }

    private static void addPriceRange(PriceRange range, StringBuilder where, List<Object> args) {
        if (range == PriceRange.ALL) {
            return;
        }
        where.append(" AND currentPrice >= ?");
        args.add(range.getMinPrice());
        if (range.getMaxPrice() != null) {
            where.append(" AND currentPrice < ?");
            args.add(range.getMaxPrice());
        }
    }

    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
