package backend.dto;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Titled group of label / value rows. */
public class DetailSectionDTO {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String title;
    private final List<DetailRowDTO> rows = new ArrayList<>();

    public DetailSectionDTO(String title) {
        this.title = title;
    }

    /**
     * Adds a row and returns this section. Rows with a null or blank value are skipped, so
     * optional fields are shown only when they have a value. Dates are written as DD/MM/YYYY,
     * whole numbers with comma separators and lists joined with ", ".
     */
    public DetailSectionDTO addRow(String label, Object value) {
        String text = format(value);
        if (text != null && !text.isBlank()) {
            rows.add(new DetailRowDTO(label, text));
        }
        return this;
    }

    private static String format(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate date) {
            return date.format(DATE);
        }
        if (value instanceof Integer || value instanceof Long) {
            return new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US)).format(value);
        }
        if (value instanceof Collection<?> list) {
            return String.join(", ", list.stream().map(String::valueOf).toList());
        }
        return value.toString();
    }

    public String getTitle() { return title; }
    public List<DetailRowDTO> getRows() { return rows; }
}
