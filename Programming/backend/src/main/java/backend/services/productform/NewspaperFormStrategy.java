package backend.services.productform;

import static backend.services.productform.ProductFormFieldValidator.blankToNull;
import static backend.services.productform.ProductFormFieldValidator.formatDate;
import static backend.services.productform.ProductFormFieldValidator.optionalPositive;
import static backend.services.productform.ProductFormFieldValidator.required;
import static backend.services.productform.ProductFormFieldValidator.requiredDate;
import static backend.services.productform.ProductFormFieldValidator.splitList;

import org.springframework.stereotype.Component;

import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.Newspaper;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Section;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy for ProductType.NEWSPAPER.
 *   - Purpose: Isolates Newspaper form validation, entity population and ProductFormDTOBuilder
 *     mapping so ProductFormMapper does not reference Newspaper directly.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Handles only Newspaper-specific form mapping rules.
 *   - OCP: Conforms. Registered automatically by Spring into ProductTypeRegistry.
 */
/*
 * Coupling:
 *   - Newspaper, Section: Data/Stamp coupling; populates sections through Newspaper.addSection()
 *     instead of mutating the internal list directly.
 * Cohesion: Functional. Bidirectional form mapping for Newspaper entities.
 */
@Component
public class NewspaperFormStrategy implements IProductTypeFormStrategy {

    @Override
    public ProductType supportedType() {
        return ProductType.NEWSPAPER;
    }

    @Override
    public void populateEntity(ProductFormDTO form, Product product) {
        Newspaper newspaper = (Newspaper) product;
        newspaper.setEditorInChief(required(form.editorInChief(), "Editor-in-chief"));
        newspaper.setPublisher(required(form.publisher(), "Publisher"));
        newspaper.setPublicationDate(requiredDate(form.publicationDate(), "Publication date"));
        newspaper.setIssueNumber(optionalPositive(form.issueNumber(), "Issue number"));
        newspaper.setPublicationFrequency(blankToNull(form.publicationFrequency()));
        newspaper.setIssn(blankToNull(form.issn()));
        newspaper.setLanguage(blankToNull(form.language()));
        splitList(form.sections(), "\n").forEach(title -> newspaper.addSection(new Section(title)));
    }

    @Override
    public void fillForm(Product product, ProductFormDTOBuilder builder) {
        Newspaper newspaper = (Newspaper) product;
        builder.editorInChief(newspaper.getEditorInChief())
                .publisher(newspaper.getPublisher())
                .publicationDate(formatDate(newspaper.getPublicationDate()))
                .issueNumber(newspaper.getIssueNumber())
                .publicationFrequency(newspaper.getPublicationFrequency())
                .issn(newspaper.getIssn())
                .language(newspaper.getLanguage())
                .sections(String.join("\n", newspaper.getSections().stream().map(Section::getTitle).toList()));
    }
}
