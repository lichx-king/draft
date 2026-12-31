package backend.dto;

/*
 * Design Decision (Kept as it is, no pattern):
 *   - Rationale: The ranges come from the problem statement and rarely change. Serving five constants
 *     through an endpoint would add a request and a loading state to the first screen. The two lists
 *     share their codes, and an unknown code is answered with HTTP 400 at once.
 */
/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only lists the price ranges and their bounds.
 *   - OCP: Issue, accepted. The ranges are written again in the frontend PriceRange; a new range
 *     requires editing both.
 */
/*
 * Coupling:
 *   - None: No dependency. SearchCriteria, SearchProductsController and ProductSearchQuery read
 *     getMinPrice() and getMaxPrice() (data coupling).
 * Cohesion: Functional. Lists the price ranges of the filter with their bounds. contains() is not
 *   used by any class.
 */
/**
 * Price ranges of the filter (problem statement). Lower bound inclusive, upper bound
 * exclusive (null = none).
 */
public enum PriceRange {
    ALL(0, null),
    UNDER_100K(0, 100_000),
    FROM_100K_TO_300K(100_000, 300_000),
    FROM_300K_TO_500K(300_000, 500_000),
    OVER_500K(500_000, null);

    private final int minPrice;
    private final Integer maxPrice;

    PriceRange(int minPrice, Integer maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public boolean contains(int price) {
        return price >= minPrice && (maxPrice == null || price < maxPrice);
    }

    public int getMinPrice() { return minPrice; }
    public Integer getMaxPrice() { return maxPrice; }
}
