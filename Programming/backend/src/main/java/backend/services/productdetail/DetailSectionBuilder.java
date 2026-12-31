package backend.services.productdetail;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import backend.dto.DetailRowDTO;
import backend.dto.DetailSectionDTO;

/*
 * Design Pattern (Builder - GoF Creational, fluent variant without a Director):
 *   - Role: Builds one DetailSectionDTO row by row; build() returns the finished, immutable section.
 *   - Purpose: A section has a variable number of rows, many of them optional, and each kind of value
 *     is written in its own way. One named method per kind replaces addRow(String, Object) and its
 *     instanceof chain in DetailSectionDTO, so a wrong kind of value does not compile.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It holds the display rules of a section; the DTO only holds the result.
 *   - OCP: Conforms. A new kind of value adds a method; the existing ones do not change.
 */
/*
 * Coupling:
 *   - DetailSectionDTO, DetailRowDTO: Data coupling. Passes a title, then labels and texts.
 * Cohesion: Functional. Builds one titled group of rows.
 */
/**
 * Builds one titled group of label / value rows. A row whose value is null or blank is left out, so
 * optional fields are shown only when they have a value.
 */
final class DetailSectionBuilder {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String title;
    private final List<DetailRowDTO> rows = new ArrayList<>();

    DetailSectionBuilder(String title) {
        this.title = title;
    }

    DetailSectionBuilder text(String label, String value) {
        if (value != null && !value.isBlank()) {
            rows.add(new DetailRowDTO(label, value));
        }
        return this;
    }

    /** Whole number with comma separators, e.g. 1,272. */
    DetailSectionBuilder number(String label, Integer value) {
        return text(label, value == null ? null : format("#,##0", value));
    }

    /** DD/MM/YYYY. */
    DetailSectionBuilder date(String label, LocalDate value) {
        return text(label, value == null ? null : value.format(DATE));
    }

    /** Values joined with ", ". */
    DetailSectionBuilder list(String label, List<String> values) {
        return text(label, String.join(", ", values));
    }

    /** Numbers with at most one decimal and a unit, e.g. "24 × 19 × 4 cm". */
    DetailSectionBuilder measure(String label, String unit, double... values) {
        List<String> texts = new ArrayList<>();
        for (double value : values) {
            texts.add(format("#,##0.#", value));
        }
        return text(label, String.join(" × ", texts) + " " + unit);
    }

    DetailSectionDTO build() {
        return new DetailSectionDTO(title, List.copyOf(rows));
    }

    private static String format(String pattern, Number value) {
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }
}
