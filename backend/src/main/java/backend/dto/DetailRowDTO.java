package backend.dto;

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
