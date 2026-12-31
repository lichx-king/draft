package backend.services.productform;

import static backend.services.productform.ProductFormFieldValidator.blankToNull;
import static backend.services.productform.ProductFormFieldValidator.formatDate;
import static backend.services.productform.ProductFormFieldValidator.optionalDate;
import static backend.services.productform.ProductFormFieldValidator.optionalPositive;
import static backend.services.productform.ProductFormFieldValidator.parseEnum;
import static backend.services.productform.ProductFormFieldValidator.required;

import org.springframework.stereotype.Component;

import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.DVD;
import backend.entities.product.DiscType;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.exceptions.InvalidProductDataException;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy for ProductType.DVD.
 *   - Purpose: Isolates DVD form validation, entity population and ProductFormDTOBuilder mapping
 *     so ProductFormMapper does not reference DVD directly.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Handles only DVD-specific form mapping rules.
 *   - OCP: Conforms. Registered automatically by Spring into ProductTypeRegistry.
 */
/*
 * Coupling:
 *   - DVD, DiscType: Data/Stamp coupling.
 * Cohesion: Functional. Bidirectional form mapping for DVD entities.
 */
@Component
public class DVDFormStrategy implements IProductTypeFormStrategy {

    @Override
    public ProductType supportedType() {
        return ProductType.DVD;
    }

    @Override
    public void populateEntity(ProductFormDTO form, Product product) {
        DVD dvd = (DVD) product;
        dvd.setDiscType(parseEnum(DiscType.class, form.discType(), "Disc type"));
        dvd.setDirector(required(form.director(), "Director"));
        Integer minutes = optionalPositive(form.runtime(), "Runtime");
        if (minutes == null) {
            throw new InvalidProductDataException("Runtime is required.");
        }
        dvd.setRuntime(minutes);
        dvd.setStudio(required(form.studio(), "Studio"));
        dvd.setLanguage(required(form.language(), "Language"));
        dvd.setSubtitles(required(form.subtitles(), "Subtitles"));
        dvd.setGenre(blankToNull(form.genre()));
        dvd.setReleaseDate(optionalDate(form.releaseDate(), "Release date"));
    }

    @Override
    public void fillForm(Product product, ProductFormDTOBuilder builder) {
        DVD dvd = (DVD) product;
        builder.discType(dvd.getDiscType() == null ? null : dvd.getDiscType().name())
                .director(dvd.getDirector())
                .runtime(dvd.getRuntime())
                .studio(dvd.getStudio())
                .language(dvd.getLanguage())
                .subtitles(dvd.getSubtitles())
                .genre(dvd.getGenre())
                .releaseDate(formatDate(dvd.getReleaseDate()));
    }
}
