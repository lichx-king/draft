package backend.services.productdetail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.dto.DetailRowDTO;
import backend.dto.DetailSectionDTO;

class DetailSectionBuilderTest {

    private static List<String> rows(DetailSectionDTO section) {
        return section.rows().stream().map(r -> r.getLabel() + "=" + r.getValue()).toList();
    }

    @Test
    @DisplayName("Builder writes each kind of value in its own format, in the order of the calls")
    void formatsValues() {
        DetailSectionDTO section = new DetailSectionBuilder("Any")
                .text("Publisher", "Pearson")
                .number("Pages", 1272)
                .date("Date", LocalDate.of(2015, 6, 5))
                .list("Authors", List.of("A", "B"))
                .measure("Size", "cm", 24, 19.55, 1234)
                .build();

        assertEquals("Any", section.title());
        assertEquals(List.of("Publisher=Pearson", "Pages=1,272", "Date=05/06/2015", "Authors=A, B",
                "Size=24 × 19.6 × 1,234 cm"), rows(section));
    }

    @Test
    @DisplayName("Builder leaves out rows without a value")
    void skipsEmptyValues() {
        DetailSectionDTO section = new DetailSectionBuilder("Any")
                .text("a", null).text("b", "  ").number("c", null).date("d", null).list("e", List.of())
                .build();

        assertEquals(List.of(), section.rows());
    }

    @Test
    @DisplayName("A built section does not change when the builder is used again")
    void builtSectionIsImmutable() {
        DetailSectionBuilder builder = new DetailSectionBuilder("Any").text("a", "1");
        DetailSectionDTO section = builder.build();
        builder.text("b", "2");

        assertEquals(List.of("a=1"), rows(section));
        assertThrows(UnsupportedOperationException.class, () -> section.rows().add(new DetailRowDTO("c", "3")));
    }
}
