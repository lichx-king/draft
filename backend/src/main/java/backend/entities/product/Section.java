package backend.entities.product;

/** Section of a newspaper (politics, business, ...) (table Section). */
public class Section {

    private int id;
    private String title;
    private String description;

    public Section() {
    }

    public Section(String title) {
        this.title = title;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
