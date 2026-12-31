package backend.utils;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral, lookup of the strategies):
 *   - Role: Keeps one strategy per ProductType and returns the one of a given type.
 *   - Purpose: Replaces the switch / instanceof chains on the product type. It is checked when the
 *     application starts, so a type without a strategy stops the start instead of failing on the
 *     first request for such a product.
 */
/*
 * SOLID:
 *   - OCP: Conforms. A new product type adds a strategy; this class does not change.
 */
/*
 * Coupling:
 *   - ProductType: Data coupling. Used only as a key.
 * Cohesion: Functional. Finds the strategy of a product type.
 */
/** One strategy for each product type. */
public final class ProductTypeRegistry<S> {

    private final Map<ProductType, S> strategies = new EnumMap<>(ProductType.class);

    public ProductTypeRegistry(List<? extends S> all, Function<S, ProductType> typeOf) {
        for (S strategy : all) {
            S other = strategies.put(typeOf.apply(strategy), strategy);
            if (other != null) {
                throw new IllegalStateException("Two strategies for " + typeOf.apply(strategy) + ": "
                        + other.getClass().getSimpleName() + ", " + strategy.getClass().getSimpleName());
            }
        }
        for (ProductType type : ProductType.values()) {
            if (!strategies.containsKey(type)) {
                throw new IllegalStateException("No strategy for product type " + type);
            }
        }
    }

    public S get(ProductType type) {
        return strategies.get(type);
    }
}
