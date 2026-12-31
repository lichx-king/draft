package backend.services.productform;

import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Strategy interface. Encapsulates type-specific form validation/population and
 *     entity-to-form mapping for one ProductType. ProductFactory creates the entity.
 *   - Purpose: Eliminates the two 4-branch instanceof chains that previously lived inside
 *     ProductFormDTO.toEntity() and ProductFormDTO.fromEntity(). Adding a new product type only
 *     requires adding a new @Component implementation of this interface.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Each implementation handles only the form rules of one product type.
 *   - OCP: Conforms. ProductFormMapper is closed for modification when new product types are added.
 *   - DIP: Conforms. ProductFormMapper depends on this abstraction rather than concrete subclasses.
 */
/*
 * Coupling:
 *   - ProductType, Product, ProductFormDTO, ProductFormDTOBuilder: Data/Stamp coupling through
 *     the mapping contract.
 * Cohesion: Functional. One family of bidirectional form mapping operations for a ProductType.
 */
/** Per-product-type strategy used by {@link ProductFormMapper} for UC11-UC12 form conversion. */
public interface IProductTypeFormStrategy {

    /** The product type handled by this strategy (key in ProductTypeRegistry). */
    ProductType supportedType();

    /** Validates and populates type-specific fields from the form onto a product of {@link #supportedType()}. */
    void populateEntity(ProductFormDTO form, Product product);

    /** Extracts type-specific fields from an existing entity onto the fluent DTO builder. */
    void fillForm(Product product, ProductFormDTOBuilder builder);
}
