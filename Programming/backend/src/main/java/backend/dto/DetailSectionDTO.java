package backend.dto;

import java.util.List;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only holds a title and its rows; DetailSectionBuilder formats the values.
 *   - OCP: Conforms. The instanceof chain over value types is gone; a new kind of value changes only
 *     the builder.
 */
/*
 * Coupling:
 *   - DetailRowDTO: Data coupling. Holds finished rows.
 * Cohesion: Functional. Describes one titled group of rows.
 */
/** Titled group of label / value rows, built by DetailSectionBuilder. */
public record DetailSectionDTO(String title, List<DetailRowDTO> rows) {
}
