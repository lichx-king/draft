package backend.dto;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonInclude;

import backend.entities.product.Book;
import backend.entities.product.CD;
import backend.entities.product.DVD;
import backend.entities.product.Newspaper;
import backend.entities.product.Product;

/**
 * Detail of one product, already split into display sections, so that the screen needs no
 * type check. One subclass per product type.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class ProductDetailDTO {

    protected int id;
    protected String title;
    protected String type;
    protected String category;
    protected String description;
    protected String imageUrl;
    protected String barcode;
    protected double height;
    protected double width;
    protected double length;
    protected double weight;
    protected int currentPrice;
    protected ProductStockInfoDTO stockInfo;

    /** Creates the DTO subclass that matches the product type. The only place that switches on the type. */
    public static ProductDetailDTO fromEntity(Product product, boolean includeStockInfo) {
        ProductDetailDTO dto = switch (product.getType()) {
            case BOOK -> new BookDetailDTO((Book) product);
            case NEWSPAPER -> new NewspaperDetailDTO((Newspaper) product);
            case CD -> new CDDetailDTO((CD) product);
            case DVD -> new DVDDetailDTO((DVD) product);
        };
        if (includeStockInfo) {
            dto.stockInfo = new ProductStockInfoDTO(product.getOriginalValue(), product.getQtyStock(),
                    product.isActive());
        }
        return dto;
    }

    protected void copyCommonFields(Product product) {
        id = product.getId();
        title = product.getTitle();
        type = product.getType().name();
        category = product.getCategory();
        description = product.getDescription();
        imageUrl = product.getImageUrl();
        barcode = product.getBarcode();
        height = product.getHeight();
        width = product.getWidth();
        length = product.getLength();
        weight = product.getWeight();
        currentPrice = product.getCurrentPrice();
    }

    /** Sections in display order (JSON property 'sections'). */
    public List<DetailSectionDTO> getSections() {
        return List.of(buildGeneralSection(), buildTypeSpecificSection());
    }

    /**
     * "General information": category, description, dimensions, weight, barcode. Lines of the
     * description written as "Label: value" (Condition, Primary color, Return condition, ...)
     * become their own rows; other text is shown as one Description row.
     */
    protected DetailSectionDTO buildGeneralSection() {
        DetailSectionDTO section = new DetailSectionDTO("General information").addRow("Category", category);
        if (description != null) {
            StringBuilder freeText = new StringBuilder();
            for (String line : description.split("\\R")) {
                int colon = line.indexOf(':');
                if (colon > 0 && colon < 30) {
                    section.addRow(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
                } else if (!line.isBlank()) {
                    freeText.append(freeText.length() > 0 ? " " : "").append(line.trim());
                }
            }
            section.addRow("Description", freeText.toString());
        }
        return section
                .addRow("Dimensions (H × W × L)",
                        number(height) + " × " + number(width) + " × " + number(length) + " cm")
                .addRow("Weight", number(weight) + " kg")
                .addRow("Barcode", barcode);
    }

    /** Builds the type-specific section. Implemented by each subclass. */
    protected abstract DetailSectionDTO buildTypeSpecificSection();

    private static String number(double value) {
        return new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getBarcode() { return barcode; }
    public double getHeight() { return height; }
    public double getWidth() { return width; }
    public double getLength() { return length; }
    public double getWeight() { return weight; }
    public int getCurrentPrice() { return currentPrice; }
    public ProductStockInfoDTO getStockInfo() { return stockInfo; }
}
