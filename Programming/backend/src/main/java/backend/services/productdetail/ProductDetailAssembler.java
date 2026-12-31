package backend.services.productdetail;

import java.util.List;

import org.springframework.stereotype.Service;

import backend.dto.DetailSectionDTO;
import backend.dto.ProductDetailDTO;
import backend.dto.ProductStockInfoDTO;
import backend.entities.product.Product;
import backend.utils.ProductTypeRegistry;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Context. Builds the header and the general section of every product and delegates the
 *     type-specific section to the IProductTypeSection of the product type.
 *   - Purpose: Takes the mapping out of ProductDetailDTO; Book, Newspaper, CD and DVD are not named
 *     here, so a new product type does not change this class.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only turns a product into its detail answer.
 *   - OCP: Conforms. A new product type adds a strategy.
 *   - DIP: Conforms. ViewProductController receives this service by injection instead of calling a
 *     static method of the DTO.
 */
/*
 * Coupling:
 *   - Product: Stamp coupling. Reads the common fields.
 *   - IProductTypeSection, ProductTypeRegistry: Stamp coupling. Passes the whole product to the
 *     strategy of its type.
 *   - DetailSectionBuilder: Data coupling. Passes labels and simple values.
 *   - ProductDetailDTO, ProductStockInfoDTO: Data coupling. Their constructors take simple values and
 *     the finished sections.
 * Cohesion: Functional. Builds the answer of UC04.
 */
/** Builds the product detail shown to the Customer and to the Product Manager (UC04). */
@Service
public class ProductDetailAssembler {

    /** A longer text before ':' is a sentence, not a label. */
    private static final int MAX_LABEL_LENGTH = 30;

    /** Strategy pattern: one IProductTypeSection per product type, collected by Spring. */
    private final ProductTypeRegistry<IProductTypeSection> typeSections;

    public ProductDetailAssembler(List<IProductTypeSection> typeSections) {
        this.typeSections = new ProductTypeRegistry<>(typeSections, IProductTypeSection::supportedType);
    }

    /** Without the original value, the stock and the status. */
    public ProductDetailDTO forCustomer(Product product) {
        return assemble(product, null);
    }

    public ProductDetailDTO forManager(Product product) {
        return assemble(product, new ProductStockInfoDTO(product.getOriginalValue(), product.getQtyStock(),
                product.isActive()));
    }

    private ProductDetailDTO assemble(Product product, ProductStockInfoDTO stockInfo) {
        return new ProductDetailDTO(product.getId(), product.getTitle(), product.getType().name(),
                product.getCategory(), product.getCurrentPrice(), product.getImageUrl(), stockInfo,
                List.of(buildGeneralSection(product), typeSections.get(product.getType()).build(product)));
    }

    /**
     * "General information": category, description, dimensions, weight, barcode. Lines of the
     * description written as "Label: value" (Condition, Primary color, Return condition, ...)
     * become their own rows; other text is shown as one Description row.
     */
    private static DetailSectionDTO buildGeneralSection(Product product) {
        DetailSectionBuilder section = new DetailSectionBuilder("General information")
                .text("Category", product.getCategory());
        StringBuilder freeText = new StringBuilder();
        String description = product.getDescription() == null ? "" : product.getDescription();
        for (String line : description.split("\\R")) {
            int colon = line.indexOf(':');
            if (colon > 0 && colon < MAX_LABEL_LENGTH) {
                section.text(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
            } else if (!line.isBlank()) {
                freeText.append(freeText.length() > 0 ? " " : "").append(line.trim());
            }
        }
        return section
                .text("Description", freeText.toString())
                .measure("Dimensions (H × W × L)", "cm", product.getHeight(), product.getWidth(), product.getLength())
                .measure("Weight", "kg", product.getWeight())
                .text("Barcode", product.getBarcode())
                .build();
    }
}
