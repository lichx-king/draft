package backend.dto;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only holds one label and one value.
 */
/*
 * Coupling:
 *   - None: No dependency. DetailSectionBuilder creates it with two strings (data coupling).
 * Cohesion: Functional. Holds one label / value pair.
 */
/** One label / value pair. */
public class DetailRowDTO {

    private final String label;
    private final String value;

    public DetailRowDTO(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() { return label; }
    public String getValue() { return value; }
}
