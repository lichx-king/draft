package backend.services.productdetail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import backend.dto.DetailSectionDTO;
import backend.dto.ProductDetailDTO;
import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CD;
import backend.entities.product.CoverType;
import backend.entities.product.DVD;
import backend.entities.product.DiscType;
import backend.entities.product.Newspaper;
import backend.entities.product.Product;
import backend.entities.product.Section;
import backend.entities.product.Track;

/**
 * Unit under test: ProductDetailAssembler.forCustomer() and forManager(), used by UC04 View Product
 * Details. Strategy pattern: every product type gets its own section, the rest is shared.
 *
 * Testing strategy: black box, from the SRS (UC04 Table 14).
 *
 * Equivalence partitioning
 *   type of the product: Book, Newspaper, CD, DVD
 *   optional field: with a value (shown), without a value (left out)
 *   line of the description: "Label: value" (own row), other text (Description row)
 *   actor: Customer (no stock information), Product Manager
 *
 * No mock is needed: the unit only reads the product.
 */
class ProductDetailAssemblerTest {

    private final ProductDetailAssembler assembler = new ProductDetailAssembler(
            List.of(new BookSection(), new NewspaperSection(), new CDSection(), new DVDSection()));

    private static <P extends Product> P common(P product) {
        product.setId(9);
        product.setTitle("A title");
        product.setCategory("A category");
        product.setDescription("Condition: New\nSigned copy.\nPrimary color: Blue");
        product.setBarcode("978");
        product.setHeight(24);
        product.setWidth(19);
        product.setLength(4);
        product.setWeight(1.4);
        product.setOriginalValue(250_000);
        product.setCurrentPrice(229_000);
        product.setQtyStock(20);
        return product;
    }

    private static List<String> rows(DetailSectionDTO section) {
        return section.rows().stream().map(r -> r.getLabel() + "=" + r.getValue()).toList();
    }

    private void assertTypeSection(Product product, String title, List<String> expectedRows) {
        DetailSectionDTO section = assembler.forCustomer(common(product)).sections().get(1);
        assertEquals(title, section.title());
        assertEquals(expectedRows, rows(section));
    }

    @Test
    @DisplayName("UT133 general section splits the labelled lines of the description")
    void ut133_generalSection() {
        DetailSectionDTO general = assembler.forCustomer(common(new DVD())).sections().get(0);

        assertEquals("General information", general.title());
        assertEquals(List.of("Category=A category", "Condition=New", "Primary color=Blue", "Description=Signed copy.",
                "Dimensions (H × W × L)=24 × 19 × 4 cm", "Weight=1.4 kg", "Barcode=978"), rows(general));
    }

    @Test
    @DisplayName("UT134 book section, without the optional fields that are empty")
    void ut134_book() {
        Book book = new Book();
        book.addAuthor(new BookAuthor("Ramez Elmasri"));
        book.addAuthor(new BookAuthor("Shamkant B. Navathe"));
        book.setCoverType(CoverType.HARDCOVER);
        book.setPublisher("Pearson");
        book.setPublicationDate(LocalDate.of(2015, 6, 15));

        assertTypeSection(book, "Book details", List.of("Author(s)=Ramez Elmasri, Shamkant B. Navathe",
                "Cover type=Hardcover", "Publisher=Pearson", "Publication date=15/06/2015"));
    }

    @Test
    @DisplayName("UT135 newspaper section")
    void ut135_newspaper() {
        Newspaper newspaper = new Newspaper();
        newspaper.setEditorInChief("An");
        newspaper.setIssueNumber(1220);
        newspaper.addSection(new Section("Business"));
        newspaper.addSection(new Section("Economy"));

        assertTypeSection(newspaper, "Newspaper details",
                List.of("Editor-in-chief=An", "Issue number=1,220", "Sections=Business, Economy"));
    }

    @Test
    @DisplayName("UT136 CD section with one row per track")
    void ut136_cd() {
        CD cd = new CD();
        cd.setArtists("Band, Singer");
        cd.addTrack(new Track("Sunrise", 225));
        cd.addTrack(new Track("Rain", 65));

        assertTypeSection(cd, "CD details",
                List.of("Artist(s)=Band, Singer", "Track 1=Sunrise – 03:45", "Track 2=Rain – 01:05"));
    }

    @Test
    @DisplayName("UT137 DVD section")
    void ut137_dvd() {
        DVD dvd = new DVD();
        dvd.setDiscType(DiscType.HD_DVD);
        dvd.setRuntime(118);
        dvd.setSubtitles("English, French");

        assertTypeSection(dvd, "DVD details",
                List.of("Disc type=HD-DVD", "Runtime=118 minutes", "Subtitles=English, French"));
    }

    @Test
    @DisplayName("UT138 only the manager receives the original value, the stock and the status")
    void ut138_stockInfoIsForTheManager() {
        Product product = common(new CD());

        assertNull(assembler.forCustomer(product).stockInfo());
        ProductDetailDTO detail = assembler.forManager(product);
        assertEquals(250_000, detail.stockInfo().getOriginalValue());
        assertEquals(20, detail.stockInfo().getQtyStock());
    }

    @Test
    @DisplayName("UT139 the customer JSON holds only the header and the sections")
    void ut139_customerJson() {
        JsonNode json = new ObjectMapper().valueToTree(assembler.forCustomer(common(new CD())));

        Set<String> fields = new TreeSet<>();
        json.fieldNames().forEachRemaining(fields::add);
        assertEquals(new TreeSet<>(Set.of("id", "title", "type", "category", "currentPrice", "sections")), fields);
    }
}
