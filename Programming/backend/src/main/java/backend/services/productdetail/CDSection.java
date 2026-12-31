package backend.services.productdetail;

import org.springframework.stereotype.Component;

import backend.dto.DetailSectionDTO;
import backend.entities.product.CD;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Track;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeSection for CD.
 *   - Purpose: Lists the rows of "CD details" in one class; DetailSectionBuilder formats them.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only chooses the rows of one product type.
 *   - LSP: Conforms. It can replace any other IProductTypeSection for its own type.
 */
/*
 * Coupling:
 *   - CD, Track: Stamp coupling. Reads every CD field and the title and length of each track.
 *   - DetailSectionBuilder: Data coupling. Passes labels and simple values.
 * Cohesion: Functional. Describes one product type on the detail screen.
 */
/** "CD details" section. */
@Component
class CDSection implements IProductTypeSection {

    @Override
    public ProductType supportedType() {
        return ProductType.CD;
    }

    @Override
    public DetailSectionDTO build(Product product) {
        CD cd = (CD) product;
        DetailSectionBuilder section = new DetailSectionBuilder("CD details")
                .list("Artist(s)", cd.getArtistList())
                .text("Record label", cd.getRecordLabel())
                .text("Genre", cd.getGenre());
        int number = 1;
        for (Track track : cd.getTracks()) {
            section.text("Track " + number++, track.getTitle() + " – " + track.getFormattedLength());
        }
        return section.date("Release date", cd.getReleaseDate()).build();
    }
}
