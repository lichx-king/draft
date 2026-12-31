package backend.services.productform;

import static backend.services.productform.ProductFormFieldValidator.formatDate;
import static backend.services.productform.ProductFormFieldValidator.optionalDate;
import static backend.services.productform.ProductFormFieldValidator.required;
import static backend.services.productform.ProductFormFieldValidator.splitList;

import java.util.List;

import org.springframework.stereotype.Component;

import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.CD;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Track;
import backend.exceptions.InvalidProductDataException;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy for ProductType.CD.
 *   - Purpose: Isolates CD form validation, tracklist parsing ("Title | m:ss"), entity population
 *     and ProductFormDTOBuilder mapping so ProductFormMapper does not reference CD directly.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Handles only CD-specific form mapping and track-line parsing rules.
 *   - OCP: Conforms. Registered automatically by Spring into ProductTypeRegistry.
 */
/*
 * Coupling:
 *   - CD, Track: Data/Stamp coupling; registers tracks through CD.addTrack() instead of mutating
 *     the internal list directly.
 * Cohesion: Functional. Bidirectional form mapping for CD entities.
 */
@Component
public class CDFormStrategy implements IProductTypeFormStrategy {

    @Override
    public ProductType supportedType() {
        return ProductType.CD;
    }

    @Override
    public void populateEntity(ProductFormDTO form, Product product) {
        CD cd = (CD) product;
        cd.setArtists(required(form.artists(), "Artists"));
        cd.setRecordLabel(required(form.recordLabel(), "Record label"));
        cd.setGenre(required(form.genre(), "Genre"));
        cd.setReleaseDate(optionalDate(form.releaseDate(), "Release date"));
        List<String> lines = splitList(form.tracks(), "\n");
        if (lines.isEmpty()) {
            throw new InvalidProductDataException("Enter at least one track.");
        }
        for (int i = 0; i < lines.size(); i++) {
            cd.addTrack(parseTrack(i + 1, lines.get(i)));
        }
    }

    @Override
    public void fillForm(Product product, ProductFormDTOBuilder builder) {
        CD cd = (CD) product;
        builder.artists(cd.getArtists())
                .recordLabel(cd.getRecordLabel())
                .genre(cd.getGenre())
                .releaseDate(formatDate(cd.getReleaseDate()))
                .tracks(String.join("\n", cd.getTracks().stream()
                        .map(t -> t.getTitle() + " | " + t.getLengthSeconds() / 60 + ":"
                                + String.format("%02d", t.getLengthSeconds() % 60))
                        .toList()));
    }

    private static Track parseTrack(int trackNo, String line) {
        String[] parts = line.split("\\|");
        String[] time = parts.length == 2 ? parts[1].trim().split(":") : new String[0];
        try {
            if (parts[0].isBlank() || time.length != 2) {
                throw new NumberFormatException();
            }
            int seconds = Integer.parseInt(time[0].trim()) * 60 + Integer.parseInt(time[1].trim());
            if (seconds <= 0) {
                throw new NumberFormatException();
            }
            return new Track(parts[0].trim(), seconds);
        } catch (NumberFormatException e) {
            throw new InvalidProductDataException(
                    "Track " + trackNo + " must look like \"Title | 3:45\".");
        }
    }
}
