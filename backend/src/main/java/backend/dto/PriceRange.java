package backend.dto;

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
