package backend.services.productdetail;

import org.springframework.stereotype.Component;

import backend.dto.DetailSectionDTO;
import backend.entities.product.Newspaper;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Section;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeSection for NEWSPAPER.
 *   - Purpose: Lists the rows of "Newspaper details" in one class; DetailSectionBuilder formats them.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only chooses the rows of one product type.
 *   - LSP: Conforms. It can replace any other IProductTypeSection for its own type.
 */
/*
 * Coupling:
 *   - Newspaper, Section: Stamp coupling. Reads every newspaper field and the section titles.
 *   - DetailSectionBuilder: Data coupling. Passes labels and simple values.
 * Cohesion: Functional. Describes one product type on the detail screen.
 */
/** "Newspaper details" section. */
@Component
class NewspaperSection implements IProductTypeSection {

    @Override
    public ProductType supportedType() {
        return ProductType.NEWSPAPER;
    }

    @Override
    public DetailSectionDTO build(Product product) {
        Newspaper newspaper = (Newspaper) product;
        return new DetailSectionBuilder("Newspaper details")
                .text("Editor-in-chief", newspaper.getEditorInChief())
                .text("Publisher", newspaper.getPublisher())
                .date("Publication date", newspaper.getPublicationDate())
                .number("Issue number", newspaper.getIssueNumber())
                .text("Publication frequency", newspaper.getPublicationFrequency())
                .text("ISSN", newspaper.getIssn())
                .text("Language", newspaper.getLanguage())
                .list("Sections", newspaper.getSections().stream().map(Section::getTitle).toList())
                .build();
    }
}
