package backend.entities.product;

import java.time.LocalDate;

/** Author of a book (table BookAuthor). */
public class BookAuthor {

    private int id;
    private String name;
    private LocalDate dob;

    public BookAuthor(String name) {
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
}
