package backend.services.productform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import backend.dto.ProductFormDTO;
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
import backend.exceptions.InvalidProductDataException;

class ProductFormMapperTest {

    private final ProductFormMapper mapper = new ProductFormMapper(List.of(
            new BookFormStrategy(),
            new NewspaperFormStrategy(),
            new CDFormStrategy(),
            new DVDFormStrategy()));

    private static void fillCommon(Product p) {
        p.setTitle("Sample Title");
        p.setCategory("Media");
        p.setDescription("Condition: New");
        p.setImageUrl("https://example.com/img.png");
        p.setBarcode("8930000000017");
        p.setHeight(20.0);
        p.setWidth(14.0);
        p.setLength(2.0);
        p.setWeight(0.5);
        p.setOriginalValue(100000);
        p.setCurrentPrice(90000);
        p.setQtyStock(5);
    }

    @Test
    void fromEntity_bookPopulatesOnlyBookAndCommonFields() {
        Book book = new Book();
        fillCommon(book);
        book.addAuthor(new BookAuthor("Robert C. Martin"));
        book.addAuthor(new BookAuthor("Martin Fowler"));
        book.setCoverType(CoverType.HARDCOVER);
        book.setPublisher("Addison-Wesley");
        book.setPublicationDate(LocalDate.of(2019, 4, 15));
        book.setNumberOfPages(320);
        book.setLanguage("English");
        book.setGenre("Software");

        ProductFormDTO dto = mapper.fromEntity(book);

        assertEquals("BOOK", dto.type());
        assertEquals("Robert C. Martin, Martin Fowler", dto.authors());
        assertEquals("HARDCOVER", dto.coverType());
        assertEquals("2019-04-15", dto.publicationDate());
        assertEquals(320, dto.numberOfPages());
        assertNull(dto.stockChangeReason());
        assertNull(dto.editorInChief());
        assertNull(dto.artists());
        assertNull(dto.director());
    }

    @Test
    void fromEntity_newspaperFormatsSectionsAndDates() {
        Newspaper paper = new Newspaper();
        fillCommon(paper);
        paper.setEditorInChief("Tran Van B");
        paper.setPublisher("Tuoi Tre");
        paper.setPublicationDate(LocalDate.of(2026, 5, 1));
        paper.setIssueNumber(42);
        paper.setPublicationFrequency("Daily");
        paper.setIssn("1234-5678");
        paper.setLanguage("Vietnamese");
        paper.addSection(new Section("News"));
        paper.addSection(new Section("Tech"));

        ProductFormDTO dto = mapper.fromEntity(paper);

        assertEquals("NEWSPAPER", dto.type());
        assertEquals("Tran Van B", dto.editorInChief());
        assertEquals("News\nTech", dto.sections());
        assertEquals("2026-05-01", dto.publicationDate());
        assertNull(dto.authors());
    }

    @Test
    void fromEntity_cdFormatsTracksWithZeroPaddedSeconds() {
        CD cd = new CD();
        fillCommon(cd);
        cd.setArtists("Artist A");
        cd.setRecordLabel("Label X");
        cd.setGenre("Pop");
        cd.setReleaseDate(LocalDate.of(2022, 11, 20));
        cd.addTrack(new Track("Intro", 65));
        cd.addTrack(new Track("Finale", 240));

        ProductFormDTO dto = mapper.fromEntity(cd);

        assertEquals("CD", dto.type());
        assertEquals("Intro | 1:05\nFinale | 4:00", dto.tracks());
        assertEquals("2022-11-20", dto.releaseDate());
        assertNull(dto.discType());
    }

    @Test
    void fromEntity_dvdAndRoundTripBackToEntity() {
        DVD dvd = new DVD();
        fillCommon(dvd);
        dvd.setDiscType(DiscType.HD_DVD);
        dvd.setDirector("Denis Villeneuve");
        dvd.setRuntime(155);
        dvd.setStudio("Legendary");
        dvd.setLanguage("English");
        dvd.setSubtitles("Vietnamese");
        dvd.setGenre("Sci-Fi");
        dvd.setReleaseDate(LocalDate.of(2021, 10, 22));

        ProductFormDTO dto = mapper.fromEntity(dvd);
        DVD rebuilt = (DVD) mapper.toEntity(dto);

        assertEquals(DiscType.HD_DVD, rebuilt.getDiscType());
        assertEquals("Denis Villeneuve", rebuilt.getDirector());
        assertEquals(155, rebuilt.getRuntime());
        assertEquals("Legendary", rebuilt.getStudio());
        assertEquals(LocalDate.of(2021, 10, 22), rebuilt.getReleaseDate());
    }

    @Test
    void registryRejectsMissingStrategyAtStartup() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                new ProductFormMapper(List.of(
                        new BookFormStrategy(),
                        new NewspaperFormStrategy(),
                        new CDFormStrategy())));
        assertTrue(ex.getMessage().contains("DVD"));
    }

    @Test
    void registryRejectsDuplicateStrategyAtStartup() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                new ProductFormMapper(List.of(
                        new BookFormStrategy(),
                        new BookFormStrategy(),
                        new NewspaperFormStrategy(),
                        new CDFormStrategy(),
                        new DVDFormStrategy())));
        assertTrue(ex.getMessage().contains("Two strategies for BOOK"));
    }

    @Test
    void toEntity_rejectsNullFormAndDvdMissingRuntime() {
        assertThrows(InvalidProductDataException.class, () -> mapper.toEntity(null));

        ProductFormDTO noRuntime = ProductFormDTO.builder()
                .type("DVD").title("Film").category("Movie").description("Desc").barcode("8930000000024")
                .height(19.0).width(13.5).length(1.5).weight(0.2)
                .originalValue(100000).currentPrice(90000).qtyStock(1)
                .discType("BLURAY").director("Dir").studio("Studio")
                .language("EN").subtitles("VI")
                .build();
        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(noRuntime));
        assertEquals("Runtime is required.", ex.getMessage());
    }

    @Test
    void builderDefaultsUnsetFieldsToNull() {
        ProductFormDTO dto = ProductFormDTO.builder().type("BOOK").title("Minimal").build();

        assertEquals("BOOK", dto.type());
        assertEquals("Minimal", dto.title());
        assertNull(dto.authors());
        assertNull(dto.runtime());
        assertNull(dto.tracks());
    }
}
