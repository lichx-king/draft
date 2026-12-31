package backend.services.productdetail;

import backend.dto.DetailSectionDTO;
import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Strategy interface. One implementation per product type writes the type-specific section of
 *     the detail screen; ProductDetailAssembler is the context.
 *   - Purpose: Replaces the switch of ProductDetailDTO.fromEntity() and its four DTO subclasses. A new
 *     product type adds one class here and the detail answer does not change.
 */
/*
 * SOLID:
 *   - OCP: Conforms. New product types are added as new implementations.
 *   - DIP: Conforms. ProductDetailAssembler depends on this interface, not on the sections of each type.
 */
/*
 * Coupling:
 *   - Product: Stamp coupling. Receives the whole product; each strategy casts it to its own type.
 *   - DetailSectionDTO: Data coupling. Returns the finished section.
 *   - ProductType: Data coupling. Tells which type the strategy serves.
 * Cohesion: Functional. Describes one product type on the detail screen.
 */
/** Section of the product detail that only one product type has, e.g. "Book details". */
public interface IProductTypeSection {

    ProductType supportedType();

    DetailSectionDTO build(Product product);
}
