package backend.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.entities.product.Book;
import backend.entities.product.CD;
import backend.entities.product.CoverType;
import backend.entities.product.DVD;
import backend.entities.product.DiscType;
import backend.entities.product.Newspaper;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.services.productform.BookFormStrategy;
import backend.services.productform.CDFormStrategy;
import backend.services.productform.DVDFormStrategy;
import backend.services.productform.NewspaperFormStrategy;
import backend.services.productform.ProductFormMapper;

/** Regression tests UT040-UT053 and UT140-UT142 verifying ProductFormMapper preserves all ProductFormDTO rules. */
class ProductFormDTOTest {

    private final ProductFormMapper mapper = new ProductFormMapper(List.of(
            new BookFormStrategy(),
            new NewspaperFormStrategy(),
            new CDFormStrategy(),
            new DVDFormStrategy()));

    private static ProductFormDTOBuilder validForm() {
        return ProductFormDTO.builder()
                .type("BOOK")
                .title("Clean Code")
                .category("Software Engineering")
                .description("A Handbook of Agile Software Craftsmanship")
                .imageUrl("https://example.com/book.png")
                .barcode("9780132350884")
                .height(23.5)
                .width(17.8)
                .length(2.5)
                .weight(0.75)
                .originalValue(100000)
                .currentPrice(80000)
                .qtyStock(10)
                // Book & shared
                .authors("Robert C. Martin, Dean Wampler")
                .coverType("PAPERBACK")
                .publisher("Prentice Hall")
                .publicationDate("2008-08-01")
                .numberOfPages(464)
                .language("English")
                .genre("Programming")
                // Newspaper
                .editorInChief("Nguyen Van A")
                .issueNumber(120)
                .publicationFrequency("Daily")
                .issn("1234-5678")
                .sections("Technology\nWorld News")
                // CD & shared
                .artists("Son Tung M-TP")
                .recordLabel("M-TP Entertainment")
                .tracks("Lac Troi | 3:52\nChay Ngay Di | 4:08")
                .releaseDate("2018-05-12")
                // DVD
                .discType("BLURAY")
                .director("Christopher Nolan")
                .runtime(148)
                .studio("Warner Bros")
                .subtitles("Vietnamese, English");
    }

    @Test
    @DisplayName("UT040 toEntity with valid Book data returns Book entity")
    void ut040_validBook() {
        Product result = mapper.toEntity(validForm().build());

        Book book = assertInstanceOf(Book.class, result);
        assertEquals("Clean Code", book.getTitle());
        assertEquals(2, book.getAuthors().size());
        assertEquals("Robert C. Martin", book.getAuthors().get(0).getName());
        assertEquals("Dean Wampler", book.getAuthors().get(1).getName());
        assertEquals(CoverType.PAPERBACK, book.getCoverType());
        assertEquals(LocalDate.of(2008, 8, 1), book.getPublicationDate());
        assertEquals(464, book.getNumberOfPages());
    }

    @Test
    @DisplayName("UT041 toEntity with valid Newspaper data returns Newspaper entity")
    void ut041_validNewspaper() {
        Product result = mapper.toEntity(validForm().type("NEWSPAPER").imageUrl("   ").build());

        Newspaper newspaper = assertInstanceOf(Newspaper.class, result);
        assertNull(newspaper.getImageUrl());
        assertEquals("Nguyen Van A", newspaper.getEditorInChief());
        assertEquals(120, newspaper.getIssueNumber());
        assertEquals(2, newspaper.getSections().size());
        assertEquals("Technology", newspaper.getSections().get(0).getTitle());
        assertEquals("World News", newspaper.getSections().get(1).getTitle());
    }

    @Test
    @DisplayName("UT042 toEntity with valid CD data returns CD entity")
    void ut042_validCD() {
        Product result = mapper.toEntity(validForm().type("CD").build());

        CD cd = assertInstanceOf(CD.class, result);
        assertEquals("Son Tung M-TP", cd.getArtists());
        assertEquals(2, cd.getTracks().size());
        assertEquals(1, cd.getTracks().get(0).getTrackNo());
        assertEquals("Lac Troi", cd.getTracks().get(0).getTitle());
        assertEquals(232, cd.getTracks().get(0).getLengthSeconds());
        assertEquals(2, cd.getTracks().get(1).getTrackNo());
        assertEquals(248, cd.getTracks().get(1).getLengthSeconds());
    }

    @Test
    @DisplayName("UT043 toEntity with valid DVD data returns DVD entity")
    void ut043_validDVD() {
        Product result = mapper.toEntity(validForm().type("DVD").build());

        DVD dvd = assertInstanceOf(DVD.class, result);
        assertEquals(DiscType.BLURAY, dvd.getDiscType());
        assertEquals("Christopher Nolan", dvd.getDirector());
        assertEquals(148, dvd.getRuntime());
        assertEquals("Warner Bros", dvd.getStudio());
        assertEquals("Vietnamese, English", dvd.getSubtitles());
    }

    @Test
    @DisplayName("UT044 toEntity with currentPrice at exact 60% and 120% boundaries succeeds")
    void ut044_priceAtBoundaries() {
        Product minProduct = mapper.toEntity(validForm()
                .originalValue(100000).currentPrice(60000).qtyStock(0).build());
        assertEquals(60000, minProduct.getCurrentPrice());
        assertEquals(0, minProduct.getQtyStock());

        Product maxProduct = mapper.toEntity(validForm()
                .originalValue(100000).currentPrice(120000).build());
        assertEquals(120000, maxProduct.getCurrentPrice());
    }

    @Test
    @DisplayName("UT045 toEntity with currentPrice below 60% throws InvalidProductDataException")
    void ut045_priceBelowMinBoundary() {
        ProductFormDTO dto = validForm().originalValue(100000).currentPrice(59999).build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Current price must be between 60% and 120% of the original value.", ex.getMessage());
    }

    @Test
    @DisplayName("UT046 toEntity with currentPrice above 120% throws InvalidProductDataException")
    void ut046_priceAboveMaxBoundary() {
        ProductFormDTO dto = validForm().originalValue(100000).currentPrice(120001).build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Current price must be between 60% and 120% of the original value.", ex.getMessage());
    }

    @Test
    @DisplayName("UT047 toEntity with invalid product type throws InvalidProductDataException")
    void ut047_invalidProductType() {
        ProductFormDTO dto = validForm().type("MAGAZINE").build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Product type is not valid.", ex.getMessage());
    }

    @Test
    @DisplayName("UT048 toEntity with blank title throws InvalidProductDataException")
    void ut048_blankTitle() {
        ProductFormDTO dto = validForm().title("   ").build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Title is required.", ex.getMessage());
    }

    @Test
    @DisplayName("UT049 toEntity with zero height throws InvalidProductDataException")
    void ut049_zeroHeight() {
        ProductFormDTO dto = validForm().height(0.0).build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Height must be greater than 0.", ex.getMessage());
    }

    @Test
    @DisplayName("UT050 toEntity with negative qtyStock throws InvalidProductDataException")
    void ut050_negativeStock() {
        ProductFormDTO dto = validForm().qtyStock(-1).build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Quantity in stock must be 0 or more.", ex.getMessage());
    }

    @Test
    @DisplayName("UT051 toEntity for Book with empty authors throws InvalidProductDataException")
    void ut051_bookEmptyAuthors() {
        ProductFormDTO dto = validForm().type("BOOK").authors(" ,  ").build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Enter at least one author.", ex.getMessage());
    }

    @Test
    @DisplayName("UT052 toEntity for Book with invalid date format throws InvalidProductDataException")
    void ut052_bookInvalidDate() {
        ProductFormDTO dto = validForm().type("BOOK").publicationDate("01/08/2008").build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Publication date must be a valid date (yyyy-MM-dd).", ex.getMessage());
    }

    @Test
    @DisplayName("UT053 toEntity for CD with malformed track format throws InvalidProductDataException")
    void ut053_cdMalformedTrack() {
        ProductFormDTO dto = validForm().type("CD").tracks("Lac Troi - 3:52").build();

        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Track 1 must look like \"Title | 3:45\".", ex.getMessage());
    }

    @Test
    @DisplayName("UT140 toEntity with a title of 255 characters succeeds")
    void ut140_longestTitle() {
        Product product = mapper.toEntity(validForm().title("a".repeat(255)).build());
        assertEquals(255, product.getTitle().length());
    }

    @Test
    @DisplayName("UT141 toEntity with a title of 256 characters throws InvalidProductDataException")
    void ut141_titleTooLong() {
        ProductFormDTO dto = validForm().title("a".repeat(256)).build();
        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Title must be at most 255 characters.", ex.getMessage());
    }

    @Test
    @DisplayName("UT142 toEntity with a letter in the barcode throws InvalidProductDataException")
    void ut142_barcodeWithLetter() {
        ProductFormDTO dto = validForm().barcode("97801323508X4").build();
        InvalidProductDataException ex = assertThrows(
                InvalidProductDataException.class, () -> mapper.toEntity(dto));
        assertEquals("Barcode must contain digits only.", ex.getMessage());
    }
}
