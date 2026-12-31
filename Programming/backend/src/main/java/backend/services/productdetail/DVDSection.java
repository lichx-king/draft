package backend.services.productdetail;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import backend.dto.DetailSectionDTO;
import backend.entities.product.DVD;
import backend.entities.product.DiscType;
import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeSection for DVD.
 *   - Purpose: Lists the rows of "DVD details" in one class; DetailSectionBuilder formats them.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only chooses the rows of one product type.
 *   - LSP: Conforms. It can replace any other IProductTypeSection for its own type.
 */
/*
 * Coupling:
 *   - DVD, DiscType: Stamp coupling. Reads every DVD field.
 *   - DetailSectionBuilder: Data coupling. Passes labels and simple values.
 * Cohesion: Functional. Describes one product type on the detail screen.
 */
/** "DVD details" section. */
@Component
class DVDSection implements IProductTypeSection {

    @Override
    public ProductType supportedType() {
        return ProductType.DVD;
    }

    @Override
    public DetailSectionDTO build(Product product) {
        DVD dvd = (DVD) product;
        return new DetailSectionBuilder("DVD details")
                .text("Disc type", dvd.getDiscType() == DiscType.HD_DVD ? "HD-DVD" : "Blu-ray")
                .text("Director", dvd.getDirector())
                .text("Runtime", dvd.getRuntime() + " minutes")
                .text("Studio", dvd.getStudio())
                .text("Language", dvd.getLanguage())
                .list("Subtitles", subtitleList(dvd.getSubtitles()))
                .date("Release date", dvd.getReleaseDate())
                .text("Genre", dvd.getGenre())
                .build();
    }

    /** Subtitles are stored as comma separated text. */
    private static List<String> subtitleList(String subtitles) {
        return subtitles == null ? List.of()
                : Arrays.stream(subtitles.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
