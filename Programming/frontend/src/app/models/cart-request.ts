/*
 * SOLID (Lab 12):
 *   - ISP: Conforms. ProductListScreen uses both of its fields.
 */
/*
 * Coupling:
 *   - None: No dependency. ProductCard emits it and ProductListScreen reads its two fields (data
 *     coupling).
 * Cohesion: Functional. Holds the product id and the quantity of one Add to Cart action.
 */
/** Event data emitted by ProductCard. */
export interface CartRequest {
  productId: number;
  quantity: number;
}
