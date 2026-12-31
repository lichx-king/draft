package backend.services.productform;

import static backend.services.productform.ProductFormFieldValidator.atMost;
import static backend.services.productform.ProductFormFieldValidator.blankToNull;
import static backend.services.productform.ProductFormFieldValidator.digitsOnly;
import static backend.services.productform.ProductFormFieldValidator.parseEnum;
import static backend.services.productform.ProductFormFieldValidator.positive;
import static backend.services.productform.ProductFormFieldValidator.required;

import java.util.List;

import org.springframework.stereotype.Service;

import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.Product;
import backend.entities.product.ProductFactory;
import backend.entities.product.ProductType;
import backend.exceptions.InvalidProductDataException;
import backend.utils.ProductTypeRegistry;

/*
 * Design Pattern (Strategy - GoF Behavioral; Builder client - GoF Creational):
 *   - Role: Context of the IProductTypeFormStrategy family, and client of ProductFormDTOBuilder.
 *   - Purpose: Handles the common fields shared by every product, creates the entity through
 *     ProductFactory and delegates subtype validation and form assembly to the registered
 *     IProductTypeFormStrategy. Book, Newspaper, CD and DVD are never named here, and
 *     ProductTypeRegistry verifies at startup that every ProductType has exactly one strategy.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Responsible solely for validating and mapping between ProductFormDTO and
 *     Product; ProductFormDTO remains a plain data record.
 *   - OCP: Conforms. Adding a new product type requires adding one IProductTypeFormStrategy bean
 *     and never modifying this class.
 *   - DIP: Conforms. Depends on the IProductTypeFormStrategy abstraction instead of concrete
 *     Product subclasses.
 */
/*
 * Coupling:
 *   - IProductTypeFormStrategy, ProductTypeRegistry: Stamp/Data coupling via ProductType lookup.
 *   - ProductFactory: Data coupling. Passes only ProductType.
 *   - Product, ProductFormDTO, ProductFormDTOBuilder: Stamp coupling on shared product fields.
 * Cohesion: Functional. Coordinates bidirectional conversion between ProductFormDTO and Product.
 */
/** Validates and converts between {@link ProductFormDTO} and {@link Product} entities. */
@Service
public class ProductFormMapper {

    private static final int MAX_TITLE_LENGTH = 255;

    /** Strategy pattern: one IProductTypeFormStrategy per ProductType, collected by Spring. */
    private final ProductTypeRegistry<IProductTypeFormStrategy> strategies;

    public ProductFormMapper(List<IProductTypeFormStrategy> strategies) {
        this.strategies = new ProductTypeRegistry<>(strategies, IProductTypeFormStrategy::supportedType);
    }

    /** Validates the incoming form DTO and builds the corresponding concrete Product entity. */
    public Product toEntity(ProductFormDTO form) {
        if (form == null) {
            throw new InvalidProductDataException("Product data is required.");
        }
        ProductType productType = parseEnum(ProductType.class, form.type(), "Product type");
        Product product = ProductFactory.create(productType);
        populateCommonFields(form, product);
        strategies.get(productType).populateEntity(form, product);
        return product;
    }

    /** Converts an existing Product entity into an immutable ProductFormDTO for the edit screen. */
    public ProductFormDTO fromEntity(Product product) {
        ProductFormDTOBuilder builder = ProductFormDTO.builder()
                .type(product.getType().name())
                .title(product.getTitle())
                .category(product.getCategory())
                .description(product.getDescription())
                .imageUrl(product.getImageUrl())
                .barcode(product.getBarcode())
                .height(product.getHeight())
                .width(product.getWidth())
                .length(product.getLength())
                .weight(product.getWeight())
                .originalValue(product.getOriginalValue())
                .currentPrice(product.getCurrentPrice())
                .qtyStock(product.getQtyStock());
        strategies.get(product.getType()).fillForm(product, builder);
        return builder.build();
    }

    private static void populateCommonFields(ProductFormDTO form, Product product) {
        product.setTitle(atMost(required(form.title(), "Title"), MAX_TITLE_LENGTH, "Title"));
        product.setCategory(required(form.category(), "Category"));
        product.setDescription(required(form.description(), "Description"));
        product.setImageUrl(blankToNull(form.imageUrl()));
        product.setBarcode(digitsOnly(required(form.barcode(), "Barcode"), "Barcode"));
        product.setHeight(positive(form.height(), "Height"));
        product.setWidth(positive(form.width(), "Width"));
        product.setLength(positive(form.length(), "Length"));
        product.setWeight(positive(form.weight(), "Weight"));
        int original = (int) positive(
                form.originalValue() == null ? null : form.originalValue().doubleValue(),
                "Original value");
        if (form.currentPrice() == null) {
            throw new InvalidProductDataException("Current price is required.");
        }
        if (!Product.isPriceInRange(original, form.currentPrice())) {
            throw new InvalidProductDataException("Current price must be between 60% and 120% of the original value.");
        }
        product.setOriginalValue(original);
        product.setCurrentPrice(form.currentPrice());
        if (form.qtyStock() == null || form.qtyStock() < 0) {
            throw new InvalidProductDataException("Quantity in stock must be 0 or more.");
        }
        product.setQtyStock(form.qtyStock());
    }
}
